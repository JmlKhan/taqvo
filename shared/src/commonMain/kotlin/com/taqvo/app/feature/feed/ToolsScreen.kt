package com.taqvo.app.feature.feed

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.taqvo.app.content.FeedCard
import com.taqvo.app.design.HubInk
import com.taqvo.app.design.TaqvoText
import com.taqvo.app.design.components.drawCheck
import com.taqvo.app.design.components.drawChevron
import com.taqvo.app.design.components.drawClose
import com.taqvo.app.design.components.drawFlame
import com.taqvo.app.design.components.drawHeart
import com.taqvo.app.design.components.drawSliders
import com.taqvo.app.feed.DailyGoal
import com.taqvo.app.feed.FeedTheme
import com.taqvo.app.i18n.LocalPlatformFormat
import com.taqvo.app.resources.Res
import com.taqvo.app.resources.feed_a11y_day_done
import com.taqvo.app.resources.feed_a11y_day_open
import com.taqvo.app.resources.feed_a11y_goal
import com.taqvo.app.resources.feed_favorites_title
import com.taqvo.app.resources.feed_nav_tools
import com.taqvo.app.resources.feed_share_close
import com.taqvo.app.resources.feed_streak_title
import com.taqvo.app.resources.feed_tools_worship
import com.taqvo.app.resources.onboarding_widget_cta_add
import com.taqvo.app.resources.settings_widgets
import com.taqvo.app.resources.tab_settings
import com.taqvo.app.resources.widgets_on_home

/** One tile on Ilovalar: a line drawing above its name. */
class ToolTile(val label: String, val glyph: DrawScope.(Color) -> Unit, val onClick: () -> Unit)

/** What Ilovalar shows besides its tiles: the streak's week, today's goal, and the widget card's preview. */
class ToolsHubState(
    val streak: Int,
    val streakWeek: List<Boolean>,
    val today: LocalDate,
    val likesToday: Int,
    val preview: FeedCard?,
    val theme: FeedTheme,
)

class ToolsHubActions(
    val onClose: () -> Unit,
    val onSettings: () -> Unit,
    val onStreak: () -> Unit,
    val onWidgets: () -> Unit,
    val onFavorites: () -> Unit,
)

/**
 * Ilovalar (v3 design): the streak's week, the widgets card, the worship tiles three to a row, and
 * the saved cards with today's goal. Settings is the pill at the top; the close button goes home.
 */
@Composable
fun ToolsScreen(state: ToolsHubState, tiles: List<ToolTile>, actions: ToolsHubActions) {
    Column(
        Modifier
            .fillMaxSize()
            .background(HubInk.ground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HubHeader(actions)
        Text(
            stringResource(Res.string.feed_nav_tools),
            color = HubInk.ink,
            style = TaqvoText.screenTitle.copy(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Medium, letterSpacing = (-0.03).em),
            modifier = Modifier.padding(top = 4.dp).semantics { heading() },
        )
        StreakCard(state, actions.onStreak)
        WidgetsCard(state, actions.onWidgets)
        Text(
            stringResource(Res.string.feed_tools_worship),
            color = HubInk.ink,
            style = TaqvoText.rowLabel.copy(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium),
            modifier = Modifier.padding(top = 8.dp).semantics { heading() },
        )
        TileGrid(tiles)
        SavedRow(state.likesToday, actions.onFavorites)
    }
}

@Composable
private fun HubHeader(actions: ToolsHubActions) {
    val closeLabel = stringResource(Res.string.feed_share_close)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(HubInk.surface)
                .clickable(onClick = actions.onClose)
                .semantics { role = Role.Button; contentDescription = closeLabel },
            contentAlignment = Alignment.Center,
        ) { Canvas(Modifier.size(18.dp).clearAndSetSemantics {}) { drawClose(HubInk.ink) } }
        Spacer(Modifier.weight(1f))
        Row(
            Modifier
                .heightIn(min = 48.dp)
                .clip(CircleShape)
                .background(HubInk.surface)
                .clickable(onClick = actions.onSettings)
                .semantics(mergeDescendants = true) { role = Role.Button }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Canvas(Modifier.size(18.dp).clearAndSetSemantics {}) { drawSliders(HubInk.ink) }
            Spacer(Modifier.width(8.dp))
            Text(stringResource(Res.string.tab_settings), color = HubInk.ink, style = TaqvoText.rowLabel.copy(fontSize = 15.sp, fontWeight = FontWeight.Medium))
        }
    }
}

/** The flame with the streak's length, and the seven days ending today; a tap opens the streak sheet. */
@Composable
private fun StreakCard(state: ToolsHubState, onClick: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    val format = LocalPlatformFormat.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(HubInk.card)
            .border(1.dp, HubInk.cardRim, shape)
            .clickable(onClick = onClick)
            .semantics { role = Role.Button }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            Modifier.size(56.dp).clip(RoundedCornerShape(18.dp)).background(HubInk.ink).clearAndSetSemantics {},
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Canvas(Modifier.size(20.dp)) { drawFlame(if (state.streak > 0) HubInk.flame else HubInk.onInk) }
            Text(format.localizedDigits(state.streak), color = HubInk.onInk, style = TaqvoText.rowLabel.copy(fontSize = 16.sp, lineHeight = 18.sp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(Res.string.feed_streak_title, state.streak), color = HubInk.ink, style = TaqvoText.rowLabel.copy(fontSize = 15.sp))
            StreakWeek(state.today, state.streakWeek)
        }
    }
}

