package com.movtery.zalithlauncher.ui.kitty

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import androidx.compose.ui.unit.sp

/* ----------------------------- Icon tự vẽ (không cần thư viện material-icons) ----------------------------- */

private fun kittyIcon(name: String, path: String): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).addPath(
        pathData = PathParser().parsePathString(path).toNodes(),
        pathFillType = PathFillType.EvenOdd,
        fill = SolidColor(Color.Black),
    ).build()

private object KittyIcons {
    val Home = kittyIcon("home", "M10,20v-6h4v6h5v-8h3L12,3 2,12h3v8z")
    val News = kittyIcon("news", "M4,4h16v16H4z M6,6v12h12V6z M8,8h8v2H8z M8,12h8v2H8z M8,16h5v2H8z")
    val Instances = kittyIcon("instances", "M3,3h8v8H3z M13,3h8v8h-8z M3,13h8v8H3z M13,13h8v8h-8z")
    val Account = kittyIcon(
        "account",
        "M12,12c2.21,0 4,-1.79 4,-4s-1.79,-4 -4,-4 -4,1.79 -4,4 1.79,4 4,4z " +
            "M12,14c-2.67,0 -8,1.34 -8,4v2h16v-2c0,-2.66 -5.33,-4 -8,-4z"
    )
    val Download = kittyIcon("download", "M5,20h14v-2H5v2z M19,9h-4V3H9v6H5l7,7 7,-7z")
    val Logs = kittyIcon("logs", "M6,2h8l6,6v14H6z M8,12h8v2H8z M8,16h8v2H8z")
    val Console = kittyIcon("console", "M3,4h18v16H3z M5,6v12h14V6z M7,9l4,3 -4,3z M12,15h5v2h-5z")
    val Settings = kittyIcon(
        "settings",
        "M3,6h11v2H3z M18,6h3v2h-3z M14,4h4v6h-4z " +
            "M3,11h3v2H3z M10,11h11v2H10z M6,9h4v6H6z " +
            "M3,16h13v2H3z M20,16h1v2h-1z M16,14h4v6h-4z"
    )
    val Copy = kittyIcon(
        "copy",
        "M16,1H4c-1.1,0 -2,0.9 -2,2v14h2V3h12V1z " +
            "M19,5H8c-1.1,0 -2,0.9 -2,2v14c0,1.1 0.9,2 2,2h11c1.1,0 2,-0.9 2,-2V7c0,-1.1 -0.9,-2 -2,-2z " +
            "M19,21H8V7h11V21z"
    )
    val Dropdown = kittyIcon("dropdown", "M7,10l5,5 5,-5z")
}

/* ----------------------------- Model ----------------------------- */

data class KittyInstance(val name: String, val version: String)

data class KittyChip(val label: String, val onClick: () -> Unit)

/** Gốc toạ độ của màn hình Home trong cửa sổ, để lớp kính mờ khớp đúng với ảnh nền. */
val LocalKittyOrigin = compositionLocalOf { Offset.Zero }

enum class KittyTab(val icon: ImageVector, val label: String) {
    Home(KittyIcons.Home, "Trang chủ"),
    News(KittyIcons.News, "Tin tức"),
    Instances(KittyIcons.Instances, "Instance"),
    Account(KittyIcons.Account, "Tài khoản"),
    Download(KittyIcons.Download, "Tải về"),
    Logs(KittyIcons.Logs, "Nhật ký"),
    Console(KittyIcons.Console, "Console"),
    Settings(KittyIcons.Settings, "Cài đặt"),
}

data class KittyHomeState(
    val appVersion: String = "v5.0.0",
    val serverTag: String = "SUPER HARD SMP",
    val serverIp: String = "kittydy0.online",
    val serverOnline: Boolean = true,
    val accountTypes: List<String> = listOf("Offline", "Microsoft"),
    val accountType: String = "Offline",
    val username: String = "",
    val instances: List<KittyInstance> = emptyList(),
    val selectedInstance: KittyInstance? = null,
    val isLaunching: Boolean = false,
    /** null = chưa có tiến trình. 0f..1f = đang tải/chuẩn bị. */
    val progress: Float? = null,
    val status: String = "Sẵn sàng",
    /** Các nút nhỏ dưới ô instance (Vào server, Quản lý...). */
    val chips: List<KittyChip> = emptyList(),
    /** false = tài khoản chỉ hiển thị, bấm vào để mở trang quản lý tài khoản. */
    val accountEditable: Boolean = true,
)

