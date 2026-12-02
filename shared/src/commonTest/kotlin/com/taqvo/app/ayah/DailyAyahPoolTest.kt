package com.taqvo.app.ayah

import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import com.taqvo.app.content.ContentLang
import com.taqvo.app.content.ItemLength
import com.taqvo.app.feature.quran.FakeQuranSource
import com.taqvo.app.feed.FakeContent
import com.taqvo.app.feed.fakeCatalog
import com.taqvo.app.i18n.EnglishPlatformFormat
import com.taqvo.app.notifications.AyahReminderPlanner
import com.taqvo.app.widget.AyahPoolMirrorWriter
import com.taqvo.app.widget.KeyValueStore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant

private class MapStore : KeyValueStore {
    private val map = mutableMapOf<String, String>()
    override fun putString(key: String, value: String) { map[key] = value }
    override fun getString(key: String): String? = map[key]
}

/** The ayahs the widget and the reminders draw from: the feed's, filtered by the reader's themes. */
class DailyAyahPoolTest {

    private val catalog = fakeCatalog()
    private val pool = DailyAyahPool(FakeContent(catalog), FakeQuranSource())

    @Test
    fun `no pick mix or a pick that leaves nothing means every ayah`() {
        assertEquals(catalog.items, DailyAyahPool.pick(catalog.items, emptyList()))
        assertEquals(catalog.items, DailyAyahPool.pick(catalog.items, listOf("mix", "comfort")))
        assertEquals(catalog.items, DailyAyahPool.pick(catalog.items, listOf("unknown")))
    }

    @Test
    fun `themes pick the topics the feed weighs them with, in content order`() {
        // Comfort raises rahmat, sabr and tavakkul; gratitude shukr and tabiat.
        assertEquals(catalog.byTopic.getValue("sabr"), DailyAyahPool.pick(catalog.items, listOf("comfort")))
        val expected = catalog.items.filter { "sabr" in it.topics || "shukr" in it.topics }
        assertEquals(expected, DailyAyahPool.pick(catalog.items, listOf("gratitude", "patience")))
    }

    @Test
    fun `short ayahs picks the short ones`() {
        val picked = DailyAyahPool.pick(catalog.items, listOf("short_ayahs"))
        assertTrue(picked.isNotEmpty())
        assertTrue(picked.all { it.length == ItemLength.SHORT })
    }

    @Test
    fun `entries carry the feed's arabic and translation and quran db's surah names`() = runTest {
        val entries = pool.entries(emptyList(), ContentLang.UZ_CYRL, withTranslation = true)
        assertEquals(catalog.items.size, entries.size)
        val first = entries.first()
        val item = catalog.items.first()
        assertEquals(item.arabic, first.arabic)
        assertEquals("uz-Cyrl ${item.id}", first.translation)
        assertEquals("Al-Fatihah", first.surahLatin)

        val arabicOnly = pool.entries(emptyList(), ContentLang.UZ_CYRL, withTranslation = false)
        assertTrue(arabicOnly.all { it.translation.isEmpty() })
    }

    @Test
    fun `the widget shows the ayah of the latest reminder`() = runTest {
        val tashkent = "Asia/Tashkent"
        val zone = TimeZone.of(tashkent)
        val settings = AyahReminderSettings(enabled = true, count = 5)
        val seed = 99L
        val themes = listOf("patience")
        val format = AyahFormat.TRANSLATION
        val candidates = AyahReminderSource(pool).candidates(themes, format, ContentLang.UZ_CYRL, EnglishPlatformFormat)
        val plan = AyahReminderPlanner.plan(
            settings, candidates, Instant.parse("2026-11-06T01:00:00Z"), tashkent, days = 2, seed = seed,
        )
        val mirror = AyahPoolMirrorWriter.write(
            store = MapStore(),
            entries = pool.entries(themes, ContentLang.UZ_CYRL, withTranslation = true),
            ayahFormat = format,
            lang = ContentLang.UZ_CYRL,
            languageTag = "en",
            format = EnglishPlatformFormat,
            slotMinutes = settings.minutesOfDay(),
            slotSeed = seed,
        )

        assertEquals(10, plan.size)
        for (reminder in plan) {
            val local = reminder.instant.toLocalDateTime(zone)
            val shown = mirror.entryAt(local.date.toEpochDays().toLong(), local.hour * 60 + local.minute)!!
            assertEquals(reminder.body, AyahReminderSource.bodyOf(shown, format))
            // A minute before the next reminder, the card still shows this one's ayah.
            val later = mirror.entryAt(local.date.toEpochDays().toLong(), local.hour * 60 + local.minute + 1)
            assertEquals(shown, later)
        }
    }

    @Test
    fun `the format decides what a reminder says`() {
        val entry = com.taqvo.app.widget.AyahPoolEntry(1, 1, "Al-Fatihah", "الفاتحة", "ar", "tr")
        assertEquals("tr", AyahReminderSource.bodyOf(entry, AyahFormat.TRANSLATION))
        assertEquals("ar", AyahReminderSource.bodyOf(entry, AyahFormat.ARABIC))
        assertEquals("ar\ntr", AyahReminderSource.bodyOf(entry, AyahFormat.ARABIC_TRANSLATION))
        assertEquals("ar", AyahReminderSource.bodyOf(entry.copy(translation = ""), AyahFormat.TRANSLATION))
    }

    @Test
    fun `the widget mirror follows the format`() {
        fun write(format: AyahFormat) = AyahPoolMirrorWriter.write(
            MapStore(), emptyList(), format, ContentLang.UZ_CYRL, "en", EnglishPlatformFormat, listOf(540), 1L,
        )
        assertEquals(false, write(AyahFormat.TRANSLATION).showArabic)
        assertEquals(true, write(AyahFormat.ARABIC_TRANSLATION).showArabic)
        assertEquals(AyahPoolMirrorWriter.NO_TRANSLATION, write(AyahFormat.ARABIC).translationId)
        assertEquals("uz-Cyrl", write(AyahFormat.TRANSLATION).translationId)
    }

    @Test
    fun `the onboarding options are the theme ids`() {
        assertEquals(
            AyahTheme.entries.map { it.id },
            com.taqvo.app.feature.onboarding.ContentType.ALL,
        )
    }
}
