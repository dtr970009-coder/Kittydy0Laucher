package com.movtery.zalithlauncher.ui.kitty

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter

/**
 * Nền gradient vàng đào sang hồng tím, vẽ bằng code (khớp với ảnh nền ngang của KittyDy0).
 * Không cần file ảnh. Muốn dùng ảnh thật, truyền painterResource(...) vào KittyHomeScreen thay cho painter này.
 */
class KittyBackgroundPainter : Painter() {
    override val intrinsicSize: Size = Size.Unspecified

    override fun DrawScope.onDraw() {
        val w = size.width
        val h = size.height
        val reach = maxOf(w, h)

        // Nền chéo: vàng olive góc dưới trái -> đào ở giữa -> hồng tím góc trên phải
        drawRect(
            Brush.linearGradient(
                0f to Color(0xFFD4B762),
                0.5f to Color(0xFFFFC7A3),
                1f to Color(0xFFCF7D99),
                start = Offset(0f, h),
                end = Offset(w, 0f),
            )
        )
        // Vùng sáng vàng nhạt bên trái
        drawRect(
            Brush.radialGradient(
                listOf(Color(0xFFFFD590).copy(alpha = 0.85f), Color.Transparent),
                center = Offset(w * 0.30f, h * 0.70f),
                radius = reach * 0.55f,
            )
        )
        // Mảng hồng bên phải
        drawRect(
            Brush.radialGradient(
                listOf(Color(0xFFE6939D).copy(alpha = 0.75f), Color.Transparent),
                center = Offset(w * 0.85f, h * 0.30f),
                radius = reach * 0.50f,
            )
        )
        // Hai góc còn lại ngả nâu đào để nền không bị phẳng
        drawRect(
            Brush.radialGradient(
                listOf(Color(0xFFCB9872).copy(alpha = 0.7f), Color.Transparent),
                center = Offset(0f, 0f),
                radius = reach * 0.40f,
            )
        )
        drawRect(
            Brush.radialGradient(
                listOf(Color(0xFFCD917E).copy(alpha = 0.7f), Color.Transparent),
                center = Offset(w, h),
                radius = reach * 0.40f,
            )
        )
    }
}