/** Seven days ending today, oldest first: the date over a filled check for a day done, a plain dot for the rest. */
@Composable
private fun StreakWeek(today: LocalDate, done: List<Boolean>) {
    val format = LocalPlatformFormat.current
    val doneLabel = stringResource(Res.string.feed_a11y_day_done)
    val openLabel = stringResource(Res.string.feed_a11y_day_open)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        done.forEachIndexed { i, isDone ->
            val day = today.minus(DatePeriod(days = done.size - 1 - i))
            val dayNumber = format.localizedDigits(day.day)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = "$dayNumber, ${if (isDone) doneLabel else openLabel}" },
            ) {
                Text(
                    dayNumber,
                    color = if (day == today) HubInk.ink else HubInk.dayLabel,
                    style = TaqvoText.caption.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium),
                    modifier = Modifier.clearAndSetSemantics {},
                )
                Box(
                    Modifier.size(28.dp).clip(CircleShape).background(if (isDone) HubInk.ink else HubInk.dayOpen),
                    contentAlignment = Alignment.Center,
                ) { if (isDone) Canvas(Modifier.size(14.dp)) { drawCheck(HubInk.onInk) } }
            }
        }
    }
}

/** The widgets card: what the widget is, the button that adds it, and today's card drawn small on the chosen theme. */
@Composable
private fun WidgetsCard(state: ToolsHubState, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(26.dp))
            .background(HubInk.ink)
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) { role = Role.Button }
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            Modifier.weight(1f).fillMaxHeight().padding(start = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(Res.string.settings_widgets), color = HubInk.onInk, style = TaqvoText.rowLabel.copy(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Medium))
                Text(stringResource(Res.string.widgets_on_home), color = HubInk.onInkMuted, style = TaqvoText.caption.copy(lineHeight = 20.sp))
            }
            Spacer(Modifier.height(12.dp))
            Text(
                stringResource(Res.string.onboarding_widget_cta_add),
                color = HubInk.ink,
                style = TaqvoText.caption.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.clip(CircleShape).background(HubInk.ground).heightIn(min = 36.dp).padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
        WidgetPreviewTile(state)
    }
}

@Composable
private fun WidgetPreviewTile(state: ToolsHubState) {
    Box(
        Modifier
            .width(146.dp)
            .heightIn(min = 112.dp)
            .fillMaxHeight()
            .clip(RoundedCornerShape(22.dp))
            .clearAndSetSemantics {},
    ) {
        Image(painterResource(state.theme.thumb), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color(0x1A181E08), 1f to Color(0xCC181E08))))
        val card = state.preview
        if (card?.translation != null) {
            Column(Modifier.align(Alignment.CenterStart).padding(horizontal = 11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(card.translation, color = Color.White, style = TaqvoText.caption.copy(fontSize = 13.sp, lineHeight = 18.sp), maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(card.reference, color = Color(0xFFE3E5D3), style = TaqvoText.caption.copy(fontSize = 10.5.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** The worship tiles, three to a row; a short last row keeps its tiles the width of the others. */
@Composable
private fun TileGrid(tiles: List<ToolTile>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        tiles.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { tile -> ToolTileView(tile, Modifier.weight(1f).fillMaxHeight()) }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun ToolTileView(tile: ToolTile, modifier: Modifier) {
    Column(
        modifier
            .heightIn(min = 96.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(HubInk.surface)
            .clickable(onClick = tile.onClick)
            .semantics(mergeDescendants = true) { role = Role.Button }
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Canvas(Modifier.size(24.dp).clearAndSetSemantics {}) { tile.glyph(this, HubInk.ink) }
        Spacer(Modifier.height(8.dp))
        Text(tile.label, color = HubInk.ink, style = TaqvoText.caption.copy(lineHeight = 18.sp, fontWeight = FontWeight.Medium))
    }
}

/** The saved cards, with today's goal beside them: the goal is counted in hearts. */
@Composable
private fun SavedRow(likesToday: Int, onClick: () -> Unit) {
    val forward = LocalLayoutDirection.current == LayoutDirection.Ltr
    val shown = likesToday.coerceAtMost(DailyGoal.TARGET)
    val goalLabel = stringResource(Res.string.feed_a11y_goal, shown, DailyGoal.TARGET)
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(HubInk.surface)
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) { role = Role.Button }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Canvas(Modifier.size(24.dp).clearAndSetSemantics {}) { drawHeart(HubInk.ink, filled = false) }
        Text(stringResource(Res.string.feed_favorites_title), color = HubInk.ink, style = TaqvoText.rowLabel.copy(fontSize = 16.sp, fontWeight = FontWeight.Medium), modifier = Modifier.weight(1f))
        Text("$shown / ${DailyGoal.TARGET}", color = HubInk.muted, style = TaqvoText.caption, modifier = Modifier.semantics { contentDescription = goalLabel })
        Canvas(Modifier.size(18.dp).clearAndSetSemantics {}) { drawChevron(HubInk.ink, forward) }
    }
}
