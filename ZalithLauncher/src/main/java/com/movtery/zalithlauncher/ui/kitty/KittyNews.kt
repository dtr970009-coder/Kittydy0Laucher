package com.movtery.zalithlauncher.ui.kitty

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import org.json.JSONTokener
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.util.Date
import java.util.Locale

/**
 * API công khai của website KittyDy0. Không đọc raw GitHub vì repository backend là PRIVATE;
 * launcher không nên cần token GitHub để xem sự kiện công khai.
 */
const val KITTY_API_BASE = "https://kittydy0.online/api"

/** Nguồn tin bổ sung (tuỳ chọn, API không tồn tại cũng không làm hỏng mục Sự kiện). */
const val KITTY_NEWS_URL = "https://kittydy0.online/news.json"

data class KittyNewsItem(
    val title: String,
    val date: String,
    val summary: String,
    val url: String?,
    val tag: String = "",
)

sealed interface KittyNewsState {
    object Loading : KittyNewsState
    data class Success(val items: List<KittyNewsItem>, val notes: List<String> = emptyList()) : KittyNewsState
    data class Error(val message: String) : KittyNewsState
}

private class NewsSource(
    val file: String,
    val url: String,
    val optional: Boolean = false,
    val parse: (String) -> List<KittyNewsItem>,
)

private class Fetched(val source: NewsSource, val items: List<KittyNewsItem>?, val error: String?)

private val SOURCES = listOf(
    // Hai endpoint này trả JSON đã được website tổng hợp từ SQLite + events.json/event.txt/capnhat.txt.
    NewsSource("API sự kiện", "$KITTY_API_BASE/events") { KittyNewsParsers.eventsJson(it) },
    NewsSource("API cập nhật", "$KITTY_API_BASE/updates") { KittyNewsParsers.updatesJson(it) },
    NewsSource("news.json", KITTY_NEWS_URL, optional = true) { KittyNewsParsers.newsJson(it) },
)

object KittyNewsRepository {
    @Volatile private var cache: List<KittyNewsItem>? = null
    @Volatile private var cachedAt = 0L

    /** Dữ liệu đã tải lần trước (nếu có), để hiện ngay khi mở lại. */
    fun cached(): List<KittyNewsItem>? = cache

    suspend fun load(force: Boolean = false): KittyNewsState {
        val saved = cache
        if (!force && saved != null && System.currentTimeMillis() - cachedAt < 5 * 60_000L) {
            return KittyNewsState.Success(saved)
        }

        val results = coroutineScope {
            SOURCES.map { src -> async(Dispatchers.IO) { fetch(src) } }.awaitAll()
        }

        // Gộp tất cả nguồn, bỏ bài trùng tiêu đề (ưu tiên nguồn đứng trước)
        val merged = LinkedHashMap<String, KittyNewsItem>()
        results.flatMap { it.items.orEmpty() }.forEach { item ->
            merged.putIfAbsent(item.title.lowercase(Locale.ROOT).trim(), item)
        }
        val items = merged.values.take(60)
        val notes = results.filter { it.error != null && !it.source.optional }
            .map { "${it.source.file}: ${it.error}" }

        return when {
            items.isNotEmpty() -> {
                cache = items
                cachedAt = System.currentTimeMillis()
                KittyNewsState.Success(items, notes)
            }
            notes.isEmpty() -> KittyNewsState.Success(emptyList())
            saved != null -> KittyNewsState.Success(saved, notes)
            else -> KittyNewsState.Error(notes.joinToString("\n"))
        }
    }

    private fun fetch(src: NewsSource): Fetched =
        try {
            Fetched(src, src.parse(httpGet(src.url)), null)
        } catch (e: CancellationException) {
            throw e
        } catch (e: JSONException) {
            Fetched(src, null, "không đọc được định dạng")
        } catch (e: Exception) {
            Fetched(src, null, e.message ?: "lỗi không rõ")
        }

    private fun httpGet(url: String): String {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 10_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "KittyDy0Launcher/1.0")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Cache-Control", "no-cache")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) throw IOException("máy chủ trả về mã $code")
            return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }
}

/** Các bộ đọc dễ dãi: tự nhận tên trường và nhiều dạng ngày giờ. */
internal object KittyNewsParsers {

    // ---------- tiện ích JSON ----------

    private val TITLE = arrayOf("title", "name", "ten", "tieude", "tensukien", "eventname", "event")
    private val SUMMARY = arrayOf("summary", "description", "desc", "mota", "noidung")
    private val DETAILS = arrayOf("details", "detail", "content", "body", "message")
    private val START = arrayOf("start", "starttime", "startdate", "startat", "begin", "batdau", "thoigianbatdau", "from")
    private val END = arrayOf("end", "endtime", "enddate", "endat", "finish", "ketthuc", "thoigianketthuc", "to", "until")
    private val REWARD = arrayOf("reward", "rewards", "phanthuong", "prize", "prizes", "gift", "gifts", "qua")
    private val PREFERRED_LISTS = arrayOf("events", "updates", "event", "data", "items", "list", "results", "sukien", "news")

