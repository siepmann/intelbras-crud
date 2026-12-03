package org.siepmann.intelbrasdevices.testing

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.siepmann.intelbrasdevices.ui.theme.AppColor
import org.siepmann.intelbrasdevices.ui.theme.AppTheme

/**
 * Base dos testes de screenshot: tela de 402x874 dp a 3x, o mesmo tamanho do iPhone 17 usado nos snapshots do iOS.
 * Por padrão só o componente é capturado (largura da tela); `fullScreen` captura a tela inteira.
 * As imagens ficam em `src/test/snapshots/<Classe>/<nome>.png`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w402dp-h874dp-xxhdpi")
abstract class SnapshotTest {
    @get:Rule
    val compose = createComposeRule()

    protected fun snapshot(
        name: String,
        fullScreen: Boolean = false,
        content: @Composable () -> Unit,
    ) {
        compose.setContent {
            AppTheme {
                val size = if (fullScreen) Modifier.fillMaxSize() else Modifier.fillMaxWidth()
                Box(size.background(AppColor.background)) { content() }
            }
        }
        compose.onRoot().captureRoboImage(
            filePath = "src/test/snapshots/${javaClass.simpleName}/$name.png",
            roborazziOptions = options,
        )
    }

    private companion object {
        /** Pequena tolerância para absorver diferenças de renderização de texto entre máquinas. */
        val options =
            RoborazziOptions(
                compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0.01f),
            )
    }
}
