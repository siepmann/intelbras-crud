package org.siepmann.intelbrasdevices.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import org.junit.Test
import org.siepmann.intelbrasdevices.testing.SnapshotTest
import org.siepmann.intelbrasdevices.ui.theme.AppSpacing

class AppTextFieldTest : SnapshotTest() {
    private val padded = Modifier.padding(AppSpacing.lg)

    @Test
    fun withEmptyText_shouldShowTitleInsideField() = snapshot("emptyText") { AppTextField("Nome", "", {}, padded) }

    @Test
    fun withText_shouldFloatTitleOverBorder() =
        snapshot("withText") { AppTextField("Nome", "Central Sala", {}, padded) }

    @Test
    fun withError_shouldShowMessageBelowField() =
        snapshot("withError") {
            AppTextField("Senha", "", {}, padded, error = "A senha deve ter 4 ou 6 dígitos", isSecure = true)
        }

    @Test
    fun withSecureText_shouldHideCharacters() =
        snapshot("secureHidden") {
            AppTextField("Senha", "123456", {}, padded, isSecure = true, isRevealed = false)
        }

    @Test
    fun withSecureTextRevealed_shouldShowCharacters() =
        snapshot("secureRevealed") {
            AppTextField("Senha", "123456", {}, padded, isSecure = true, isRevealed = true)
        }
}
