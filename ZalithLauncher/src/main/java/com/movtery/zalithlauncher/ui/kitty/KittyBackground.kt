package com.movtery.zalithlauncher.ui.kitty

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter

/**
 * Nền gradient vàng sang đỏ, vẽ bằng code (không cần file ảnh).
 * Muốn dùng ảnh thật, truyền painterResource(...) vào KittyHomeScreen thay cho painter này.
 */
class KittyBackgroundPainter : Painter() {
    override val intrinsicSize: Size = Size.Unspecified

    override fun DrawScope.onDraw() {
        val w = size.width
        val h = size.height
        val reach = maxOf(w, h)

        // Vàng ở góc trên trái, qua cam, tới đỏ thẫm ở góc dưới phải
        drawRect(
            Brush.linearGradient(
                0f to Color(0xFFF7BD2E),
                0.45f to Color(0xFFEE7A22),
                0.78f to Color(0xFFC8261C),
                1f to Color(0xFF8A0F1A),
                start = Offset(0f, 0f),
                end = Offset(w, h),
            )
        )
        // Vùng sáng vàng nhạt để nền không bị phẳng
        drawRect(
            Brush.radialGradient(
                listOf(Color(0xFFFFE27A).copy(alpha = 0.55f), Color.Transparent),
                center = Offset(w * 0.22f, h * 0.30f),
                radius = reach * 0.50f,
            )
        )
        // Đổ tối nhẹ góc dưới phải
        drawRect(
            Brush.radialGradient(
                listOf(Color(0xFF5A0A12).copy(alpha = 0.55f), Color.Transparent),
                center = Offset(w, h),
                radius = reach * 0.55f,
            )
        )
    }
}
