// the share clip's window: what's asked for is made valid in one place, a lead-in before the song never pushes the end later,
// and a window dragged on the timeline snaps to the whole seconds its labels show

package com.mochyy.mochymusic.ui.player.share.song

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Locale

class ShareWindowTest {
    private lateinit var locale: Locale

    // the labels use the default locale's digits
    @Before
    fun useEnglishDigits() {
        locale = Locale.getDefault()
        Locale.setDefault(Locale.US)
    }

    @After
    fun restoreLocale() = Locale.setDefault(locale)


    @Test
    fun `a window is held inside the song and between the shortest and the longest`() {
        assertEquals(ShareWindow(10_000L, 15_000L), clampShareWindow(10_000L, 15_000L, 200_000L))
        assertEquals(ShareWindow(0L, 15_000L), clampShareWindow(-1_200L, 15_000L, 200_000L))
        assertEquals(ShareWindow(0L, 2_000L), clampShareWindow(0L, 100L, 200_000L))
        assertEquals(ShareWindow(0L, 40_000L), clampShareWindow(0L, 90_000L, 200_000L))
        assertEquals(ShareWindow(180_000L, 20_000L), clampShareWindow(195_000L, 20_000L, 200_000L))
        assertEquals(ShareWindow(0L, 30_000L), clampShareWindow(0L, 40_000L, 30_000L))
        assertEquals(ShareWindow(500_000L, 10_000L), clampShareWindow(500_000L, 10_000L, 0L))
        assertEquals(ShareWindow(0L, 10_000L), clampShareWindow(-5L, 10_000L, 0L))
        assertEquals(ShareWindow(0L, 1_500L), clampShareWindow(0L, 10_000L, 1_500L))
    }

    @Test
    fun `a range that begins before the song keeps its end and never runs past the song`() {
        assertEquals(ShareWindow(0L, 16_000L), shareWindowForRange(-1_200L, 16_000L, 200_000L))
        assertEquals(ShareWindow(175_000L, 25_000L), shareWindowForRange(190_000L, 215_000L, 200_000L))
        assertEquals(ShareWindow(0L, 40_000L), shareWindowForRange(0L, 90_000L, 200_000L))
        // the first range's end is exactly where it was asked
        assertEquals(16_000L, shareWindowForRange(-1_200L, 16_000L, 200_000L).endMs)
    }

    @Test
    fun `a range with nothing to clip matches the window the lines were always fitted to`() {
        val first = 30_000L
        val end = 42_500L
        val offset = 150L
        val leadIn = 400L
        val leadOut = 600L
        assertEquals(
            clampShareWindow(first - offset - leadIn, end - first + leadIn + leadOut, 200_000L),
            shareWindowForRange(first - offset - leadIn, end - offset + leadOut, 200_000L),
        )
    }

    @Test
    fun `snapping rounds to whole seconds and stays inside the source and the limits`() {
        assertEquals(ShareWindow(11_000L, 15_000L), snapShareWindowToSeconds(10_600L, 14_600L, 200_000L, 2_000L, 40_000L))
        assertEquals(ShareWindow(10_000L, 14_000L), snapShareWindowToSeconds(10_400L, 14_400L, 200_000L, 2_000L, 40_000L))
        assertEquals(ShareWindow(180_000L, 20_000L), snapShareWindowToSeconds(199_700L, 20_000L, 200_000L, 2_000L, 40_000L))
        assertEquals(ShareWindow(0L, 2_000L), snapShareWindowToSeconds(0L, 1_200L, 200_000L, 2_000L, 40_000L))
        assertEquals(ShareWindow(0L, 40_000L), snapShareWindowToSeconds(0L, 45_000L, 200_000L, 2_000L, 40_000L))
        assertEquals(ShareWindow(2_300L, 5_000L), snapShareWindowToSeconds(6_900L, 5_000L, 7_300L, 2_000L, 10_000L))
        assertEquals(ShareWindow(0L, 3_000L), snapShareWindowToSeconds(-300L, 3_000L, 100_000L, 2_000L, 40_000L))
    }

    @Test
    fun `a snapped window reads the same as it plays`() {
        listOf(0L to 2_000L, 1_499L to 2_499L, 59_999L to 14_600L, 123_456L to 31_111L).forEach { (start, length) ->
            val window = snapShareWindowToSeconds(start, length, 200_000L, 2_000L, 40_000L)
            assertEquals(0L, window.startMs % 1_000L)
            assertEquals(0L, window.lengthMs % 1_000L)
        }
    }

    @Test
    fun `times read minutes and seconds and hours once they take them`() {
        assertEquals("0:00", formatShareTime(0L))
        assertEquals("0:59", formatShareTime(59_999L))
        assertEquals("1:00", formatShareTime(60_000L))
        assertEquals("2:05", formatShareTime(125_000L))
        assertEquals("59:59", formatShareTime(3_599_000L))
        assertEquals("1:00:00", formatShareTime(3_600_000L))
        assertEquals("1:02:05", formatShareTime(3_725_000L))
        assertEquals("0:00", formatShareTime(-5_000L))
    }
}