/* ----------------------------- Màn hình ----------------------------- */

/**
 * Màn hình Home theo thiết kế KittyDy0 Launcher bản desktop.
 * Dành cho màn hình ngang và chế độ edge-to-edge (nền phủ kín cửa sổ).
 * Toàn bộ trạng thái được đẩy lên ngoài, nối vào ViewModel hiện có của bạn.
 */
@Composable
fun KittyHomeScreen(
    background: Painter,
    logo: Painter?,
    state: KittyHomeState,
    selectedTab: KittyTab,
    onTabSelected: (KittyTab) -> Unit,
    onAccountTypeChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onInstanceSelect: (KittyInstance) -> Unit,
    onPlay: () -> Unit,
    onCancel: () -> Unit,
    onCopyIp: () -> Unit,
    modifier: Modifier = Modifier,
    onAccountClick: () -> Unit = {},
    tabs: List<KittyTab> = KittyTab.values().toList(),
    news: KittyNewsState = KittyNewsState.Loading,
    onRefreshNews: () -> Unit = {},
    onOpenNews: (KittyNewsItem) -> Unit = {},
) {
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    BoxWithConstraints(
        modifier
            .fillMaxSize()
            .onGloballyPositioned { rootOrigin = it.positionInRoot() }
    ) {
        val rootSize = DpSize(maxWidth, maxHeight)
        CompositionLocalProvider(LocalKittyOrigin provides rootOrigin) {

        Image(
            painter = background,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        // Lớp tối nhẹ phía trái để chữ tiêu đề luôn đọc được trên mọi ảnh nền
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Black.copy(alpha = 0.38f), Color.Transparent)
                    )
                )
        )

        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            TopBar(logo, state) {
                TabBar(
                    selected = selectedTab,
                    tabs = tabs,
                    onSelect = onTabSelected,
                    background = background,
                    rootSize = rootSize,
                )
            }

            if (selectedTab == KittyTab.News) {
                KittyNewsPanel(
                    state = news,
                    background = background,
                    rootSize = rootSize,
                    onRefresh = onRefreshNews,
                    onOpen = onOpenNews,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                )
            } else Row(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Hero(
                    state = state,
                    onCopyIp = onCopyIp,
                    background = background,
                    rootSize = rootSize,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                Column(
                    Modifier
                        .width(360.dp)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center,
                ) {
                    PlayCard(
                        state = state,
                        background = background,
                        rootSize = rootSize,
                        onAccountTypeChange = onAccountTypeChange,
                        onUsernameChange = onUsernameChange,
                        onInstanceSelect = onInstanceSelect,
                        onAccountClick = onAccountClick,
                        onPlay = onPlay,
                        onCancel = onCancel,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
            }
        }

        }
    }
}

/* ----------------------------- Thanh trên ----------------------------- */

@Composable
private fun TopBar(logo: Painter?, state: KittyHomeState, center: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(60.dp)
    ) {
        Row(
            Modifier.align(Alignment.CenterStart),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (logo != null) {
                Image(
                    painter = logo,
                    contentDescription = null,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp)),
                )
            } else {
                Box(
                    Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(KittyColors.PlayBrush),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("K", color = KittyColors.Ink, fontWeight = FontWeight.Black, fontSize = 16.sp)
                }
            }
            Spacer(Modifier.width(10.dp))
            Text("KittyDy0", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Box(Modifier.align(Alignment.Center)) { center() }

        Row(
            Modifier.align(Alignment.CenterEnd),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (state.serverOnline) KittyColors.Online else Color(0xFF8A8A8A))
            )
            Spacer(Modifier.width(8.dp))
            Text(state.serverIp, color = KittyColors.Gold, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }
}

/* ----------------------------- Khối giới thiệu bên trái ----------------------------- */