    private fun norm(k: String) = k.lowercase(Locale.ROOT).filter { it.isLetterOrDigit() }

    private fun JSONObject.pick(names: Array<String>): Any? {
        val keys = keys().asSequence().associateBy { norm(it) }
        for (n in names) {
            val k = keys[n] ?: continue
            if (!isNull(k)) return get(k)
        }
        return null
    }

    private fun text(any: Any?): String = when {
        any == null || any == JSONObject.NULL -> ""
        any is JSONArray -> (0 until any.length()).map { text(any.get(it)) }.filter { it.isNotBlank() }.joinToString(", ")
        any is JSONObject -> {
            val name = text(any.pick(arrayOf("name", "item", "ten", "title", "type")))
            val qty = text(any.pick(arrayOf("amount", "count", "soluong", "quantity", "qty")))
            when {
                name.isNotEmpty() && qty.isNotEmpty() -> "$name x$qty"
                name.isNotEmpty() -> name
                else -> any.keys().asSequence().joinToString(", ") { k -> "$k: ${text(any.get(k))}" }
            }
        }
        else -> any.toString()
    }

    private fun collectObjects(root: Any?): List<JSONObject> = when (root) {
        is JSONArray -> (0 until root.length()).mapNotNull { root.optJSONObject(it) }
        is JSONObject -> {
            val byName = root.keys().asSequence()
                .sortedBy { PREFERRED_LISTS.indexOf(norm(it)).let { i -> if (i < 0) 99 else i } }
                .map { root.get(it) }
                .filterIsInstance<JSONArray>()
                .firstOrNull { a -> a.length() == 0 || a.optJSONObject(0) != null }
            if (byName != null) {
                collectObjects(byName)
            } else {
                val values = root.keys().asSequence().map { root.get(it) }.filterIsInstance<JSONObject>().toList()
                if (values.isNotEmpty()) values else listOf(root)
            }
        }
        else -> emptyList()
    }

    // ---------- ngày giờ ----------

    private val VN_FORMATS = listOf(
        "dd/MM/yyyy HH:mm", "dd/MM/yyyy", "HH:mm dd/MM/yyyy",
        "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm", "dd-MM-yyyy HH:mm", "dd-MM-yyyy",
    )

    private fun epoch(v: Long) = if (v < 100_000_000_000L) v * 1000 else v

    private fun millis(any: Any?): Long? {
        if (any == null || any == JSONObject.NULL) return null
        if (any is Number) return epoch(any.toLong())
        val t = any.toString().trim()
        if (t.isEmpty()) return null
        t.toLongOrNull()?.let { return epoch(it) }
        val zone = ZoneId.systemDefault()
        try { return OffsetDateTime.parse(t).toInstant().toEpochMilli() } catch (e: Exception) { }
        try { return LocalDateTime.parse(t).atZone(zone).toInstant().toEpochMilli() } catch (e: Exception) { }
        try { return LocalDate.parse(t).atStartOfDay(zone).toInstant().toEpochMilli() } catch (e: Exception) { }
        for (p in VN_FORMATS) {
            try {
                return SimpleDateFormat(p, Locale.ROOT).apply { isLenient = false }.parse(t)?.time
            } catch (e: Exception) { }
        }
        return null
    }

    private fun fmt(ms: Long, withTime: Boolean = true) =
        SimpleDateFormat(if (withTime) "HH:mm dd/MM/yyyy" else "dd/MM/yyyy", Locale.ROOT).format(Date(ms))

    // ---------- events.json ----------

    fun eventsJson(raw: String): List<KittyNewsItem> {
        val root = JSONTokener(raw.trim().removePrefix("\uFEFF")).nextValue()
        val now = System.currentTimeMillis()
        val ranked = collectObjects(root).mapNotNull { o ->
            val title = text(o.pick(TITLE)).trim()
            if (title.isEmpty()) return@mapNotNull null

            val startAny = o.pick(START)
            val endAny = o.pick(END)
            val start = millis(startAny)
            val end = millis(endAny)
            val reward = text(o.pick(REWARD)).trim()

            val status = when {
                start != null && now < start -> "Sắp diễn ra"
                end != null && now > end -> "Đã kết thúc"
                start != null || end != null -> "Đang diễn ra"
                else -> "Sự kiện"
            }
            val rank = when (status) { "Đang diễn ra" -> 0; "Sắp diễn ra" -> 1; "Sự kiện" -> 2; else -> 3 }

            val lines = ArrayList<String>()
            text(o.pick(SUMMARY)).trim().takeIf { it.isNotEmpty() }?.let { lines += it }
            text(o.pick(DETAILS)).trim().takeIf { it.isNotEmpty() }?.let { details ->
                if (details !in lines) lines += details
            }
            if (startAny != null) lines += "Bắt đầu: ${start?.let { fmt(it) } ?: text(startAny)}"
            if (endAny != null) lines += "Kết thúc: ${end?.let { fmt(it) } ?: text(endAny)}"
            if (reward.isNotEmpty()) lines += "Phần thưởng: $reward"

            rank to KittyNewsItem(
                title = title,
                date = start?.let { fmt(it, withTime = false) } ?: "",
                summary = lines.joinToString("\n"),
                url = null,
                tag = status,
            )
        }
        return ranked.sortedBy { it.first }.map { it.second }
    }

