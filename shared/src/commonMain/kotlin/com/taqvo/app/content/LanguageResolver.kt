package com.taqvo.app.content

import com.taqvo.app.i18n.AppLanguage

/**
 * The app's language to the feed's translation language (content spec §2). The feed follows the
 * reader's choice in the app, never the phone's locale. content.db carries Sodiq's translation in
 * Uzbek only, so Uzbek reads its Cyrillic text and so does every other app language,
 * [ContentLang.FALLBACK]. The app offers Uzbek in Cyrillic only, so the Latin rows are never read.
 */
object LanguageResolver {

    fun forApp(language: AppLanguage): ContentLang = when (language) {
        AppLanguage.UZBEK_CYRILLIC -> ContentLang.UZ_CYRL
        else -> ContentLang.FALLBACK
    }
}
