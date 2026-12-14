package com.movtery.zalithlauncher.ui.kitty

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** File tin tức đặt trên web của bạn (xem news.json mẫu). */
const val KITTY_NEWS_URL = "https://kittydy0.online/news.json"

data class KittyNewsItem(
    val title: String,
    val date: String,
    val summary: String,
    val url: String?,
)

sealed interface KittyNewsState {
    object Loading : KittyNewsState
    data class Success(val items: List<KittyNewsItem>) : KittyNewsState
    data class Error(val message: String) : KittyNewsState
}

object KittyNewsRepository {
    @Volatile private var cache: List<KittyNewsItem>? = null
    @Volatile private var cachedAt = 0L

    /** Dữ liệu đã tải lần trước (nếu có), để hiện ngay khi mở lại. */
    fun cached(): List<KittyNewsItem>? = cache

    suspend fun load(force: Boolean = false): KittyNewsState = withContext(Dispatchers.IO) {
        val saved = cache
        if (!force && saved != null && System.currentTimeMillis() - cachedAt < 5 * 60_000L) {
            return@withContext KittyNewsState.Success(saved)
        }
        try {
            val conn = (URL(KITTY_NEWS_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 10_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "KittyDy0Launcher/1.0")
                setRequestProperty("Accept", "application/json")
            }
            try {
                val code = conn.responseCode
                if (code !in 200..299) {
                    return@withContext KittyNewsState.Error("Máy chủ trả về mã $code")
                }
                val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val items = parse(body)
                cache = items
                cachedAt = System.currentTimeMillis()
                KittyNewsState.Success(items)
            } finally {
                conn.disconnect()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Mạng lỗi nhưng đã có bản cũ thì vẫn hiện bản cũ
            saved?.let { KittyNewsState.Success(it) }
                ?: KittyNewsState.Error(e.message ?: "Không tải được tin tức")
        }
    }

    /** Nhận cả dạng mảng `[...]` lẫn dạng `{ "news": [...] }`. */
    private fun parse(text: String): List<KittyNewsItem> {
        val body = text.trim().removePrefix("\uFEFF")
        val arr: JSONArray = if (body.startsWith("[")) {
            JSONArray(body)
        } else {
            val obj = JSONObject(body)
            obj.optJSONArray("news") ?: obj.optJSONArray("items") ?: JSONArray()
        }
        val out = ArrayList<KittyNewsItem>()
        for (i in 0 until minOf(arr.length(), 30)) {
            val o = arr.optJSONObject(i) ?: continue
            val title = o.optString("title").trim()
            if (title.isEmpty()) continue
            val summary = o.optString("summary").ifBlank { o.optString("content") }.trim()
            val url = o.optString("url").trim().takeIf { it.startsWith("http") }
            out += KittyNewsItem(title, o.optString("date").trim(), summary, url)
        }
        return out
    }
}
