package com.taqvo.app.widget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** In-memory [KeyValueStore] double, kept local to this test until a shared one exists. */
private class FakeKeyValueStore : KeyValueStore {
    private val values = mutableMapOf<String, String>()
    override fun putString(key: String, value: String) {
        values[key] = value
    }
    override fun getString(key: String): String? = values[key]
}

class AyahPoolMirrorTest {

    // Field/entry separators, built from the escapes rather than pasted as literal control
    // characters (per the format's own rule: never paste U+001E/U+001F raw into source).
    private val fs = '\u001F'.toString()
    private val rs = '\u001E'.toString()

    private val entryOne = AyahPoolEntry(
        surah = 9,
        ayah = 51,
        surahLatin = "At-Tawbah",
        surahArabic = "التوبة",
        arabic = "قُلْ لَنْ يُصِيبَنَا إِلَّا مَا كَتَبَ اللَّهُ لَنَا",
        translation = "Say, \"Never will we be struck except by what Allah has decreed for us\"",
    )
    private val entryTwo = AyahPoolEntry(
        surah = 65,
        ayah = 3,
        surahLatin = "At-Talaq",
        surahArabic = "الطلاق",
        // Deliberately containing characters that are field/entry separators in *other* wire
        // formats (| ; =) and an embedded newline, to prove only U+001E/U+001F matter here.
        arabic = "وَمَنْ يَتَّقِ اللَّهَ | يَجْعَلْ لَهُ ; مَخْرَجًا = مِنْ\nحَيْثُ",
        translation = "And whoever fears Allah = He will make; for him | a way\nout",
    )
    private val mirror = AyahPoolMirror(
        languageTag = "en-US",
        translationId = "en.sahih",
        translationRtl = false,
        arabicIndicDigits = false,
        entries = listOf(entryOne, entryTwo),
        showArabic = false,
        slotMinutes = listOf(540, 735, 930),
        slotSeed = -7L,
    )

    /** A version-3 header with these fields, for the malformed-input cases. */
    private fun header(vararg fields: String) = fields.joinToString(fs)
    private val goodHeader = arrayOf("3", "en-US", "uz-Cyrl", "0", "0", "0", "540,735", "7")

    // -- serialize / deserialize round trip --------------------------------------------------

    @Test
    fun roundTripsEntriesContainingOtherFormatsSeparatorsAndArabicText() {
        val restored = AyahPoolMirror.deserialize(AyahPoolMirror.serialize(mirror))
        assertEquals(mirror, restored)
    }

    @Test
    fun roundTripsWhenTranslationIsOff() {
        val noTranslation = mirror.copy(
            translationId = "none",
            entries = mirror.entries.map { it.copy(translation = "") },
        )
        val restored = AyahPoolMirror.deserialize(AyahPoolMirror.serialize(noTranslation))
        assertEquals(noTranslation, restored)
        assertFalse(restored!!.showsTranslation)
    }

    @Test
    fun showsTranslationIsTrueWhenAnyEntryHasNonEmptyTranslationAndIdIsNotNone() {
        assertTrue(mirror.showsTranslation)
    }

    @Test
    fun showsTranslationIsFalseWhenEveryEntryTranslationIsEmptyEvenIfIdIsSet() {
        val allEmpty = mirror.copy(entries = mirror.entries.map { it.copy(translation = "") })
        assertFalse(allEmpty.showsTranslation)
    }

    @Test
    fun roundTripsTheArabicIndicDigitChoice() {
        // The app's own answer, not one derived from the tag: an Arabic UI on a device whose ICU
        // data keeps Western digits writes `false` under an `ar` tag, and that has to survive the
        // wire (D2).
        val arabicIndic = mirror.copy(languageTag = "ar-LY", arabicIndicDigits = true)
        val restored = AyahPoolMirror.deserialize(AyahPoolMirror.serialize(arabicIndic))
        assertEquals(arabicIndic, restored)
        assertEquals(true, restored?.arabicIndicDigits)

        val western = mirror.copy(languageTag = "ar-EG", arabicIndicDigits = false)
        assertEquals(false, AyahPoolMirror.deserialize(AyahPoolMirror.serialize(western))?.arabicIndicDigits)
    }

    @Test
    fun theSerialisedHeaderCarriesVersionThree() {
        assertEquals("3", AyahPoolMirror.serialize(mirror).substringBefore(fs))
    }

    @Test
    fun roundTripsTheFormatAndTheSlots() {
        val restored = AyahPoolMirror.deserialize(AyahPoolMirror.serialize(mirror))!!
        assertFalse(restored.showArabic)
        assertEquals(listOf(540, 735, 930), restored.slotMinutes)
        assertEquals(-7L, restored.slotSeed)

        val arabic = mirror.copy(showArabic = true, slotMinutes = emptyList())
        assertEquals(arabic, AyahPoolMirror.deserialize(AyahPoolMirror.serialize(arabic)))
    }

