package com.feelime.ime.panel

/** Single transient slot. No serializing, clipboard mirroring, or string-valued metadata. */
internal class PrivateClipboard(private val now: () -> Long) {
    private var value: CharArray? = null
    private var expiresAt = 0L

    fun replace(text: CharArray) {
        clear()
        require(text.isNotEmpty() && text.size <= MAX_LENGTH)
        value = text.copyOf()
        expiresAt = now() + LIFETIME_MS
    }

    fun hasValue(): Boolean {
        if (value != null && now() >= expiresAt) clear()
        return value != null
    }

    /** Scoped access on the IME main thread; never retain the provided array. */
    fun use(block: (CharArray) -> Unit): Boolean {
        if (!hasValue()) return false
        block(checkNotNull(value))
        return true
    }

    fun clear() {
        value?.fill('\u0000')
        value = null
        expiresAt = 0L
    }

    companion object {
        const val LIFETIME_MS = 5 * 60 * 1000L
        const val MAX_LENGTH = 1024
    }
}