    // ---------- event.txt / capnhat.txt ----------

    private val MARK_CONTENT = Regex("(?<=\\s)-(?=\\S)")
    private val MARK_EXTRA = Regex("(?<=\\s)#(?=\\S)")

    /** Cú pháp: { +tiêu đề -nội dung #bổ sung } */
    fun blocks(raw: String, tag: String): List<KittyNewsItem> {
        val out = ArrayList<KittyNewsItem>()
        for (m in Regex("\\{([^{}]*)\\}").findAll(raw)) {
            val body = m.groupValues[1].trim()
            val plus = body.indexOf('+')
            if (plus < 0) continue
            var rest = body.substring(plus + 1)

            var extra = ""
            MARK_EXTRA.find(rest)?.let {
                extra = rest.substring(it.range.last + 1).trim()
                rest = rest.substring(0, it.range.first)
            }
            var content = ""
            var title = rest
            MARK_CONTENT.find(rest)?.let {
                title = rest.substring(0, it.range.first)
                content = rest.substring(it.range.last + 1).trim()
            }
            title = title.trim()
            if (title.isEmpty()) continue
            out += KittyNewsItem(
                title = title,
                date = "",
                summary = listOf(content, extra).filter { it.isNotEmpty() }.joinToString("\n"),
                url = null,
                tag = tag,
            )
        }
        return out.take(30)
    }

    /** Đọc envelope {"ok":true,"updates":[...]} từ API website, không cần truy cập tệp riêng tư. */
    fun updatesJson(raw: String): List<KittyNewsItem> {
        val root = JSONTokener(raw.trim().removePrefix("\uFEFF")).nextValue()
        return collectObjects(root).mapNotNull { o ->
            val title = text(o.pick(TITLE)).trim()
            if (title.isEmpty()) return@mapNotNull null
            val content = text(o.pick(DETAILS)).trim().ifEmpty { text(o.pick(SUMMARY)).trim() }
            val created = millis(o.pick(arrayOf("created", "date", "timestamp")))
            KittyNewsItem(
                title = title,
                date = created?.let { fmt(it, withTime = false) } ?: "",
                summary = content,
                url = text(o.pick(arrayOf("url", "link"))).trim().takeIf { it.startsWith("http") },
                tag = "Cập nhật",
            )
        }.take(30)
    }

    /** capnhat.txt legacy parser: dùng cú pháp { + - # } nếu có, không thì tách theo đoạn trống. */
    fun updates(raw: String): List<KittyNewsItem> {
        val text = raw.replace("\r\n", "\n").removePrefix("\uFEFF")
        if (Regex("\\{[^{}]*\\+").containsMatchIn(text)) return blocks(text, "Cập nhật")
        return text.split(Regex("\n\\s*\n")).mapNotNull { para ->
            val lines = para.lines().map { it.trim() }.filter { it.isNotEmpty() }
            if (lines.isEmpty()) return@mapNotNull null
            val title = lines.first().trimStart('#', '*', '-', '+', ' ').ifEmpty { lines.first() }
            KittyNewsItem(title, "", lines.drop(1).joinToString("\n"), null, "Cập nhật")
        }.take(30)
    }

    // ---------- news.json (tuỳ chọn) ----------

    fun newsJson(raw: String): List<KittyNewsItem> {
        val root = JSONTokener(raw.trim().removePrefix("\uFEFF")).nextValue()
        return collectObjects(root).mapNotNull { o ->
            val title = text(o.pick(TITLE)).trim()
            if (title.isEmpty()) return@mapNotNull null
            KittyNewsItem(
                title = title,
                date = text(o.pick(arrayOf("date", "ngay", "time"))).trim(),
                summary = text(o.pick(arrayOf("summary", "content", "noidung", "description"))).trim(),
                url = text(o.pick(arrayOf("url", "link"))).trim().takeIf { it.startsWith("http") },
                tag = "Tin tức",
            )
        }.take(30)
    }
}
