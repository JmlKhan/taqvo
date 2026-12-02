package com.taqvo.app.widget

import com.taqvo.app.ayah.AyahFormat
import com.taqvo.app.content.ContentLang
import com.taqvo.app.i18n.EnglishPlatformFormat
import com.taqvo.app.i18n.PlatformFormat
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class FakeStore : KeyValueStore {
    private val map = mutableMapOf<String, String>()
    override fun putString(key: String, value: String) { map[key] = value }
    override fun getString(key: String): String? = map[key]
}

/** A device whose own formatter renders Arabic-Indic digits, whatever its tag says (D2). */
private class ArabicIndicFormat(private val tag: String) : PlatformFormat {
    override fun languageTag() = tag
    override fun localizedDigits(number: Int) =
        number.toString().map { "٠١٢٣٤٥٦٧٨٩"[it - '0'] }.joinToString("")
    override fun clockTime(hour: Int, minute: Int) = "$hour:$minute"
}

/** [AyahPoolMirrorWriter]: the mirror it writes, and the once-only pool seed. */
class AyahPoolMirrorWriterTest {

    private val entries = listOf(
        AyahPoolEntry(13, 28, "Ar-Ra'd", "الرعد", "ar", "uz"),
        AyahPoolEntry(94, 6, "Ash-Sharh", "الشرح", "ar", "uz"),
    )

    private fun write(
        store: KeyValueStore = FakeStore(),
        format: PlatformFormat = EnglishPlatformFormat,
        tag: String = "en-US",
        newSeed: () -> Long = { 1L },
    ) = AyahPoolMirrorWriter.write(
        store, entries, AyahFormat.TRANSLATION, ContentLang.UZ_CYRL, tag, format,
        slotMinutes = listOf(540, 1320), slotSeed = 5L, newSeed = newSeed,
    )

    @Test
    fun writesTheEntriesFormatAndSlots() {
        val store = FakeStore()
        val mirror = write(store)
        assertEquals(entries, mirror.entries)
        assertFalse(mirror.showArabic)
        assertFalse(mirror.translationRtl)
        assertEquals(listOf(540, 1320), mirror.slotMinutes)
        assertEquals(5L, mirror.slotSeed)
        assertTrue(mirror.showsTranslation)
        assertEquals(mirror, AyahPoolMirror.read(store))
    }

    @Test
    fun seedIsWrittenOnlyOnce() {
        val store = FakeStore()
        write(store, newSeed = { 111L })
        write(store, newSeed = { 222L })
        assertEquals(111L, AyahPoolMirror.seed(store))
    }

    @Test
    fun theDigitChoiceComesFromTheFormatNotTheLanguageTag() {
        // `ar-LY` defaults to Western digits under CLDR, but this device's formatter draws
        // Arabic-Indic ones: the mirror has to record what the *app* draws (D2).
        assertTrue(write(format = ArabicIndicFormat("ar-LY"), tag = "ar-LY").arabicIndicDigits)
        assertEquals(false, WidgetDigits.defaultsToArabicIndic("ar-LY"))
        assertFalse(write().arabicIndicDigits)
    }

    @Test
    fun noSeedIsWrittenBeforeTheFirstWrite() {
        assertNull(AyahPoolMirror.seed(FakeStore()))
    }
}
