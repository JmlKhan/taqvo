package com.taqvo.app.widget

interface KeyValueStore {
    fun putString(key: String, value: String)
    fun getString(key: String): String?
}

expect fun createWidgetKeyValueStore(): KeyValueStore

/**
 * The interface language the reader chose in Settings (an `AppLanguage` tag such as "uz-Cyrl"),
 * mirrored here so code that cannot read Settings — a boot receiver, a background task, the widget
 * processes and the iOS widget extension — speaks that language rather than the phone's. The app
 * writes it every time it applies a language; null only before the app has done that once.
 * `TaqvoLanguage` (iOS widget) reads [KEY] literally.
 */
object AppLanguageMirror {
    const val KEY = "app_language"

    fun write(store: KeyValueStore, tag: String) = store.putString(KEY, tag)

    fun read(store: KeyValueStore): String? = store.getString(KEY)?.takeIf { it.isNotBlank() }
}
