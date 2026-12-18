package app.pill.launcher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp

/** A line icon for a menu choice, drawn in the choice's text colour. */
typealias MenuIcon = @Composable (tint: Color, iconSize: Dp) -> Unit

// The menus' line icons: one stroke weight and round ends, drawn on a square of side s
private class Pen(val tint: Color, val stroke: Stroke)

private fun lineIcon(draw: DrawScope.(s: Float, k: Pen) -> Unit): MenuIcon = { tint, iconSize ->
    Canvas(Modifier.size(iconSize)) {
        val s = size.minDimension
        draw(s, Pen(tint, Stroke(width = s * 0.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)))
    }
}

private fun DrawScope.line(a: Offset, b: Offset, k: Pen) = drawLine(k.tint, a, b, k.stroke.width, StrokeCap.Round)

private fun DrawScope.path(p: Path, k: Pen) = drawPath(p, k.tint, style = k.stroke)

val StarIcon: MenuIcon = lineIcon { s, k ->
    val p = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) s * 0.42f else s * 0.18f
        val a = Math.toRadians(-90.0 + i * 36.0)
        val o = Offset(s / 2 + (r * Math.cos(a)).toFloat(), s * 0.53f + (r * Math.sin(a)).toFloat())
        if (i == 0) p.moveTo(o.x, o.y) else p.lineTo(o.x, o.y)
    }
    p.close()
    path(p, k)
}

/** Two arrows apart: move along the row. */
val MoveIcon: MenuIcon = lineIcon { s, k ->
    line(Offset(s * 0.12f, s / 2), Offset(s * 0.88f, s / 2), k)
    for (dir in listOf(-1f, 1f)) {
        val tip = Offset(s / 2 + dir * s * 0.38f, s / 2)
        line(tip, Offset(tip.x - dir * s * 0.16f, s * 0.34f), k)
        line(tip, Offset(tip.x - dir * s * 0.16f, s * 0.66f), k)
    }
}

val PencilIcon: MenuIcon = lineIcon { s, k ->
    path(Path().apply {
        moveTo(s * 0.16f, s * 0.84f); lineTo(s * 0.2f, s * 0.64f); lineTo(s * 0.66f, s * 0.18f)
        lineTo(s * 0.82f, s * 0.34f); lineTo(s * 0.36f, s * 0.8f); close()
    }, k)
}

val InfoIcon: MenuIcon = lineIcon { s, k ->
    drawCircle(k.tint, s * 0.4f, Offset(s / 2, s / 2), style = k.stroke)
    line(Offset(s / 2, s * 0.46f), Offset(s / 2, s * 0.7f), k)
    drawCircle(k.tint, k.stroke.width * 0.7f, Offset(s / 2, s * 0.3f))
}

val TrashIcon: MenuIcon = lineIcon { s, k ->
    line(Offset(s * 0.16f, s * 0.26f), Offset(s * 0.84f, s * 0.26f), k)
    line(Offset(s * 0.4f, s * 0.14f), Offset(s * 0.6f, s * 0.14f), k)
    path(Path().apply {
        moveTo(s * 0.24f, s * 0.26f); lineTo(s * 0.3f, s * 0.86f); lineTo(s * 0.7f, s * 0.86f); lineTo(s * 0.76f, s * 0.26f)
    }, k)
}

/** Three sliders: settings of one thing. */
val SlidersIcon: MenuIcon = lineIcon { s, k ->
    for ((i, knob) in listOf(0.32f, 0.66f, 0.44f).withIndex()) {
        val y = s * (0.24f + i * 0.26f)
        line(Offset(s * 0.14f, y), Offset(s * 0.86f, y), k)
        drawCircle(k.tint, s * 0.08f, Offset(s * knob, y))
    }
}

/** A box with an arrow leaving it: open. */
val OpenIcon: MenuIcon = lineIcon { s, k ->
    path(Path().apply {
        moveTo(s * 0.46f, s * 0.18f); lineTo(s * 0.18f, s * 0.18f); lineTo(s * 0.18f, s * 0.82f)
        lineTo(s * 0.82f, s * 0.82f); lineTo(s * 0.82f, s * 0.54f)
    }, k)
    line(Offset(s * 0.44f, s * 0.56f), Offset(s * 0.84f, s * 0.16f), k)
    line(Offset(s * 0.6f, s * 0.16f), Offset(s * 0.84f, s * 0.16f), k)
    line(Offset(s * 0.84f, s * 0.16f), Offset(s * 0.84f, s * 0.4f), k)
}

/** A phone. */
val PhoneIcon: MenuIcon = lineIcon { s, k ->
    drawRoundRect(k.tint, Offset(s * 0.28f, s * 0.1f), Size(s * 0.44f, s * 0.8f), CornerRadius(s * 0.08f), style = k.stroke)
    line(Offset(s * 0.44f, s * 0.76f), Offset(s * 0.56f, s * 0.76f), k)
}

/** Four corners: fill the screen. */
val ExpandIcon: MenuIcon = lineIcon { s, k ->
    val a = 0.16f; val b = 0.4f
    for ((x, y) in listOf(a to a, 1 - a to a, a to 1 - a, 1 - a to 1 - a)) {
        val dx = if (x < 0.5f) 1 else -1
        val dy = if (y < 0.5f) 1 else -1
        val c = Offset(s * x, s * y)
        line(c, Offset(c.x + dx * s * (b - a), c.y), k)
        line(c, Offset(c.x, c.y + dy * s * (b - a)), k)
    }
}

/** A capital T: text size. */
val TextIcon: MenuIcon = lineIcon { s, k ->
    line(Offset(s * 0.2f, s * 0.2f), Offset(s * 0.8f, s * 0.2f), k)
    line(Offset(s / 2, s * 0.2f), Offset(s / 2, s * 0.84f), k)
}

/** A pointer arrow. */
val PointerIcon: MenuIcon = lineIcon { s, k ->
    path(Path().apply {
        moveTo(s * 0.22f, s * 0.12f); lineTo(s * 0.22f, s * 0.8f); lineTo(s * 0.4f, s * 0.62f)
        lineTo(s * 0.54f, s * 0.88f); lineTo(s * 0.66f, s * 0.82f); lineTo(s * 0.52f, s * 0.56f)
        lineTo(s * 0.76f, s * 0.56f); close()
    }, k)
}

/** A TV on its stand. */
val TvIcon: MenuIcon = lineIcon { s, k ->
    drawRoundRect(k.tint, Offset(s * 0.1f, s * 0.18f), Size(s * 0.8f, s * 0.52f), CornerRadius(s * 0.06f), style = k.stroke)
    line(Offset(s * 0.34f, s * 0.84f), Offset(s * 0.66f, s * 0.84f), k)
}

/** A shield: blocking. */
val ShieldIcon: MenuIcon = lineIcon { s, k ->
    path(Path().apply {
        moveTo(s / 2, s * 0.1f); lineTo(s * 0.82f, s * 0.22f); lineTo(s * 0.78f, s * 0.56f)
        quadraticTo(s * 0.7f, s * 0.78f, s / 2, s * 0.9f)
        quadraticTo(s * 0.3f, s * 0.78f, s * 0.22f, s * 0.56f); lineTo(s * 0.18f, s * 0.22f); close()
    }, k)
}

val ReloadIcon: MenuIcon = { tint, iconSize -> RefreshIcon(tint, iconSize) }
val InstallIcon: MenuIcon = { tint, iconSize -> DownloadIcon(tint, iconSize) }
val ZoomIcon: MenuIcon = { tint, iconSize -> SearchIcon(tint, iconSize) }
