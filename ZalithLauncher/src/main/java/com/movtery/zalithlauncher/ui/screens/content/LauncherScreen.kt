/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.screens.content

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.coroutine.TaskSystem
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.getAccountTypeName
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.guide.GuideKeys
import com.movtery.zalithlauncher.ui.kitty.KittyBackgroundPainter
import com.movtery.zalithlauncher.ui.kitty.KittyChip
import com.movtery.zalithlauncher.ui.kitty.KittyHomeScreen
import com.movtery.zalithlauncher.ui.kitty.KittyHomeState
import com.movtery.zalithlauncher.ui.kitty.KittyInstance
import com.movtery.zalithlauncher.ui.kitty.KittyNewsRepository
import com.movtery.zalithlauncher.ui.kitty.KittyNewsState
import com.movtery.zalithlauncher.ui.kitty.KittyTab
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import kotlinx.coroutines.flow.MutableStateFlow

/** Địa chỉ máy chủ hiển thị trên màn hình chính. */
private const val KITTY_SERVER_IP = "kittydy0.online"

/**
 * Màn hình chính của KittyDy0 Launcher.
 * Giữ nguyên chữ ký hàm của bản Zalith để MainScreen không phải sửa gì.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun LauncherScreen(
    backStackViewModel: ScreenBackStackViewModel,
    navigateToVersions: (Version) -> Unit,
    onLaunchGame: (Version?) -> Unit,
    onQuickPlayServer: (Version?, String) -> Unit,
    onOpenLink: (String) -> Unit,
    startGuideOnce: (GuideKeys.Keys) -> Unit,
) {
    BaseScreen(
        screenKey = NormalNavKey.LauncherMain,
        currentKey = backStackViewModel.mainScreen.currentKey
    ) { _ ->
        KittyLauncherContent(
            backStackViewModel = backStackViewModel,
            onLaunchGame = onLaunchGame,
            onQuickPlayServer = onQuickPlayServer,
            onOpenLink = onOpenLink,
        )
    }
}

private val KittyTabs = listOf(
    KittyTab.Home,
    KittyTab.News,
    KittyTab.Instances,
    KittyTab.Account,
    KittyTab.Download,
    KittyTab.Settings,
)

@Composable
private fun KittyLauncherContent(
    backStackViewModel: ScreenBackStackViewModel,
    onLaunchGame: (Version?) -> Unit,
    onQuickPlayServer: (Version?, String) -> Unit,
    onOpenLink: (String) -> Unit,
) {
    val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val currentVersion by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val versions by VersionsManager.versions.collectAsStateWithLifecycle()
    val tasks by TaskSystem.tasksFlow.collectAsStateWithLifecycle()

    // Tiến trình của tác vụ đầu tiên (tải file, chuẩn bị game...)
    val firstTask = tasks.firstOrNull()
    val progressFlow = remember(firstTask) { firstTask?.progress ?: MutableStateFlow(-1f) }
    val rawProgress by progressFlow.collectAsStateWithLifecycle()

    val clipboard = LocalClipboardManager.current

    // Tab đang chọn và tin tức lấy từ web
    var selectedTab by remember { mutableStateOf(KittyTab.Home) }
    var newsState by remember {
        mutableStateOf<KittyNewsState>(
            KittyNewsRepository.cached()?.let { KittyNewsState.Success(it) } ?: KittyNewsState.Loading
        )
    }
    var newsRefresh by remember { mutableIntStateOf(0) }
    LaunchedEffect(newsRefresh) {
        if (newsRefresh > 0) newsState = KittyNewsState.Loading
        newsState = KittyNewsRepository.load(force = newsRefresh > 0)
    }
    val background: Painter = remember { KittyBackgroundPainter() }

    val toAccountManage: () -> Unit = {
        backStackViewModel.mainScreen.navigateTo(
            screenKey = NormalNavKey.AccountManager(FirstLoginMenu.NONE)
        )
    }
    val toVersionManage: () -> Unit = {
        backStackViewModel.mainScreen.removeAndNavigateTo(
            remove = NestedNavKey.VersionSettings::class,
            screenKey = NormalNavKey.VersionsManager
        )
    }

    val instances = remember(versions) {
        versions.map { v ->
            KittyInstance(
                name = v.getVersionName(),
                version = if (v.isValid()) v.getVersionSummary() else ""
            )
        }
    }

    val accountTypeName = account?.let { getAccountTypeName(it) } ?: "Chưa đăng nhập"

    val state = KittyHomeState(
        serverIp = KITTY_SERVER_IP,
        accountType = accountTypeName,
        username = account?.username.orEmpty(),
        accountEditable = false,
        instances = instances,
        selectedInstance = currentVersion?.let { v ->
            instances.firstOrNull { it.name == v.getVersionName() }
        },
        isLaunching = tasks.isNotEmpty(),
        progress = rawProgress.takeIf { tasks.isNotEmpty() && it >= 0f },
        status = if (tasks.isEmpty()) "Sẵn sàng" else "Đang xử lý…",
        chips = listOf(
            KittyChip("Vào server") { onQuickPlayServer(null, KITTY_SERVER_IP) },
            KittyChip("Quản lý instance", toVersionManage),
        ),
    )

    KittyHomeScreen(
        background = background,
        logo = painterResource(R.drawable.kitty_logo),
        state = state,
        selectedTab = selectedTab,
        tabs = KittyTabs,
        onTabSelected = { tab ->
            when (tab) {
                KittyTab.Home, KittyTab.News -> selectedTab = tab
                KittyTab.Instances -> toVersionManage()
                KittyTab.Account -> toAccountManage()
                KittyTab.Download -> backStackViewModel.navigateToDownload()
                KittyTab.Settings -> backStackViewModel.mainScreen.removeAndNavigateTo(
                    removes = backStackViewModel.clearBeforeNavKeys,
                    screenKey = backStackViewModel.settingsScreen
                )
                else -> Unit
            }
        },
        onAccountTypeChange = {},
        onUsernameChange = {},
        onAccountClick = toAccountManage,
        onInstanceSelect = { picked ->
            versions.firstOrNull { it.getVersionName() == picked.name }
                ?.let { VersionsManager.saveVersion(it) }
        },
        onPlay = { onLaunchGame(null) },
        onCancel = { tasks.forEach { TaskSystem.cancelTask(it.id) } },
        onCopyIp = { clipboard.setText(AnnotatedString(KITTY_SERVER_IP)) },
        news = newsState,
        onRefreshNews = { newsRefresh++ },
        onOpenNews = { item -> item.url?.let(onOpenLink) },
    )
}
