package com.movtery.zalithlauncher.ui.kitty

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter

/**
 * Bản chạy được ngay với dữ liệu mẫu, nền gradient vẽ bằng code.
 * Khi nối vào launcher thật, thay phần state/callback bằng ViewModel hiện có.
 * Muốn dùng ảnh nền thật: truyền background = painterResource(R.drawable.ten_anh).
 */
@Composable
fun KittyHomeRoute(
    modifier: Modifier = Modifier,
    background: Painter = remember { KittyBackgroundPainter() },
) {
    val instances = remember {
        listOf(
            KittyInstance("Fabulously Optimized", "1.21.11"),
            KittyInstance("Vanilla", "1.21.4"),
        )
    }
    var state by remember {
        mutableStateOf(
            KittyHomeState(
                username = "kittydy0",
                instances = instances,
                selectedInstance = instances.first(),
            )
        )
    }
    var tab by remember { mutableStateOf(KittyTab.Home) }

    KittyHomeScreen(
        background = background,
        logo = null, // truyền painter logo của bạn vào đây nếu có
        state = state,
        selectedTab = tab,
        onTabSelected = { tab = it },
        onAccountTypeChange = { state = state.copy(accountType = it) },
        onUsernameChange = { state = state.copy(username = it) },
        onInstanceSelect = { state = state.copy(selectedInstance = it) },
        onOpenFolder = { /* mở thư mục game */ },
        onPlay = { state = state.copy(isLaunching = true, status = "Đang chuẩn bị…", progress = 0.1f) },
        onCancel = { state = state.copy(isLaunching = false, status = "Sẵn sàng", progress = null) },
        onCopyIp = { /* chép IP vào clipboard */ },
        modifier = modifier,
    )
}
