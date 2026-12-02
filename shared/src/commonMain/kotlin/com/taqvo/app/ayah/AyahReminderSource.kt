package com.taqvo.app.ayah

import com.taqvo.app.content.ContentLang
import com.taqvo.app.i18n.PlatformFormat
import com.taqvo.app.i18n.UiLanguage
import com.taqvo.app.notifications.AyahReminderText
import com.taqvo.app.widget.AyahPoolEntry

/**
 * The words the daily ayah reminders can carry, read at schedule time: the [DailyAyahPool] of the
 * reader's themes, the feed's own ayahs and translation, each as [AyahFormat] shows it. The title
 * is the reference, in the interface language's surah naming and digits.
 *
 * The list is the widget's pool, in the widget's order, which is what lets the ayah widget show
 * the ayah of the latest reminder ([com.taqvo.app.widget.AyahSlots]).
 */
class AyahReminderSource(private val pool: DailyAyahPool) {

    suspend fun candidates(
        themeIds: List<String>,
        format: AyahFormat,
        lang: ContentLang,
        platformFormat: PlatformFormat,
    ): List<AyahReminderText> {
        val arabicUi = UiLanguage.of(platformFormat.languageTag()) == UiLanguage.ARABIC
        return pool.entries(themeIds, lang, withTranslation = format != AyahFormat.ARABIC).map { entry ->
            val name = (if (arabicUi) entry.surahArabic else entry.surahLatin).takeIf { it.isNotEmpty() }
            val number = "${platformFormat.localizedDigits(entry.surah)}:${platformFormat.localizedDigits(entry.ayah)}"
            AyahReminderText(
                entry.surah,
                entry.ayah,
                title = listOfNotNull(name, number).joinToString(" · "),
                body = bodyOf(entry, format),
            )
        }
    }

    companion object {
        /** [entry]'s words under [format]; the Arabic whenever there is no translation to show. */
        fun bodyOf(entry: AyahPoolEntry, format: AyahFormat): String {
            val translation = entry.translation.takeIf { it.isNotBlank() }
            return when {
                format == AyahFormat.ARABIC || translation == null -> entry.arabic
                format == AyahFormat.TRANSLATION -> translation
                else -> "${entry.arabic}\n$translation"
            }
        }
    }
}
