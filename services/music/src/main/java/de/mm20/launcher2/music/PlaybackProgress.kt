package de.mm20.launcher2.music

/** Keep the widget live each second without rewriting preferences on every tick. */
internal class PlaybackProgress(initial: Long, private val save: (Long) -> Unit) {
    var position: Long? = initial.takeIf { it >= 0 }
        private set
    private var persisted = initial
    private var nextSaveAt = 0L

    fun update(value: Long?, now: Long) {
        position = value
        if (value == null || now >= nextSaveAt) {
            flush()
            nextSaveAt = now + 60_000L
        }
    }

    fun flush() {
        val current = position ?: -1L
        if (persisted == current) return
        save(current)
        persisted = current
    }
}
