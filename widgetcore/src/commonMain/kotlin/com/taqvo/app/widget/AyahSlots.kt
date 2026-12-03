package com.taqvo.app.widget

import kotlin.random.Random

/**
 * When the ayah widget turns over during the day, and which ayah it turns to.
 *
 * The reminders always follow this. The widget follows it only until the feed has opened: from
 * then on the feed leads the widget, which shows the feed's card ([AyahPoolMirror.feedEntry]).
 * Before that, the widget changes at each reminder time and shows the ayah that reminder carries;
 * both draw from the same pool, with the same seed and this same [draw], so they agree by
 * construction rather than by sharing any stored state. Lives in
 * `:widgetcore` so the iOS extension can run it; pure stdlib, like [AyahRotation].
 */
object AyahSlots {

    /** One slot: the day it belongs to and its place among that day's slots. */
    data class Slot(val epochDay: Long, val index: Int)

    /**
     * The pool index for each of [count] slots on [epochDay]: a shuffle of the whole pool, fixed
     * by [seed] and the day, so no ayah comes twice in one day while the pool lasts, and a
     * reschedule on the same day draws the same ayahs.
     */
    fun draw(epochDay: Long, seed: Long, size: Int, count: Int): List<Int> {
        if (size <= 0 || count <= 0) return emptyList()
        val shuffled = (0 until size).shuffled(Random(seed xor epochDay * GOLDEN))
        return List(count) { shuffled[it % size] }
    }

    /**
     * The slot showing at [minuteOfDay] on [epochDay]: the latest one already begun, or, before
     * the day's first, the previous day's last. No [slotMinutes] at all means one slot at
     * midnight, a card that changes once a day.
     */
    fun current(epochDay: Long, minuteOfDay: Int, slotMinutes: List<Int>): Slot {
        val minutes = slotMinutes.ifEmpty { listOf(0) }
        val begun = minutes.indexOfLast { it <= minuteOfDay }
        return if (begun >= 0) Slot(epochDay, begun) else Slot(epochDay - 1, minutes.lastIndex)
    }

    /** The pool index showing at [minuteOfDay] on [epochDay] out of a pool of [size], or null when it is empty. */
    fun indexAt(epochDay: Long, minuteOfDay: Int, slotMinutes: List<Int>, seed: Long, size: Int): Int? {
        if (size <= 0) return null
        val slot = current(epochDay, minuteOfDay, slotMinutes)
        val count = slotMinutes.size.coerceAtLeast(1)
        return draw(slot.epochDay, seed, size, count)[slot.index]
    }

    /** The minute today the card next changes at, or null when its next change is tomorrow's first slot. */
    fun nextChange(minuteOfDay: Int, slotMinutes: List<Int>): Int? =
        slotMinutes.ifEmpty { listOf(0) }.firstOrNull { it > minuteOfDay }

    private const val GOLDEN = -7046029254386353131L // 0x9E3779B97F4A7C15
}
