package com.taqvo.app.i18n

import kotlin.test.Test
import kotlin.test.assertEquals

class UzbekCyrillicTest {

    private fun cyr(latin: String) = UzbekCyrillic.fromLatin(latin)

    @Test
    fun theLettersThatAreTwoInLatinAreOneInCyrillic() {
        assertEquals("Ўзбекча", cyr("Oʻzbekcha"))
        assertEquals("ғоя", cyr("gʻoya"))
        assertEquals("Шом", cyr("Shom"))
        assertEquals("яхши", cyr("yaxshi"))
        assertEquals("Ёрдам", cyr("Yordam"))
        assertEquals("юклаб", cyr("yuklab"))
    }

    @Test
    fun theTutuqBecomesAHardSignAndEOpensAWordAsE() {
        assertEquals("Қуръон", cyr("Qur’on"))
        assertEquals("маъно", cyr("ma’no"))
        assertEquals("экран", cyr("ekran"))
        assertEquals("бекор", cyr("bekor"))
    }

    @Test
    fun placeholdersBoldRunsAndBrandNamesAreLeftAlone() {
        assertEquals("%1\$s та оят", cyr("%1\$s ta oyat"))
        assertEquals("{prayer}гача", cyr("{prayer}gacha"))
        assertEquals("Тугмани босинг: **Add Widget**", cyr("Tugmani bosing: **Add Widget**"))
        assertEquals("Tazkir сизни кутмоқда", cyr("Tazkir sizni kutmoqda"))
    }

    @Test
    fun capitalsFollowTheLatinOnes() {
        assertEquals("КУН ОЯТИ", cyr("KUN OYATI"))
        assertEquals("ШОМ", cyr("SHOM"))
        assertEquals("Чоршанба", cyr("Chorshanba"))
    }

    private fun lat(cyrillic: String) = UzbekCyrillic.toLatin(cyrillic)

    @Test
    fun toLatinWritesTheOneCyrillicLetterAsTwo() {
        assertEquals("Oʻzbekcha", lat("Ўзбекча"))
        assertEquals("gʻoya", lat("ғоя"))
        assertEquals("Shom", lat("Шом"))
        assertEquals("dunyo", lat("дунё"))
        assertEquals("tayyorlab", lat("тайёрлаб"))
    }

    @Test
    fun toLatinWritesEAsYeOnlyAtAWordsStartOrAfterAVowel() {
        assertEquals("Yer", lat("Ер"))
        assertEquals("Men", lat("Мен"))
        assertEquals("poyezd", lat("поезд"))
        assertEquals("ekran", lat("экран"))
    }

    @Test
    fun toLatinTurnsTheHardSignIntoTheTutuqAndTsIntoSOrTs() {
        assertEquals("Qurʼon", lat("Қуръон"))
        assertEquals("moʻʼtadil", lat("мўътадил"))
        assertEquals("konsert", lat("концерт"))
        assertEquals("militsiya", lat("милиция"))
    }

    @Test
    fun toLatinKeepsCapitalsAndLeavesWhatIsNotCyrillic() {
        assertEquals("SHOM", lat("ШОМ"))
        assertEquals("«Allohning zikri», 13:28 · ذِكْرِ ٱللَّهِ", lat("«Аллоҳнинг зикри», 13:28 · ذِكْرِ ٱللَّهِ"))
    }
}
