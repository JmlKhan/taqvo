package com.taqvo.app.ayah

import kotlinx.coroutines.test.runTest
import com.taqvo.app.feature.quran.FakeQuranSource
import com.taqvo.app.i18n.EnglishPlatformFormat
import com.taqvo.app.i18n.PlatformFormat
import com.taqvo.app.quran.Ayah
import com.taqvo.app.quran.ReadingSettings
import com.taqvo.app.quran.Revelation
import com.taqvo.app.quran.Surah
import kotlin.test.Test
import kotlin.test.assertEquals

/** The daily ayah reminder's words follow the interface's script, though the translation is Cyrillic only. */
class AyahReminderSourceTest {

    private val cyrillic = "Иймон келтирганлар ва Аллоҳнинг зикри ила қалблари ором топганлар."

    private val quran = FakeQuranSource(
        surahList = listOf(Surah(13, "الرعد", "Ar-Ra'd", "The Thunder", Revelation.MADANI, 43, 249, 13)),
        ayahsBySurah = mapOf(13 to listOf(Ayah(13, 28, "ٱلَّذِينَ ءَامَنُوا۟", 252, 13, 0, 0))),
        translationTextsById = mapOf("uz.sodik" to mapOf(13 to mapOf(28 to cyrillic))),
    )

    private class Tagged(private val tag: String) : PlatformFormat by EnglishPlatformFormat {
        override fun languageTag(): String = tag
    }

    private suspend fun body(languageTag: String) =
        AyahReminderSource(quran).candidates(
            themeIds = emptyList(),
            format = AyahFormat.TRANSLATION,
            reading = ReadingSettings(translationId = "uz.sodik"),
            platformFormat = Tagged(languageTag),
        ).single().body

    @Test
    fun latinUzbekReadsTheCyrillicTranslationInLatin() = runTest {
        assertEquals("Iymon keltirganlar va Allohning zikri ila qalblari orom topganlar.", body("uz"))
    }

    @Test
    fun cyrillicUzbekKeepsTheTranslationAsItIs() = runTest {
        assertEquals(cyrillic, body("uz-Cyrl"))
    }
}
