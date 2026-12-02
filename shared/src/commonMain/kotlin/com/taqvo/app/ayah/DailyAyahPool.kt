package com.taqvo.app.ayah

import com.taqvo.app.content.ContentItem
import com.taqvo.app.content.ContentLang
import com.taqvo.app.content.ContentSource
import com.taqvo.app.content.ItemLength
import com.taqvo.app.content.translationOf
import com.taqvo.app.feed.TopicWeights
import com.taqvo.app.quran.QuranSource
import com.taqvo.app.widget.AyahPoolEntry

/**
 * The ayahs the widget and the daily reminders draw from: the feed's own content.db, its Arabic
 * and its translation in the feed's language, so all three show the same words.
 *
 * The widget and the reminders must read the very same list, in the same order: each picks its
 * ayah by index ([com.taqvo.app.widget.AyahSlots]), and that is what makes the card show the
 * ayah of the latest reminder. The surah names come from quran.db, since content.db has none.
 */
class DailyAyahPool(private val content: ContentSource, private val quran: QuranSource) {

    /**
     * The pool for a reader who picked [themeIds] on onboarding screen 05, in content order.
     * [withTranslation] false leaves every translation empty, for the "Arabic only" format.
     */
    suspend fun entries(themeIds: Collection<String>, lang: ContentLang, withTranslation: Boolean): List<AyahPoolEntry> {
        val surahs = quran.surahs().associateBy { it.number }
        return pick(content.catalog().items, themeIds).mapNotNull { item ->
            val surah = item.surah ?: return@mapNotNull null
            val ayah = item.ayah ?: return@mapNotNull null
            val info = surahs[surah]
            AyahPoolEntry(
                surah = surah,
                ayah = ayah,
                surahLatin = info?.nameLatin.orEmpty(),
                surahArabic = info?.nameArabic.orEmpty(),
                arabic = item.arabic,
                translation = if (withTranslation) content.translationOf(item, lang)?.first.orEmpty() else "",
            )
        }
    }

    companion object {
        /**
         * The ayahs of [themeIds]: their union, through the same theme-to-topic mapping the feed
         * weighs its topics with ([TopicWeights]). No pick, "mix", or picks that leave nothing
         * all mean every ayah: a reminder is never left with nothing to say.
         */
        fun pick(items: List<ContentItem>, themeIds: Collection<String>): List<ContentItem> {
            val ayahs = items.filter { it.surah != null && it.ayah != null }
            if (themeIds.isEmpty() || AyahTheme.MIX.id in themeIds) return ayahs
            val topics = themeIds.flatMap(TopicWeights::topicsFor).toSet()
            val short = AyahTheme.SHORT.id in themeIds
            val picked = ayahs.filter { item ->
                (short && item.length == ItemLength.SHORT) || item.topics.any { it in topics }
            }
            return picked.ifEmpty { ayahs }
        }
    }
}
