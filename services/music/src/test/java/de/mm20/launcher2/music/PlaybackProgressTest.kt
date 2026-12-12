package de.mm20.launcher2.music

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaybackProgressTest {
    @Test
    fun liveTicksOnlyWriteCheckpointsAndFinalPosition() {
        val saved = mutableListOf<Long>()
        val progress = PlaybackProgress(-1L) { saved.add(it) }
        repeat(600) { tick ->
            val now = tick * 1000L
            progress.update(now, now)
            assertEquals(now, progress.position)
        }
        assertEquals(10, saved.size)
        progress.flush()
        progress.flush()
        assertEquals(11, saved.size)
        assertEquals(599_000L, saved.last())
    }

    @Test
    fun clearsUnknownPositionsOnceAndSavesAfterSeekingBack() {
        val saved = mutableListOf<Long>()
        val progress = PlaybackProgress(42_000L) { saved.add(it) }
        assertEquals(42_000L, progress.position)
        progress.update(null, 100L)
        progress.update(null, 200L)
        assertNull(progress.position)
        progress.update(5_000L, 300L)
        progress.flush()
        assertEquals(listOf(-1L, 5_000L), saved)
    }
}
