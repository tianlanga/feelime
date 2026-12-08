package com.feelime.ime.panel

import org.junit.Assert.*
import org.junit.Test

class PrivateClipboardTest {
    @Test
    fun expiresWithoutExtendingOnReadAndClearsBuffers() {
        var now = 2L
        val clip = PrivateClipboard { now }
        val input = "sample".toCharArray()
        assertFalse(clip.hasValue())
        clip.replace(input)
        input.fill('!')
        var buffer: CharArray? = null
        now += PrivateClipboard.LIFETIME_MS - 1
        assertTrue(clip.use { buffer = it; assertArrayEquals("sample".toCharArray(), it) })
        now += 1
        assertFalse(clip.use { error("expired slot cannot be read") })
        assertTrue(checkNotNull(buffer).all { it == '\u0000' })
    }

    @Test
    fun replacingAndClearingErasePreviouslyHeldValues() {
        val clip = PrivateClipboard { 0L }
        clip.replace(charArrayOf('a'))
        var previous: CharArray? = null
        clip.use { previous = it }
        clip.replace(charArrayOf('b'))
        assertEquals('\u0000', checkNotNull(previous)[0])
        clip.use { previous = it }
        clip.clear()
        assertEquals('\u0000', checkNotNull(previous)[0])
        assertFalse(clip.hasValue())
    }
}