    @Test
    fun theArabicIsDrawnWhenAskedForOrWhenThereIsNoTranslation() {
        assertFalse(mirror.showsArabicFor(entryOne))
        assertTrue(mirror.copy(showArabic = true).showsArabicFor(entryOne))
        assertTrue(mirror.showsArabicFor(entryOne.copy(translation = "")))
        val noTranslation = mirror.copy(translationId = "none", entries = mirror.entries.map { it.copy(translation = "") })
        assertTrue(noTranslation.showsArabicFor(noTranslation.entries.first()))
    }

    @Test
    fun roundTripsRtlTranslation() {
        val rtl = mirror.copy(translationRtl = true)
        val restored = AyahPoolMirror.deserialize(AyahPoolMirror.serialize(rtl))
        assertEquals(true, restored?.translationRtl)
    }

    @Test
    fun roundTripsWithNoEntries() {
        val empty = mirror.copy(entries = emptyList())
        val restored = AyahPoolMirror.deserialize(AyahPoolMirror.serialize(empty))
        assertEquals(empty, restored)
    }

    // -- malformed input ----------------------------------------------------------------------

    @Test
    fun emptyStringDeserializesToNull() {
        assertNull(AyahPoolMirror.deserialize(""))
    }

    @Test
    fun garbageDeserializesToNull() {
        assertNull(AyahPoolMirror.deserialize("not a valid mirror at all"))
    }

    @Test
    fun aFutureVersionDeserializesToNull() {
        val futureVersion = header("4", "en-US", "uz-Cyrl", "0", "0", "0", "540", "7")
        assertNull(AyahPoolMirror.deserialize(futureVersion))
    }

    @Test
    fun aVersionTwoMirrorDeserializesToNull() {
        // Version 2 had no format or slots; the widgets rewrite it (Android) or wait for the app (iOS).
        val versionTwo = listOf("2", "en-US", "en.sahih", "0", "0").joinToString(fs)
        val entry = listOf("9", "51", "At-Tawbah", "التوبة", "text", "trans").joinToString(fs)
        assertNull(AyahPoolMirror.deserialize(versionTwo + rs + entry))
    }

    @Test
    fun aBadFormatFieldDeserializesToNull() {
        val fields = goodHeader.copyOf().also { it[5] = "yes" }
        assertNull(AyahPoolMirror.deserialize(header(*fields)))
    }

    @Test
    fun aBadSlotListDeserializesToNull() {
        assertNull(AyahPoolMirror.deserialize(header(*goodHeader.copyOf().also { it[6] = "540,noon" })))
        assertNull(AyahPoolMirror.deserialize(header(*goodHeader.copyOf().also { it[6] = "1440" })))
        assertNull(AyahPoolMirror.deserialize(header(*goodHeader.copyOf().also { it[7] = "seed" })))
    }

    @Test
    fun aWellFormedHeaderAloneDeserializes() {
        val restored = AyahPoolMirror.deserialize(header(*goodHeader))
        assertEquals(listOf(540, 735), restored?.slotMinutes)
        assertEquals(7L, restored?.slotSeed)
    }

    @Test
    fun aVersionOneMirrorDeserializesToNull() {
        // The version-1 header has no digit field, and there is nothing honest to default it to
        // (D2): the widgets treat "no mirror" as "write one" (Android) or "show the placeholder"
        // (iOS), which is the right behaviour for a mirror left by the previous build.
        val versionOne = listOf("1", "en-US", "en.sahih", "0").joinToString(fs)
        val entry = listOf("9", "51", "At-Tawbah", "التوبة", "text", "trans").joinToString(fs)
        assertNull(AyahPoolMirror.deserialize(versionOne + rs + entry))
    }

    @Test
    fun aHeaderMissingTheSlotFieldsDeserializesToNull() {
        assertNull(AyahPoolMirror.deserialize(header(*goodHeader.copyOfRange(0, 6))))
    }

    @Test
    fun aDigitFieldThatIsNotZeroOrOneDeserializesToNull() {
        assertNull(AyahPoolMirror.deserialize(header(*goodHeader.copyOf().also { it[4] = "yes" })))
    }

    @Test
    fun anEntryWithFiveFieldsDeserializesToNull() {
        // Five fields: missing the trailing translation field.
        val shortEntry = listOf("9", "51", "At-Tawbah", "التوبة", "text").joinToString(fs)
        assertNull(AyahPoolMirror.deserialize(header(*goodHeader) + rs + shortEntry))
    }

    @Test
    fun anEntryWithNonIntegerSurahDeserializesToNull() {
        val badEntry = listOf("nine", "51", "At-Tawbah", "التوبة", "text", "trans").joinToString(fs)
        assertNull(AyahPoolMirror.deserialize(header(*goodHeader) + rs + badEntry))
    }

    @Test
    fun aStrayTrailingEmptyEntryBlockIsMalformedNotTolerated() {
        // A trailing entry separator leaves an empty final block after split — not tolerated.
        val serialized = AyahPoolMirror.serialize(mirror)
        assertNull(AyahPoolMirror.deserialize(serialized + rs))
    }

