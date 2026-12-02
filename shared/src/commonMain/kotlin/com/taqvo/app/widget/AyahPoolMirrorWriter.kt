package com.taqvo.app.widget

import com.taqvo.app.ayah.AyahFormat
import com.taqvo.app.content.ContentLang
import com.taqvo.app.i18n.PlatformFormat
import kotlin.random.Random

/**
 * Writes the ayah widget's mirror (design spec §4) from the [com.taqvo.app.ayah.DailyAyahPool]:
 * the feed's ayahs and translation, the reader's ayah format, and the reminder times and seed the
 * card turns over with. The mirror is all either widget process ever reads; neither opens a
 * database itself.
 */
object AyahPoolMirrorWriter {

    /** The mirror's translation id when the format asks for the Arabic alone. */
    const val NO_TRANSLATION = "none"

    /**
     * Writes the mirror for [entries] and, once per install, the pool seed the dua card rotates
     * on. Returns the mirror written.
     *
     * [format] is asked one question, what a `1` looks like, and the answer is recorded in the
     * mirror as [AyahPoolMirror.arabicIndicDigits], so the widget footer's reference uses the
     * digits the app itself is drawing (D2, S23 round).
     */
    fun write(
        store: KeyValueStore,
        entries: List<AyahPoolEntry>,
        ayahFormat: AyahFormat,
        lang: ContentLang,
        languageTag: String,
        format: PlatformFormat,
        slotMinutes: List<Int>,
        slotSeed: Long,
        newSeed: () -> Long = { Random.nextLong() },
    ): AyahPoolMirror {
        val mirror = AyahPoolMirror(
            languageTag = languageTag,
            translationId = if (ayahFormat == AyahFormat.ARABIC) NO_TRANSLATION else lang.tag,
            // content.db's translations are all Uzbek, written left to right.
            translationRtl = false,
            arabicIndicDigits = format.usesNativeDigits(),
            entries = entries,
            showArabic = ayahFormat != AyahFormat.TRANSLATION,
            slotMinutes = slotMinutes,
            slotSeed = slotSeed,
        )
        // Seed first, mirror second, and never the other way round. Both widget processes read
        // the two keys independently, so a draw that lands between the two writes sees whatever is
        // already there: with the seed first, that window shows *no* mirror, which both widgets
        // already handle (Android writes it, iOS shows the placeholder) and the next draw corrects.
        if (AyahPoolMirror.seed(store) == null) {
            AyahPoolMirror.writeSeed(store, newSeed())
        }
        AyahPoolMirror.write(store, mirror)
        return mirror
    }
}
