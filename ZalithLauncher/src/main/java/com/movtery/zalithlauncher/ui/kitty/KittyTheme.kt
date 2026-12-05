package com.movtery.zalithlauncher.ui.kitty

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** Bảng màu lấy từ bản desktop: vàng gold, cam ember, đỏ crimson, kính trắng mờ. */
object KittyColors {
    val Gold = Color(0xFFFFC83D)
    val GoldLight = Color(0xFFFFE27A)
    val GoldDeep = Color(0xFFE8A200)
    val Ember = Color(0xFFFF7A3D)
    val Crimson = Color(0xFFC4161C)
    val Ink = Color(0xFF1B1405)
    val Online = Color(0xFF3DDC84)

    val TitleBrush = Brush.horizontalGradient(listOf(Color.White, Color(0xFFFFF1B8), GoldLight))
    val PlayBrush = Brush.verticalGradient(listOf(GoldLight, Gold, GoldDeep))
    val GlassFill = Brush.verticalGradient(
        listOf(Color.White.copy(alpha = 0.26f), Color.White.copy(alpha = 0.08f))
    )
    val GlassStroke = Brush.linearGradient(
        listOf(Gold.copy(alpha = 0.75f), Color.White.copy(alpha = 0.25f), Gold.copy(alpha = 0.35f))
    )
}