    @Test
    fun aTranslationEndingInNewlineRoundTripsUnchanged() {
        // A newline inside a field is ordinary content per the format (spec §4) — even when
        // it's the very last character of the very last entry's translation, right before the
        // end of the whole string.
        val withTrailingNewline = mirror.copy(
            entries = mirror.entries.mapIndexed { i, e ->
                if (i == mirror.entries.lastIndex) e.copy(translation = e.translation + "\n") else e
            },
        )
        val restored = AyahPoolMirror.deserialize(AyahPoolMirror.serialize(withTrailingNewline))
        assertEquals(withTrailingNewline, restored)
    }

    @Test
    fun aHeaderWithTheWrongFieldCountDeserializesToNull() {
        val tooFewFields = listOf("3", "en-US", "uz-Cyrl").joinToString(fs)
        assertNull(AyahPoolMirror.deserialize(tooFewFields))
    }

    // -- entryAt / slots -----------------------------------------------------------------------

    @Test
    fun entryAtIsTheLatestSlotsDraw() {
        val epochDay = 20705L
        val expected = AyahSlots.indexAt(epochDay, 800, mirror.slotMinutes, mirror.slotSeed, mirror.entries.size)!!
        assertEquals(mirror.entries[expected], mirror.entryAt(epochDay, 800))
    }

    @Test
    fun entryAtOnEmptyEntriesIsNull() {
        val empty = mirror.copy(entries = emptyList())
        assertNull(empty.entryAt(20705L, 800))
    }

    // -- store read / write --------------------------------------------------------------------

    @Test
    fun writeThenReadRoundTripsThroughTheStore() {
        val store = FakeKeyValueStore()
        AyahPoolMirror.write(store, mirror)
        assertEquals(mirror, AyahPoolMirror.read(store))
    }

    @Test
    fun readOnAnEmptyStoreIsNull() {
        assertNull(AyahPoolMirror.read(FakeKeyValueStore()))
    }

    @Test
    fun writeStoresOnlyUnderTheMirrorKeyNotTheSeedKey() {
        val store = FakeKeyValueStore()
        AyahPoolMirror.write(store, mirror)
        assertNull(AyahPoolMirror.seed(store))
    }

    // -- the feed's card -------------------------------------------------------------------------

    @Test
    fun theFeedsCardShowsInsteadOfTheRemindersTurn() {
        val store = FakeKeyValueStore()
        AyahPoolMirror.write(store, mirror)
        assertEquals(entryOne, AyahPoolMirror.read(store)!!.copy(entries = listOf(entryOne)).entryAt(20_000, 600))
        AyahPoolMirror.writeFeedEntry(store, entryTwo)
        val read = AyahPoolMirror.read(store)!!
        assertEquals(entryTwo, read.feedEntry)
        // Every hour of every day: the feed leads until it moves.
        for (minute in listOf(0, 539, 540, 800, 1439)) assertEquals(entryTwo, read.entryAt(20_000, minute))
    }

    @Test
    fun theFeedsCardRoundTripsItsSeparatorsAndClears() {
        val store = FakeKeyValueStore()
        AyahPoolMirror.writeFeedEntry(store, entryTwo)
        assertEquals(entryTwo, AyahPoolMirror.feedEntry(store))
        AyahPoolMirror.writeFeedEntry(store, null)
        assertNull(AyahPoolMirror.feedEntry(store))
    }

    @Test
    fun withoutTheFeedsCardTheRemindersTurnShows() {
        val store = FakeKeyValueStore()
        AyahPoolMirror.write(store, mirror)
        val read = AyahPoolMirror.read(store)!!
        assertNull(read.feedEntry)
        assertEquals(mirror.entryAt(20_000, 600), read.entryAt(20_000, 600))
    }

    @Test
    fun aMalformedFeedCardIsIgnored() {
        val store = FakeKeyValueStore()
        store.putString(AyahPoolMirror.FEED_KEY, "not${fs}an entry")
        assertNull(AyahPoolMirror.feedEntry(store))
    }

    // -- seed -----------------------------------------------------------------------------------

    @Test
    fun writeSeedThenSeedRoundTrips() {
        val store = FakeKeyValueStore()
        AyahPoolMirror.writeSeed(store, 8_675_309L)
        assertEquals(8_675_309L, AyahPoolMirror.seed(store))
    }

    @Test
    fun seedIsNullWhenAbsent() {
        assertNull(AyahPoolMirror.seed(FakeKeyValueStore()))
    }

    @Test
    fun seedIsNullWhenStoredValueIsNotALong() {
        val store = FakeKeyValueStore()
        store.putString(AyahPoolMirror.SEED_KEY, "not-a-long")
        assertNull(AyahPoolMirror.seed(store))
    }

    @Test
    fun negativeSeedsRoundTrip() {
        val store = FakeKeyValueStore()
        AyahPoolMirror.writeSeed(store, -42L)
        assertEquals(-42L, AyahPoolMirror.seed(store))
    }
}
