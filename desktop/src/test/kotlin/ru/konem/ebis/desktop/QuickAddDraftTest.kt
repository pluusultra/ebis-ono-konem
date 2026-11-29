package ru.konem.ebis.desktop

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runComposeUiTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.time.LocalDate
import java.util.UUID
import java.util.prefs.Preferences

@OptIn(ExperimentalTestApi::class)
class QuickAddDraftTest {
    @get:Rule val folder = TemporaryFolder()

    @Test
    fun ctrlNPrefillsTheTitleWithCaretAtEndAndClearsQuickInputOnlyAfterSaving() {
        val node = "ru/konem/ebis-quick-add-test/${UUID.randomUUID()}"
        val state = AppState(DesktopStore(node).apply { this.folder = this@QuickAddDraftTest.folder.root })
        val today = LocalDate.now()
        val focus = FocusRequester()
        val title = "Купить корм завтра"

        try {
            runComposeUiTest {
                setContent {
                    EbisTheme(ThemeMode.Light) {
                        Box(Modifier.fillMaxSize().onPreviewKeyEvent { onKey(it, state) {} }) {
                            Main(state, today, focus, compact = false)
                            EditOverlay(state, today)
                        }
                    }
                }
                val field = onNode(hasSetTextAction() and isFocused())
                runOnIdle { focus.requestFocus() }
                field.performTextInput(title)

                fun openDetails() {
                    field.performKeyInput {
                        keyDown(Key.CtrlLeft)
                        pressKey(Key.N)
                        keyUp(Key.CtrlLeft)
                    }
                    field.assertTextEquals(title)
                }

                openDetails()
                field.performKeyInput { pressKey(Key.Escape) }
                runOnIdle { focus.requestFocus() }
                field.assertTextEquals(title)
                openDetails()
                field.performTextInput(" утром")
                field.assertTextEquals("$title утром")

                onNodeWithText("Накинуть").performClick()
                runOnIdle {
                    assertEquals("$title утром", state.tasks.single().title)
                    assertEquals("", state.quickAddInput.text)
                }
            }
        } finally {
            Preferences.userRoot().node(node).removeNode()
        }
    }
}
