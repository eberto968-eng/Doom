// the part of a song a share clip plays, kept valid in one place so the controls, the preview and the exported file all agree

package com.mochyy.mochymusic.ui.player.share.song

/** the stretch of the song a share clip plays, in milliseconds */
internal data class ShareWindow(val startMs: Long, val lengthMs: Long) {
    val endMs: Long get() = startMs + lengthMs
}

/**
 * [startMs] and [lengthMs] as asked for, made valid: between [shortestMs] and [longestMs] long (never longer than the song),
 * and inside the song when its length [durationMs] is known; a [durationMs] of 0 or less is unknown, so only the start is held at 0
 */
internal fun clampShareWindow(
    startMs: Long,
    lengthMs: Long,
    durationMs: Long,
    shortestMs: Long = ShortestWindowMs,
    longestMs: Long = LongestWindowMs,
): ShareWindow {
    val longest = if (durationMs > 0L) minOf(longestMs, durationMs) else longestMs
    val length = lengthMs.coerceIn(minOf(shortestMs, longest), longest)
    val lastStart = if (durationMs > 0L) (durationMs - length).coerceAtLeast(0L) else Long.MAX_VALUE
    return ShareWindow(startMs.coerceIn(0L, lastStart), length)
}

/**
 * a window asked for as a range from [startMs] to [endMs], which may begin before the song does (a lead-in on its very first line):
 * the end stays where it was asked and the lead-in is what gets shorter, rather than the whole window ending later than the lines it was fitted to
 */
internal fun shareWindowForRange(
    startMs: Long,
    endMs: Long,
    durationMs: Long,
    shortestMs: Long = ShortestWindowMs,
    longestMs: Long = LongestWindowMs,
): ShareWindow {
    val from = startMs.coerceAtLeast(0L)
    return clampShareWindow(from, endMs - from, durationMs, shortestMs, longestMs)
}

/**
 * [startMs] and [lengthMs] snapped to whole seconds, which is all the timeline's labels can show, so the clip that plays and is exported
 * is exactly the one the controls read; still held inside [totalMs] and between [shortestMs] and [longestMs],
 * which can leave a part of a second at the very edge of a short or odd-length source
 */
internal fun snapShareWindowToSeconds(startMs: Long, lengthMs: Long, totalMs: Long, shortestMs: Long, longestMs: Long): ShareWindow {
    val longest = minOf(longestMs, totalMs).coerceAtLeast(1L)
    val shortest = minOf(shortestMs, longest)
    val length = nearestSecond(lengthMs).coerceIn(shortest, longest)
    val lastStart = (totalMs - length).coerceAtLeast(0L)
    return ShareWindow(nearestSecond(startMs).coerceIn(0L, lastStart), length)
}

private fun nearestSecond(ms: Long): Long = (ms.coerceAtLeast(0L) + 500L) / 1000L * 1000L
