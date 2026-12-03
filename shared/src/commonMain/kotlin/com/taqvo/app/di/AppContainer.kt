package com.taqvo.app.di

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first
import com.taqvo.app.adhkar.AdhkarSet
import com.taqvo.app.audio.ClipPlayer
import com.taqvo.app.feature.recitation.RecitationController
import com.taqvo.app.feature.recitation.asPort
import com.taqvo.app.feature.recitation.asRecitationPort
import com.taqvo.app.feature.recitation.readAloudPort
import com.taqvo.app.city.CityRepository
import com.taqvo.app.content.ContentRepository
import com.taqvo.app.feed.FeedLibrary
import com.taqvo.app.feed.FeedOnboarding
import com.taqvo.app.feed.FeedStore
import com.taqvo.app.feed.FeedViewModel
import com.taqvo.app.feed.SqlFeedStore
import com.taqvo.app.feed.asFeedPrefs
import com.taqvo.app.settings.FeedPrefsStore
import com.taqvo.app.location.LocationRefresher
import com.taqvo.app.location.LocationRepository
import com.taqvo.app.location.createLocationProvider
import com.taqvo.app.notifications.NotificationCoordinator
import com.taqvo.app.notifications.adhkarNotificationId
import com.taqvo.app.notifications.createNotificationScheduler
import com.taqvo.app.prayer.PrayerTimesEngine
import com.taqvo.app.quran.QuranRepository
import com.taqvo.app.recitation.ManifestRefresher
import com.taqvo.app.recitation.RecitationEngagement
import com.taqvo.app.recitation.RecitationPlayer
import com.taqvo.app.recitation.SpeechVoices
import com.taqvo.app.recitation.adhkarClipBytes
import com.taqvo.app.recitation.createManifestProvider
import com.taqvo.app.recitation.createSpeechVoices
import com.taqvo.app.recitation.createSurahDownloader
import com.taqvo.app.recitation.createRecitationLibrary
import com.taqvo.app.recitation.createRecitationPaths
import com.taqvo.app.recitation.recitationPreviewBytes
import com.taqvo.app.resources.Res
import com.taqvo.app.settings.AdhkarStore
import com.taqvo.app.settings.BookmarkStore
import com.taqvo.app.settings.DataStoreAdhkarStore
import com.taqvo.app.settings.SettingsRepository
import com.taqvo.app.settings.TasbeehStore
import com.taqvo.app.settings.OnboardingStore
import com.taqvo.app.analytics.Analytics
import com.taqvo.app.analytics.NoAnalytics
import com.taqvo.app.ayah.AyahFormat
import com.taqvo.app.ayah.AyahReminderSource
import com.taqvo.app.ayah.DailyAyahPool
import com.taqvo.app.content.ContentLang
import com.taqvo.app.content.LanguageResolver
import com.taqvo.app.i18n.PlatformFormat
import com.taqvo.app.widget.AyahPoolMirror
import com.taqvo.app.widget.AyahPoolMirrorWriter
import com.taqvo.app.widget.KeyValueStore
import com.taqvo.app.widget.createWidgetKeyValueStore
import com.taqvo.app.widget.refreshWidgets
import com.taqvo.app.notifications.AyahReminderPlanner
import com.taqvo.app.notifications.RescheduleTrigger
import com.taqvo.app.notifications.StreakReminderPlanner
import com.taqvo.app.feed.StreakTracker
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import com.taqvo.app.settings.createDataStore
import com.taqvo.app.widget.createWidgetPinRequester
import com.taqvo.app.widget.createWidgetPlacementSource
import com.taqvo.app.wallpaper.createWallpaperSetter
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Clock

/** Manual construction. A DI framework earns its place when there is a graph worth managing. */
class AppContainer {
    private val dataStore = createDataStore()
    val settingsRepository = SettingsRepository(dataStore)
    val bookmarkStore = BookmarkStore(dataStore)
    val tasbeehStore = TasbeehStore(dataStore)
    val onboardingStore = OnboardingStore(dataStore)

