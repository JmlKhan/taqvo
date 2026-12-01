package com.taqvo.app.design.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser

/**
 * Tazkir's mark: a calendar with a domed mosque and crescent inside and a bell over its corner. Its path
 * data comes from tools/app-icons.py (LogoPaths.kt), the same source as the launcher and store icons.
 * Below [SMALL_BELOW_DP] tall the crescent and finial are left out, as on the notification icon.
 */
private fun path(d: String): Path = PathParser().parsePathString(d).toPath()

private val ink: List<Path> by lazy { listOf(LOGO_FRAME, LOGO_RINGS, LOGO_DOME).map(::path) }
private val crown: List<Path> by lazy { listOf(LOGO_FINIAL, LOGO_MOON).map(::path) }
private val bell: Path by lazy { path(LOGO_BELL) }

/** Below this height (dp) the mark drops its crescent and finial, which would be under a pixel. */
const val SMALL_BELOW_DP = 24f

/** The mark's width over its height, for a caller that lays something out beside it. */
const val LOGO_ASPECT = LOGO_BOX_W / LOGO_BOX_H

/** The mark's height as a share of the square [drawLogo] fills. */
private const val LOGO_HEIGHT = 0.6f

/** The mark's height as a share of the tile on the app icon (the launcher, the App Store). */
private const val APP_ICON_HEIGHT = 0.64f

/**
 * The mark [height] tall with the top of its box at [topCentre]: the calendar and mosque in [color], the
 * bell in [accent]. A translucent colour is applied to the mark as a whole, so its overlapping parts
 * don't show through each other.
 */
fun DrawScope.drawLogoAt(topCentre: Offset, height: Float, color: Color, accent: Color = color) {
    val k = height / LOGO_BOX_H
    val width = LOGO_BOX_W * k
    val alpha = maxOf(color.alpha, accent.alpha)
    val layered = alpha < 1f
    if (layered) {
        val bounds = Rect(topCentre.x - width / 2, topCentre.y, topCentre.x + width / 2, topCentre.y + height)
        drawIntoCanvas { it.saveLayer(bounds, Paint().apply { this.alpha = alpha }) }
    }
    val solid = { c: Color -> if (layered) c.copy(alpha = c.alpha / alpha) else c }
    withTransform({
        translate(topCentre.x - (LOGO_BOX_X + LOGO_BOX_W / 2) * k, topCentre.y - LOGO_BOX_Y * k)
        scale(k, k, Offset.Zero)
    }) {
        val parts = if (height / density < SMALL_BELOW_DP) ink else ink + crown
        parts.forEach { drawPath(it, solid(color)) }
        drawPath(bell, solid(accent))
    }
    if (layered) drawIntoCanvas { it.restore() }
}

/** The mark centred in the scope, [LOGO_HEIGHT] of its shorter side tall. */
fun DrawScope.drawLogo(color: Color, accent: Color = color) {
    val height = size.minDimension * LOGO_HEIGHT
    drawLogoAt(Offset(size.width / 2, (size.height - height) / 2), height, color, accent)
}

/** The mark as the app icon draws it on its tile: [APP_ICON_HEIGHT] of the scope, centred. */
fun DrawScope.drawAppIconMark(color: Color, accent: Color = color) {
    val height = size.minDimension * APP_ICON_HEIGHT
    drawLogoAt(Offset(size.width / 2, (size.height - height) / 2), height, color, accent)
}