@Composable
private fun Hero(
    state: KittyHomeState,
    onCopyIp: () -> Unit,
    background: Painter,
    rootSize: DpSize,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            state.serverTag,
            color = KittyColors.Gold,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.35f))
                .border(1.dp, KittyColors.Gold.copy(alpha = 0.4f), CircleShape)
                .padding(horizontal = 12.dp, vertical = 5.dp),
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "KittyDy0\nLauncher",
            style = TextStyle(
                brush = KittyColors.TitleBrush,
                fontSize = 44.sp,
                lineHeight = 46.sp,
                fontWeight = FontWeight.Bold,
                shadow = Shadow(Color.Black.copy(alpha = 0.45f), blurRadius = 24f),
            ),
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "Launcher chính thức của máy chủ Minecraft KittyDy0. " +
                "Chọn instance, nhập tên và vào game chỉ với một cú chạm.",
            color = Color.White.copy(alpha = 0.88f),
            fontSize = 13.sp,
            lineHeight = 19.sp,
            modifier = Modifier.width(320.dp),
        )
        Spacer(Modifier.height(10.dp))
        GlassSurface(
            background = background,
            rootSize = rootSize,
            shape = CircleShape,
            modifier = Modifier.clickable(onClick = onCopyIp),
        ) {
            Row(
                Modifier.padding(horizontal = 18.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(KittyIcons.Copy, null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "Sao chép IP: ${state.serverIp}",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        // Bắt buộc theo điều khoản giấy phép của bản gốc: ghi rõ đây là bản không chính thức
        Text(
            "Bản sửa đổi không chính thức, dựa trên Zalith Launcher 2",
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 11.sp,
        )
    }
}

/* ----------------------------- Thẻ "Vào game" ----------------------------- */

@Composable
private fun PlayCard(
    state: KittyHomeState,
    background: Painter,
    rootSize: DpSize,
    onAccountTypeChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onInstanceSelect: (KittyInstance) -> Unit,
    onAccountClick: () -> Unit,
    onPlay: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassSurface(
        background = background,
        rootSize = rootSize,
        shape = RoundedCornerShape(24.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Hàng 1: loại tài khoản + tên người chơi
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (state.accountEditable) {
                    Box(Modifier.weight(1f)) {
                        GlassDropdown(
                            value = state.accountType,
                            options = state.accountTypes,
                            optionText = { it },
                            onSelect = onAccountTypeChange,
                        )
                    }
                    GlassField(Modifier.weight(1.2f)) {
                        BasicTextField(
                            value = state.username,
                            onValueChange = onUsernameChange,
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium),
                            cursorBrush = SolidColor(KittyColors.Gold),
                            modifier = Modifier.weight(1f),
                            decorationBox = { inner ->
                                if (state.username.isEmpty()) {
                                    Text("Tên người chơi", color = Color.White.copy(alpha = 0.45f), fontSize = 14.sp)
                                }
                                inner()
                            },
                        )
                    }
                } else {
                    GlassField(Modifier.weight(1f).clickable(onClick = onAccountClick)) {
                        Text(
                            state.accountType,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    GlassField(Modifier.weight(1.2f).clickable(onClick = onAccountClick)) {
                        Text(
                            state.username.ifEmpty { "Thêm tài khoản" },
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Hàng 2: instance
            GlassDropdown(
                value = state.selectedInstance?.name ?: "Chưa có instance",
                suffix = state.selectedInstance?.version,
                options = state.instances,
                optionText = { "${it.name}  ${it.version}" },
                onSelect = onInstanceSelect,
            )

            if (state.chips.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.chips.forEach { chip -> Chip(chip.label, chip.onClick) }
                }
            }

            // Hàng 3: CHƠI + Dừng cùng một hàng
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PlayButton(
                    launching = state.isLaunching,
                    onClick = onPlay,
                    modifier = Modifier.weight(2.3f),
                )
                CancelButton(
                    enabled = state.isLaunching,
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                )
            }

            ProgressBar(state.progress)
            Text(state.status, color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(text, color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp, modifier = Modifier.padding(start = 4.dp))
}

@Composable
private fun GlassField(modifier: Modifier = Modifier, content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Row(
        modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.30f))
            .border(1.dp, KittyColors.Gold.copy(alpha = 0.45f), CircleShape)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
private fun <T> GlassDropdown(
    value: String,
    options: List<T>,
    optionText: (T) -> String,
    onSelect: (T) -> Unit,
    suffix: String? = null,
) {
    var open by remember { mutableStateOf(false) }
    Box {
        GlassField(Modifier.clickable { open = true }) {
            Text(
                value,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (suffix != null) {
                Spacer(Modifier.width(10.dp))
                Text(suffix, color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp, maxLines = 1)
            }
            Spacer(Modifier.weight(1f))
            Icon(KittyIcons.Dropdown, null, tint = Color.White.copy(alpha = 0.85f))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionText(option)) },
                    onClick = {
                        open = false
                        onSelect(option)
                    },
                )
            }
        }
    }
}

@Composable
private fun Chip(text: String, onClick: () -> Unit) {
    Text(
        text,
        color = Color.White,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.10f))
            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    )
}

@Composable
private fun PlayButton(launching: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .height(46.dp)
            .clip(CircleShape)
            .background(KittyColors.PlayBrush, alpha = if (launching) 0.55f else 1f)
            .clickable(enabled = !launching, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            if (launching) "ĐANG CHẠY…" else "CHƠI",
            color = KittyColors.Ink,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            maxLines = 1,
        )
    }
}

@Composable
private fun CancelButton(enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .height(46.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = if (enabled) 0.16f else 0.07f))
            .border(1.dp, Color.White.copy(alpha = if (enabled) 0.4f else 0.18f), CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "Dừng",
            color = Color.White.copy(alpha = if (enabled) 0.95f else 0.5f),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Composable
private fun ProgressBar(progress: Float?) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.14f))
    ) {
        if (progress != null) {
            Box(
                Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(KittyColors.PlayBrush)
            )
        }
    }
}

