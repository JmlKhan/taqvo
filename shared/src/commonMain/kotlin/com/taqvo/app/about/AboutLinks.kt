package com.taqvo.app.about

/**
 * Where the About screen's links go (privacy spec §6.3). One place to change when the
 * repository moves or the app gets a website of its own; until then the GitHub repository
 * stands in for one.
 *
 * Also where About Tazkir's "Rate Tazkir" and "Share Tazkir" buttons go (privacy spec §6.5): the
 * store pages and the line the share sheet carries.
 */
object AboutLinks {
    /** Where "Report a problem" and the crash sheet address their email; the site and the policy say the same. */
    const val SUPPORT_EMAIL = "jmlkhon17@gmail.com"
    const val WEBSITE = "https://github.com/JmlKhan/taqvo"
    const val PRIVACY_POLICY = "https://github.com/JmlKhan/taqvo/blob/main/PRIVACY.md"
    const val SOURCE = "https://github.com/JmlKhan/taqvo"
    const val LICENCE = "https://github.com/JmlKhan/taqvo/blob/main/LICENSE"

    /** Tazkir's Apple ID in App Store Connect; the README, the site's badge and `site/stores.json` link the same page. */
    const val APP_STORE_ID = "6831305340"

    /** The Android application id, which is also what Google Play files the listing under. */
    const val PLAY_PACKAGE = "com.taqvo.app"

    /**
     * Where "Rate Tazkir" goes, in the order to try; the caller opens the first that opens.
     *
     * On iOS one link: the listing with `action=write-review`, Apple's documented way in, which the
     * App Store app opens on its write-a-review page rather than at the top of the listing. On
     * Android the `market://` scheme first, which goes straight to the Play Store app. A phone
     * with no store app at all (an emulator image without Play) has nothing that answers that
     * scheme, so the listing's web address follows, which any browser opens. Other stores
     * (F-Droid, Aurora, AppGallery) also answer `market://`, so on a phone with one of those
     * instead of Play the button opens that store's page for Tazkir.
     */
    fun rateLinks(isIos: Boolean): List<String> = if (isIos) {
        listOf("https://apps.apple.com/app/id$APP_STORE_ID?action=write-review")
    } else {
        listOf(
            "market://details?id=$PLAY_PACKAGE",
            "https://play.google.com/store/apps/details?id=$PLAY_PACKAGE",
        )
    }

    /**
     * The store listing to hand someone else: the sender's own store, as a web address so it
     * opens on whatever the reader taps it on (`market://` means nothing outside Android).
     */
    fun storeListing(isIos: Boolean): String = if (isIos) {
        "https://apps.apple.com/app/id$APP_STORE_ID"
    } else {
        "https://play.google.com/store/apps/details?id=$PLAY_PACKAGE"
    }

    /**
     * What "Share Tazkir" hands the share sheet: the translated one-line description, then the
     * sender's store listing on its own line, so the reader lands where they can install it.
     */
    fun shareMessage(line: String, isIos: Boolean): String = line + "\n" + storeListing(isIos)

    /** The languages with a `PRIVACY.<code>.md` beside the English policy. */
    private val POLICY_TRANSLATIONS = setOf("ar", "bn", "fr", "id", "tr", "ur")

    /** [PRIVACY_POLICY] in the app's language where there is a translation, otherwise in English. */
    fun privacyPolicy(languageCode: String): String =
        if (languageCode in POLICY_TRANSLATIONS) {
            PRIVACY_POLICY.removeSuffix(".md") + ".$languageCode.md"
        } else {
            PRIVACY_POLICY
        }
}