    /**
     * The onboarding funnel's events. [NoAnalytics] sends nothing, as PRIVACY.md promises; a real
     * provider goes here only after the privacy policy and both stores' labels say so.
     */
    val analytics: Analytics = NoAnalytics
    val adhkarStore: AdhkarStore by lazy { DataStoreAdhkarStore(dataStore) }
    val cityRepository = CityRepository(
        loadCsv = { Res.readBytes("files/cities.csv").decodeToString() },
        // `Res.readBytes` throws rather than returning null for a file that is not bundled, and
        // the six name files cover only six of the languages the app can be read in.
        loadNames = { language ->
            try {
                Res.readBytes("files/city-names-$language.csv").decodeToString()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (missing: Exception) {
                null
            }
        },
    )
    val quranRepository by lazy { QuranRepository() }

    // ── The feed (feed spec). content.db is read-only and bundled; app.db holds the reader's own. ──
    val contentRepository by lazy { ContentRepository() }
    val feedStore: FeedStore by lazy { SqlFeedStore() }
    val feedPrefsStore = FeedPrefsStore(dataStore)

    val feedLibrary by lazy { FeedLibrary(contentRepository) }

    /** The feed's ayahs as the ayah widget and the daily reminders read them: one list, one order. */
    val dailyAyahPool by lazy { DailyAyahPool(contentRepository, quranRepository) }

    /** The feed's translation language: the app's own language setting, as the feed reads it. */
    suspend fun feedLanguage(): ContentLang = LanguageResolver.forApp(settingsRepository.appLanguage.first())

    /**
     * Writes the ayah widget's mirror from what the feed and the reminders read now: the reader's
     * themes, ayah format, reminder times and seed (design spec §4). [languageTag] and [format]
     * are the interface's, for the footer's names and digits.
     */
    suspend fun writeAyahWidgetMirror(
        languageTag: String,
        format: PlatformFormat,
        store: KeyValueStore = createWidgetKeyValueStore(),
    ): AyahPoolMirror {
        val ayahFormat = onboardingStore.ayahFormat.first()
        val lang = feedLanguage()
        val entries = dailyAyahPool.entries(
            themeIds = onboardingStore.answers.first().contentTypes,
            lang = lang,
            withTranslation = ayahFormat != AyahFormat.ARABIC,
        )
        val mirror = AyahPoolMirrorWriter.write(
            store = store,
            entries = entries,
            ayahFormat = ayahFormat,
            lang = lang,
            languageTag = languageTag,
            format = format,
            slotMinutes = onboardingStore.ayahReminders.first().minutesOfDay(),
            slotSeed = onboardingStore.reminderSeed(),
        )
        // The feed's card again, in the language and format just written, so the card the widget
        // shows never keeps yesterday's translation after a settings change.
        AyahPoolMirror.feedEntry(store)?.let { shown ->
            val itemId = "q:${shown.surah}:${shown.ayah}"
            AyahPoolMirror.writeFeedEntry(store, dailyAyahPool.entryFor(itemId, lang, ayahFormat != AyahFormat.ARABIC))
        }
        return mirror
    }

    private val widgetScope = CoroutineScope(SupervisorJob() + Dispatchers.Default + CoroutineExceptionHandler { _, _ -> })
    private var widgetRefresh: Job? = null

    /**
     * The feed leads the ayah widget: [itemId] is the card the reader is on, written for the widget
     * in the feed's language and the reader's ayah format. The widgets are redrawn once the
     * reader has stayed on a card for a moment, not on every card a fast swipe passes.
     */
    suspend fun writeFeedWidgetCard(itemId: String, store: KeyValueStore = createWidgetKeyValueStore()) {
        val withTranslation = onboardingStore.ayahFormat.first() != AyahFormat.ARABIC
        val entry = dailyAyahPool.entryFor(itemId, feedLanguage(), withTranslation) ?: return
        AyahPoolMirror.writeFeedEntry(store, entry)
        widgetRefresh?.cancel()
        widgetRefresh = widgetScope.launch {
            delay(WIDGET_REFRESH_DELAY_MS)
            refreshWidgets()
        }
    }

    /**
     * One for the process, so the queue and the place in it survive a walk to another tab and back
     * without a reload; app.db keeps them across a restart as well.
     */
    val feedViewModel by lazy {
        FeedViewModel(
            content = contentRepository,
            store = feedStore,
            prefs = feedPrefsStore.asFeedPrefs(),
            onboarding = {
                val answers = onboardingStore.answers.first()
                FeedOnboarding(answers.goals, answers.contentTypes, onboardingStore.streakStart.first())
            },
            widgetPlaced = { widgetPlacementSource.current()?.let { it.ayah || it.dua || it.prayer || it.lockScreen } },
            analytics = analytics,
            // A day that has just counted takes back its 20:00 streak reminder.
            onDayCounted = { notificationCoordinator.reschedule(RescheduleTrigger.SETTINGS_CHANGED) },
            onCurrentCard = { writeFeedWidgetCard(it) },
        )
    }

    /**
     * Recitation (spec 3a). The paths are shared by both so the library and the manifest cache
     * agree on where `<files>/quran` is; both are `by lazy` because touching them asks the
     * platform for a directory (and, on iOS, creates it), which nothing that never opens the
     * Quran should pay for.
     */
    val recitationPaths by lazy { createRecitationPaths() }
    val recitationLibrary by lazy { createRecitationLibrary(dataStore, recitationPaths) }
    val manifestProvider by lazy { createManifestProvider(recitationPaths) }

    // ── Recitation downloads (spec 3a §7, slice 3a task 2). One block, kept together. ──
    // Both are `by lazy` for the same reason as the three above: constructing the downloader
    // reaches for WorkManager on Android and builds a background URL session on iOS, and an
    // install that never opens the Quran should pay for neither.
    val surahDownloader by lazy {
        createSurahDownloader(recitationLibrary, manifestProvider, settingsRepository, quranRepository)
    }
    // Privacy spec §2: the daily catalogue fetch waits until the reader has used recitation, so
    // an install that never opens it never opens a socket.
    val recitationEngagement by lazy { RecitationEngagement(dataStore, recitationLibrary) }
    val manifestRefresher by lazy {
        ManifestRefresher(manifestProvider, dataStore, engaged = { recitationEngagement.isEngaged() })
    }
    // ── end recitation downloads ──────────────────────────────────────────────────────
    // Slice 3a task 3: the player. Lazy for a stronger reason than the three above — building it
    // is free, but its first `load` binds a MediaSessionService on Android and claims the audio
    // session on iOS, and nothing that never plays a recitation should pay for either. One per
    // process, because a media session is a process-wide thing and two would fight over the
    // notification.
    val recitationPlayer by lazy { RecitationPlayer(recitationLibrary) }

    /** Read-aloud spec §4: the phone's own offline voices, queried lazily like the player above. */
    val speechVoices: SpeechVoices by lazy { createSpeechVoices() }

    /**
     * Slice 3a task 4a: the one place the recitation surface's decisions live. Its own scope,
     * because it outlives every composition — the bar goes on playing while the reader walks to
     * Settings — and `Main.immediate`, because the player it drives is a `MediaController` on
     * Android, which must be touched from the main thread.
     *
     * Not lazy in practice: `App` collects its state from the first frame, since the player bar
     * is a scaffold overlay that has to be able to appear on any Quran screen. That does make
     * every launch build the downloader, which on Android asks WorkManager for its instance —
     * cheap, and WorkManager is already initialised by its own start-up provider by then.
     */
    val recitationController by lazy {
        RecitationController(
            manifests = manifestProvider::current,
            library = recitationLibrary.asPort(),
            downloader = surahDownloader.asPort(),
            player = recitationPlayer.asPort(),
            settings = settingsRepository.asRecitationPort(),
            quran = quranRepository,
            clips = ClipPlayer().asPort(),
            previewBytes = ::recitationPreviewBytes,
            adhkarClipBytes = ::adhkarClipBytes,
            // The handler, not just the SupervisorJob: a supervisor stops a failed child taking
            // its siblings, but an uncaught throw still reaches the default handler and the
            // process with it.
            scope = CoroutineScope(
                SupervisorJob() + Dispatchers.Main.immediate + CoroutineExceptionHandler { _, _ -> },
            ),
            // Swallowed for the same reason the refresh is: a flag that failed to write is
            // retried by the next tap, and a tap to play must never be the thing that takes the
            // process down. Cancellation still propagates.
            markEngaged = {
                try {
                    recitationEngagement.mark()
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (e: Exception) {
                    // Next tap.
                }
            },
            refreshCatalogue = {
                withContext(Dispatchers.Default) { runCatching { manifestRefresher.refreshIfStale() } }
            },
            readAloud = readAloudPort(settingsRepository, speechVoices),
        )
    }

    val locationRepository = LocationRepository(createLocationProvider())
    val prayerTimesEngine = PrayerTimesEngine()
    val widgetPinRequester = createWidgetPinRequester()
    // Stateless — it asks the platform on every call and caches nothing, because widgets are
    // added and removed outside the app.
    val widgetPlacementSource = createWidgetPlacementSource()
    val wallpaperSetter = createWallpaperSetter()
    val locationRefresher = LocationRefresher(locationRepository, cityRepository, settingsRepository)

    /** The one platform scheduler: the coordinator arms whole plans with it, and a finished set of
     * adhkar withdraws its own reminder through it (adhkar spec §5) without a reschedule. */
    val notificationScheduler = createNotificationScheduler()
    val notificationCoordinator = NotificationCoordinator(
        engine = prayerTimesEngine,
        settingsRepository = settingsRepository,
        locationOf = { settingsRepository.location.first() },
        scheduler = notificationScheduler,
        now = { Clock.System.now() },
        locationFor = { locationRefresher.refreshFor(it) },
        // A set said in full has no reminder armed for it again (adhkar spec §5): its id, from
        // the date the set was last finished. An old date names a day the plan no longer reaches.
        doneAdhkar = {
            AdhkarSet.entries.mapNotNull { set -> adhkarStore.done(set).first()?.let { adhkarNotificationId(set, it) } }.toSet()
        },
        ayahPerDay = {
            onboardingStore.ayahReminders.first().let { if (it.enabled) it.minutesOfDay().size else 0 }
        },
        // The daily ayahs (onboarding spec, screen 09): the reader's themes and format over the
        // feed's ayahs, read now, at schedule time, as every other notification's words are.
        ayahReminders = { from, timeZoneId, days, format ->
            // The feed's ayahs, in the widget's order: the ayah widget shows the latest one.
            val candidates = AyahReminderSource(dailyAyahPool).candidates(
                themeIds = onboardingStore.answers.first().contentTypes,
                format = onboardingStore.ayahFormat.first(),
                lang = feedLanguage(),
                platformFormat = format,
            )
            val ayahs = AyahReminderPlanner.plan(
                settings = onboardingStore.ayahReminders.first(),
                candidates = candidates,
                from = from,
                timeZoneId = timeZoneId,
                days = days,
                seed = onboardingStore.reminderSeed(),
            )
            // The feed's streak reminder (feed spec §8) takes one of each day's ayah slots at 20:00.
            val today = from.toLocalDateTime(TimeZone.of(timeZoneId)).date
            val streak = StreakTracker.seeded(feedPrefsStore.streak(), onboardingStore.streakStart.first())
            val counted = runCatching { feedStore.activitySince(today)[today] }.getOrNull()
                ?.let(StreakTracker::dayCounts) ?: false
            StreakReminderPlanner.plan(
                ayahReminders = ayahs,
                from = from,
                timeZoneId = timeZoneId,
                days = days,
                todayCounted = counted || streak.lastActive == today,
                streakAlive = StreakTracker.current(streak, today) > 0,
                uiLanguageTag = format.languageTag(),
            )
        },
    )
}

/**
 * One graph per process. DataStore refuses two live instances over the same file; that risk is
 * now closed in `createDataStore()` itself, which hands out one process-wide, lazily created
 * instance to every caller (this container, `SystemEventReceiver`, `BackgroundRefreshBridge`).
 * The container still should not be rebuilt when an Activity is recreated or a view controller
 * re-created — there is no reason to pay for a second `AppContainer` graph — but doing so would
 * no longer crash on the DataStore file itself. On Android this is first touched from
 * `MainActivity.onCreate`, after `appContext` is assigned.
 */
val appContainer: AppContainer by lazy { AppContainer() }

/** How long the reader stays on a feed card before the ayah widget is redrawn with it. */
private const val WIDGET_REFRESH_DELAY_MS = 1_500L
