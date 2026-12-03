package com.taqvo.app.about

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The links, one place; a typo here is a dead row or button on the About screen on both
 * platforms. A store link that names the wrong id opens someone else's listing, or none.
 */
class AboutLinksTest {

    private val all = listOf(AboutLinks.PRIVACY_POLICY, AboutLinks.SOURCE, AboutLinks.LICENCE)

    @Test
    fun everyLinkIsHttpsToTheTaqvoOwner() {
        for (link in all) assertTrue(link.startsWith("https://github.com/JmlKhan/"), link)
    }

    @Test
    fun theWebsiteIsTheRepository() {
        assertEquals("https://github.com/JmlKhan/taqvo", AboutLinks.WEBSITE)
    }

    @Test
    fun thePolicyLinkPointsAtThePolicyFile() {
        assertTrue(AboutLinks.PRIVACY_POLICY.endsWith("/PRIVACY.md"))
    }

    @Test
    fun theLicenceLinkPointsAtTheLicenceFile() {
        assertTrue(AboutLinks.LICENCE.endsWith("/LICENSE"))
    }

    @Test
    fun thePolicyOpensInTheInterfaceLanguageWhereThereIsATranslation() {
        val base = "https://github.com/JmlKhan/taqvo/blob/main/PRIVACY"
        assertEquals("$base.md", AboutLinks.privacyPolicy("en"))
        assertEquals("$base.ur.md", AboutLinks.privacyPolicy("ur"))
        assertEquals("$base.tr.md", AboutLinks.privacyPolicy("tr"))
        assertEquals("$base.md", AboutLinks.privacyPolicy("uz"))
    }

    @Test
    fun rateOnIosOpensTheAppStoreListingAtItsReviewPage() {
        assertEquals(
            listOf("https://apps.apple.com/app/id6831305340?action=write-review"),
            AboutLinks.rateLinks(isIos = true),
        )
    }

    @Test
    fun rateOnAndroidTriesThePlayStoreAppBeforeTheWebListing() {
        assertEquals(
            listOf(
                "market://details?id=com.taqvo.app",
                "https://play.google.com/store/apps/details?id=com.taqvo.app",
            ),
            AboutLinks.rateLinks(isIos = false),
        )
    }

    @Test
    fun theShareMessageIsTheLineThenTheSendersStoreListing() {
        val line = "Tazkir: prayer times, the Quran and the Qibla."
        assertEquals("$line\nhttps://apps.apple.com/app/id6831305340", AboutLinks.shareMessage(line, isIos = true))
        assertEquals(
            "$line\nhttps://play.google.com/store/apps/details?id=com.taqvo.app",
            AboutLinks.shareMessage(line, isIos = false),
        )
    }
}
