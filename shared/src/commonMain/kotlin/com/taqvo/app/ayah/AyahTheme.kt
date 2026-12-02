package com.taqvo.app.ayah

/**
 * The ayah themes onboarding asks about (screen 05). The daily ayah reminders and the ayah widget
 * draw from the feed's ayahs of these themes ([DailyAyahPool.pick]), through the same
 * theme-to-topic mapping the feed weighs its topics with. [SHORT] asks for short ayahs rather
 * than a topic, and [MIX] for every ayah.
 */
enum class AyahTheme(val id: String) {
    SHORT("short_ayahs"),
    COMFORT("comfort"),
    GRATITUDE("gratitude"),
    PATIENCE("patience"),
    REFLECTION("reflection"),
    MIX("mix"),
    ;

    companion object {
        fun of(id: String): AyahTheme? = entries.firstOrNull { it.id == id }
    }
}