/* ----------------------------- Thanh tab (nằm giữa thanh trên) ----------------------------- */

@Composable
private fun TabBar(
    selected: KittyTab,
    tabs: List<KittyTab>,
    onSelect: (KittyTab) -> Unit,
    background: Painter,
    rootSize: DpSize,
    modifier: Modifier = Modifier,
) {
    GlassSurface(background = background, rootSize = rootSize, shape = CircleShape, modifier = modifier) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { tab ->
                val active = tab == selected
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .then(if (active) Modifier.background(KittyColors.PlayBrush) else Modifier)
                        .clickable { onSelect(tab) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        tab.icon,
                        contentDescription = tab.label,
                        tint = if (active) KittyColors.Ink else Color.White.copy(alpha = 0.82f),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

/* ----------------------------- Bề mặt kính ----------------------------- */

/**
 * Kính mờ thật: vẽ lại ảnh nền, làm mờ, rồi dịch ngược đúng vị trí của thẻ,
 * nên phần bên dưới thẻ trông như bị nhòe. Cần Android 12 (API 31) trở lên để có độ mờ;
 * máy cũ hơn vẫn đẹp nhưng chỉ là kính trong, không mờ.
 */
@Composable
fun GlassSurface(
    background: Painter,
    rootSize: DpSize,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    blurRadius: Dp = 28.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    var origin by remember { mutableStateOf(IntOffset.Zero) }
    val rootOrigin = LocalKittyOrigin.current

    Box(
        modifier
            .onGloballyPositioned { origin = (it.positionInRoot() - rootOrigin).round() }
            .clip(shape)
    ) {
        Box(Modifier.matchParentSize()) {
            Image(
                painter = background,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .wrapContentSize(align = Alignment.TopStart, unbounded = true)
                    .offset { IntOffset(-origin.x, -origin.y) }
                    .size(rootSize.width, rootSize.height)
                    .blur(blurRadius),
            )
        }
        Box(
            Modifier
                .matchParentSize()
                .background(KittyColors.GlassFill)
                .border(1.dp, KittyColors.GlassStroke, shape)
        )
        content()
    }
}
