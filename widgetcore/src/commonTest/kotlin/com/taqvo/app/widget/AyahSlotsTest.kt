package com.taqvo.app.widget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** When the ayah card turns over, and which ayah it turns to: the reminders' slots and draw. */
class AyahSlotsTest {

    private val slots = listOf(9 * 60, 12 * 60, 22 * 60)

    @Test
    fun theSlotShowingIsTheLatestBegun() {
        assertEquals(AyahSlots.Slot(100L, 0), AyahSlots.current(100L, 9 * 60, slots))
        assertEquals(AyahSlots.Slot(100L, 0), AyahSlots.current(100L, 11 * 60 + 59, slots))
        assertEquals(AyahSlots.Slot(100L, 1), AyahSlots.current(100L, 12 * 60, slots))
        assertEquals(AyahSlots.Slot(100L, 2), AyahSlots.current(100L, 23 * 60 + 59, slots))
    }

    @Test
    fun beforeTheFirstSlotYesterdaysLastStillShows() {
        assertEquals(AyahSlots.Slot(99L, 2), AyahSlots.current(100L, 0, slots))
        assertEquals(AyahSlots.Slot(99L, 2), AyahSlots.current(100L, 8 * 60 + 59, slots))
    }

    @Test
    fun noSlotsMeansOneTurnAtMidnight() {
        assertEquals(AyahSlots.Slot(100L, 0), AyahSlots.current(100L, 0, emptyList()))
        assertEquals(AyahSlots.Slot(100L, 0), AyahSlots.current(100L, 23 * 60, emptyList()))
        assertNull(AyahSlots.nextChange(5, emptyList()))
    }

    @Test
    fun theNextChangeIsTheNextSlotTodayOrNone() {
        assertEquals(9 * 60, AyahSlots.nextChange(0, slots))
        assertEquals(12 * 60, AyahSlots.nextChange(9 * 60, slots))
        assertNull(AyahSlots.nextChange(22 * 60, slots))
    }

    @Test
    fun aDayDrawsNoAyahTwiceWhileThePoolLasts() {
        val drawn = AyahSlots.draw(20705L, 42L, size = 30, count = 10)
        assertEquals(10, drawn.distinct().size)
        assertEquals(drawn, AyahSlots.draw(20705L, 42L, size = 30, count = 10))
    }

    @Test
    fun aSlotsAyahDoesNotDependOnHowManySlotsTheDayHas() {
        // The reader changing their reminder count must not change the ayah already showing.
        val three = AyahSlots.draw(20705L, 42L, size = 30, count = 3)
        val five = AyahSlots.draw(20705L, 42L, size = 30, count = 5)
        assertEquals(three, five.take(3))
    }

    @Test
    fun indexAtIsTheCurrentSlotsDraw() {
        val index = AyahSlots.indexAt(100L, 13 * 60, slots, 7L, size = 30)
        assertEquals(AyahSlots.draw(100L, 7L, 30, slots.size)[1], index)
        val early = AyahSlots.indexAt(100L, 60, slots, 7L, size = 30)
        assertEquals(AyahSlots.draw(99L, 7L, 30, slots.size)[2], early)
        assertNull(AyahSlots.indexAt(100L, 60, slots, 7L, size = 0))
    }
}
