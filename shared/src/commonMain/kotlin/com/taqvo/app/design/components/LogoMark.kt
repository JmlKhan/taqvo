package com.taqvo.app.design.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.atan2
import kotlin.math.hypot

/**
 * Tazkir's mark: the letter dhal (ذ), one rounded stroke and its dot, with the logo kit's own geometry
 * (docs/brand/logo, tools/app-icons.py). Below [SMALL_CUT_BELOW_DP] tall it switches to the kit's small
 * cut, whose heavier stroke and wider gap keep the dot apart from the letter.
 */
private class Cut(val path: Path, val left: Float, val top: Float, val width: Float, val height: Float)

private fun capsule(px: Float, py: Float, qx: Float, qy: Float, r: Float) = Path().apply {
    val len = hypot(qx - px, qy - py)
    val nx = -(qy - py) / len * r
    val ny = (qx - px) / len * r
    val angle = atan2(qy - py, qx - px) * 180f / kotlin.math.PI.toFloat()
    moveTo(px + nx, py + ny)
    lineTo(qx + nx, qy + ny)
    arcTo(Rect(Offset(qx, qy), r), angle + 90f, -180f, false)
    lineTo(px - nx, py - ny)
    arcTo(Rect(Offset(px, py), r), angle - 90f, -180f, false)
    close()
}

private fun dhal(stroke: List<Path>, dotX: Float, dotY: Float, dotR: Float): Path {
    val dot = Path().apply { addOval(Rect(Offset(dotX, dotY), dotR)) }
    return (stroke + dot).reduce { a, b -> Path.combine(PathOperation.Union, a, b) }
}

private val regular: Cut by lazy {
    Cut(
        dhal(listOf(capsule(88f, 108f, 170f, 190f, 21f), capsule(170f, 190f, 90f, 190f, 21f)), 88f, 44f, 24f),
        left = 64f, top = 20f, width = 128f, height = 191f,
    )
}

private val small: Cut by lazy {
    Cut(
        dhal(listOf(capsule(84f, 122f, 160f, 198f, 26f), capsule(160f, 198f, 84f, 198f, 26f)), 84f, 38f, 28f),
        left = 56f, top = 10f, width = 130f, height = 216f,
    )
}

/** Below this height (dp) the mark is drawn in its small cut, as the brand guidelines ask. */
const val SMALL_CUT_BELOW_DP = 49f

/** The mark's width over its height, for a caller that lays something out beside it. */
const val LOGO_ASPECT = 0.67f

/** The mark's height as a share of the square [drawLogo] fills. */
private const val LOGO_HEIGHT = 0.6f

/** The glyph's height as a share of the tile on the app icon (the launcher, the App Store). */
private const val APP_ICON_HEIGHT = 0.62f

private fun DrawScope.drawCut(cut: Cut, centreX: Float, top: Float, height: Float, color: Color) {
    val k = height / cut.height
    withTransform({
        translate(centreX - (cut.left + cut.width / 2) * k, top - cut.top * k)
        scale(k, k, Offset.Zero)
    }) { drawPath(cut.path, color) }
}

private fun DrawScope.cutFor(height: Float) = if (height / density < SMALL_CUT_BELOW_DP) small else regular

/** The mark [height] tall with the top of its box at [topCentre]. */
fun DrawScope.drawLogoAt(topCentre: Offset, height: Float, color: Color) =
    drawCut(cutFor(height), topCentre.x, topCentre.y, height, color)

/** The mark centred in the scope, [LOGO_HEIGHT] of its shorter side tall. */
fun DrawScope.drawLogo(color: Color) {
    val height = size.minDimension * LOGO_HEIGHT
    drawLogoAt(Offset(size.width / 2, (size.height - height) / 2), height, color)
}

/** The mark as the app icon draws it on its tile: the small cut, [APP_ICON_HEIGHT] of the scope. */
fun DrawScope.drawAppIconMark(color: Color) {
    val height = size.minDimension * APP_ICON_HEIGHT
    drawCut(small, size.width / 2, (size.height - height) / 2, height, color)
}
