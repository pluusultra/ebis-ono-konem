package ru.konem.ebis.desktop

import java.awt.Canvas
import java.awt.event.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeletionKeysTest {
    private val source = Canvas()

    @Test
    fun shiftBackspaceAndShiftDeleteReachComposeAsPlainDeletion() {
        for (key in listOf(KeyEvent.VK_BACK_SPACE, KeyEvent.VK_DELETE)) {
            val original = keyPress(key, KeyEvent.SHIFT_DOWN_MASK)
            val normalized = checkNotNull(withoutShiftForDeletion(original))

            assertEquals(0, normalized.modifiersEx)
            assertEquals(original.keyCode, normalized.keyCode)
            assertEquals(original.id, normalized.id)
            assertEquals(original.component, normalized.component)
        }
    }

    @Test
    fun plainDeletionAndOtherShortcutsKeepTheirModifiers() {
        assertNull(withoutShiftForDeletion(keyPress(KeyEvent.VK_BACK_SPACE, 0)))
        assertNull(withoutShiftForDeletion(keyPress(KeyEvent.VK_LEFT, KeyEvent.SHIFT_DOWN_MASK)))
        assertNull(withoutShiftForDeletion(keyPress(
            KeyEvent.VK_DELETE,
            KeyEvent.SHIFT_DOWN_MASK or KeyEvent.CTRL_DOWN_MASK,
        )))
    }

    private fun keyPress(key: Int, modifiers: Int) =
        KeyEvent(source, KeyEvent.KEY_PRESSED, 0L, modifiers, key, KeyEvent.CHAR_UNDEFINED)
}
