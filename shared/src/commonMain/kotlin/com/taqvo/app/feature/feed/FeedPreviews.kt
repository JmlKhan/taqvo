package com.taqvo.app.feature.feed

import androidx.compose.runtime.Composable
import kotlinx.datetime.LocalDate
import com.taqvo.app.ayah.AyahFormat
import com.taqvo.app.content.ContentItem
import com.taqvo.app.content.ContentLang
import com.taqvo.app.content.FeedCard
import com.taqvo.app.content.ItemLength
import com.taqvo.app.design.components.drawBell
import com.taqvo.app.design.components.drawBook
import com.taqvo.app.design.components.drawHorizon
import com.taqvo.app.design.components.drawKaaba
import com.taqvo.app.design.components.drawMihrab
import com.taqvo.app.design.components.drawMisbaha
import com.taqvo.app.feed.FeedTextStyle
import com.taqvo.app.feed.FeedThemes
import com.taqvo.app.feed.FeedUiState

// The v3 home screen and Ilovalar with sample data, for the IDE's preview pane only. The @Preview
// entries live in androidApp's debug source set (the VS Code previewer renders only that module);
// these are public so they can be called from there. The dua is Ibrahim 14:41, as in the design.

private val SampleCard = FeedCard(
    item = ContentItem(
        id = "preview-14-41",
        type = "dua",
        surah = 14,
        ayah = 41,
        arabic = "رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ",
        length = ItemLength.SHORT,
        primaryTopic = "forgiveness",
        topics = listOf("forgiveness"),
    ),
    translation = "Our Lord, forgive me, my parents and the believers on the Day the reckoning is established.",
    reference = "Ibrahim 14:41",
    lang = ContentLang.FALLBACK,
)

private val SampleToday = LocalDate(2026, 11, 29)

/** The home screen over the default theme with one dua card. */
@Composable
fun FeedHomeSample(likesToday: Int, chips: Boolean) {
    FeedScreen(
        state = FeedUiState(loading = false, day = SampleToday, cards = listOf(SampleCard), likesToday = likesToday, streak = 3),
        format = AyahFormat.ARABIC_TRANSLATION,
        style = FeedTextStyle(),
        theme = FeedThemes.of(FeedThemes.DEFAULT_ID),
        showGuideChip = chips,
        showHelpChip = chips,
        actions = FeedActions(
            onSettled = {}, onLike = {}, onDoubleTap = {}, onShare = {}, onNote = {},
            top = FeedTopActions(onReminders = {}, onGuide = {}, onGuideDone = {}, onHelp = {}, onHelpClose = {}, onGoal = {}),
            onThemes = {}, onTools = {}, onRetry = {}, onCelebrated = {},
        ),
    )
}

/** Ilovalar with sample tiles and a streak [week], oldest day first. */
@Composable
fun ToolsHubSample(streak: Int, week: List<Boolean>) {
    val tiles = listOf(
        ToolTile("Prayer", { drawMihrab(it) }, {}),
        ToolTile("Quran", { drawBook(it) }, {}),
        ToolTile("Duas", { drawHorizon(it) }, {}),
        ToolTile("Qibla", { drawKaaba(it) }, {}),
        ToolTile("Tasbeeh", { drawMisbaha(it) }, {}),
        ToolTile("Daily ayahs", { drawBell(it) }, {}),
    )
    ToolsScreen(
        state = ToolsHubState(
            streak = streak,
            streakWeek = week,
            today = SampleToday,
            likesToday = 1,
            preview = SampleCard,
            theme = FeedThemes.of(FeedThemes.DEFAULT_ID),
        ),
        tiles = tiles,
        actions = ToolsHubActions(onClose = {}, onSettings = {}, onStreak = {}, onWidgets = {}, onFavorites = {}),
    )
}

