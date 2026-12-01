package com.taqvo.app.i18n

import kotlin.test.Test
import kotlin.test.assertEquals

class AppLanguageTest {

    @Test
    fun uzbekInCyrillicIsTheDefaultWhenNothingIsStoredOrTheTagIsUnknown() {
        assertEquals(AppLanguage.UZBEK_CYRILLIC, AppLanguage.DEFAULT)
        assertEquals(AppLanguage.UZBEK_CYRILLIC, AppLanguage.of(null))
        assertEquals(AppLanguage.UZBEK_CYRILLIC, AppLanguage.of("de"))
    }

    @Test
    fun uzbekIsOfferedInCyrillicOnlyAndAStoredLatinChoiceReadsAsCyrillic() {
        assertEquals(listOf(AppLanguage.UZBEK_CYRILLIC), AppLanguage.entries.filter { it.tag.startsWith("uz") })
        // "uz" is what a reader who chose Uzbek in Latin has stored from a build that offered it.
        assertEquals(AppLanguage.UZBEK_CYRILLIC, AppLanguage.of("uz"))
    }

    @Test
    fun everyLanguageRoundTripsThroughItsTag() {
        for (language in AppLanguage.entries) assertEquals(language, AppLanguage.of(language.tag))
    }

    @Test
    fun everyChoiceIsAnInterfaceLanguageTheAppCanSpeak() {
        for (language in AppLanguage.entries) {
            assertEquals(language.tag, UiLanguage.of(language.tag).code, language.tag)
        }
    }
}
