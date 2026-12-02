package com.taqvo.app.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.time.ZoneId

/**
 * The daily cards' own refresh alarm: at each of the ayah card's turns, which are the daily ayah
 * reminders' times ([AyahSlots]), and at local midnight for the dua card.
 *
 * The prayer widgets tick every five minutes because their countdown is wrong the moment it is
 * drawn. These cards change only a few times a day, so a five-minute chain would be fifty
 * pointless redraws an hour of a megabyte-sized bitmap each. Hence a separate, far cheaper
 * cadence, and hence the ayah widget is deliberately *not* part of [TaqvoWidgets.updateAll].
 *
 * The same restraint applies to the alarm's own flavour, for the reasons spelled out in
 * [WidgetRefreshScheduler]: an inexact `setWindow`, so it batches and defers under Doze and needs
 * no exact-alarm grant, and plain `RTC`, so it never wakes a sleeping phone — nobody is reading a
 * home screen at 00:00, and the redraw lands on the next wake anyway. `updatePeriodMillis` (6 h)
 * is the backstop underneath it if the alarm is ever lost.
 */
object AyahWidgetScheduler {

    const val ACTION_AYAH_WIDGET_REFRESH: String = "com.taqvo.app.AYAH_WIDGET_REFRESH"

    /** One past [WidgetRefreshScheduler]'s `0x7A9A`, so the daily alarm and the rolling one
     * cannot collide on a `PendingIntent`. */
    private const val REQUEST_CODE = 0x7A9B

    /** Five minutes from each turn, as spec §6 gave midnight. Generous on purpose: the ayah has
     * already changed by the time the alarm is armed for, so the only thing lateness costs is how
     * soon the card agrees — and a wide window is what lets the platform batch this with whatever else it is
     * already waking for. */
    private const val WINDOW_MILLIS: Long = 5L * 60L * 1000L

    /**
     * The first instant of tomorrow in [zone], as epoch millis.
     *
     * Local midnight, not "now plus 24 hours": the rotation turns over on the *date*, so the
     * redraw has to follow the wall clock through daylight-saving shifts and a flight across
     * timezones rather than drift a little further from midnight each day.
     *
     * The arithmetic itself is [AyahMidnight.nextMidnight] in `shared`, pure in `(now, zone)` and
     * unit-tested there against the transitions this has to survive; `androidApp` has no test
     * source set of its own. All that is left here is reading the clock.
     */
    fun nextMidnight(zone: ZoneId = ZoneId.systemDefault()): Long =
        AyahMidnight.nextMidnight(System.currentTimeMillis(), zone)

    /**
     * The next redraw: the ayah card's next turn ([AyahMidnight.nextSlot], at the reminder times
     * the mirror carries) or the dua card's midnight, whichever is sooner.
     */
    fun nextRedraw(zone: ZoneId = ZoneId.systemDefault()): Long {
        val now = System.currentTimeMillis()
        val slots = AyahPoolMirror.read(createWidgetKeyValueStore())?.slotMinutes.orEmpty()
        return minOf(AyahMidnight.nextSlot(now, zone, slots), AyahMidnight.nextMidnight(now, zone))
    }

    /**
     * Arms the next redraw. Idempotent — `FLAG_UPDATE_CURRENT` on a fixed request code replaces
     * the pending alarm rather than stacking another — so the receiver may call it from every
     * `onUpdate` without multiplying it.
     */
    fun schedule(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        // Losing the alarm costs a day's freshness at worst, never correctness, so it must not
        // propagate out of a broadcast and take the process down with it.
        runCatching {
            alarmManager.setWindow(
                AlarmManager.RTC, nextRedraw(), WINDOW_MILLIS, pendingIntent(context),
            )
        }
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        runCatching { alarmManager.cancel(pendingIntent(context)) }
    }

    /** Explicit and `IMMUTABLE`, as [WidgetRefreshScheduler]'s is and for the same reasons. */
    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, TaqvoAyahRefreshReceiver::class.java)
            .apply { action = ACTION_AYAH_WIDGET_REFRESH }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}

/** True while at least one daily card (the ayah or the dua) is on a home screen; nothing else is worth an alarm. */
internal fun anyAyahWidgetPlaced(
    context: Context,
    vararg receivers: Class<*> = arrayOf(TaqvoAyahWidgetReceiver::class.java, TaqvoDuaWidgetReceiver::class.java),
): Boolean {
    val manager = AppWidgetManager.getInstance(context) ?: return false
    return receivers.any { manager.getAppWidgetIds(ComponentName(context, it)).isNotEmpty() }
}

/**
 * A turn's delivery: redraw the cards for the new slot or date, then arm the next one.
 *
 * The re-arm runs first and synchronously, as the prayer chain's does — if the redraw times out
 * or the process is reclaimed mid-coroutine, a broken chain would silently drop the widget back
 * to the six-hourly `updatePeriodMillis`.
 */
class TaqvoAyahRefreshReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != AyahWidgetScheduler.ACTION_AYAH_WIDGET_REFRESH) return
        val appContext = context.applicationContext

        // A widget removed while the process was dead never reached onDisabled; let the chain end
        // here rather than tick against an empty launcher forever.
        if (!anyAyahWidgetPlaced(appContext)) return

        AyahWidgetScheduler.schedule(appContext)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                withTimeout(WORK_BUDGET_MILLIS) { runCatching { TaqvoWidgets.updateAyah(appContext) } }
            } catch (_: TimeoutCancellationException) {
                // The next turn is already armed, and `updatePeriodMillis` sits underneath: skipping
                // one delivery is the whole cost.
            } finally {
                pendingResult.finish()
            }
        }
    }

    private companion object {
        /** Comfortably inside `goAsync`'s own allowance, with room for `finish()` to run. */
        const val WORK_BUDGET_MILLIS = 8_000L
    }
}
