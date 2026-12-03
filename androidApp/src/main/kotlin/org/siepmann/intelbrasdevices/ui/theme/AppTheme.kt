package org.siepmann.intelbrasdevices.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

/** Teto do tamanho de fonte do sistema, para o layout não quebrar com texto muito grande. */
private const val MAX_FONT_SCALE = 1.2f

private val colorScheme =
    lightColorScheme(
        primary = AppColor.primary,
        onPrimary = AppColor.background,
        background = AppColor.background,
        surface = AppColor.background,
        onSurface = AppColor.textPrimary,
        error = AppColor.error,
    )

/** Tema claro único; o app não tem modo escuro. */
@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val density = LocalDensity.current
    val capped = Density(density.density, density.fontScale.coerceAtMost(MAX_FONT_SCALE))
    CompositionLocalProvider(LocalDensity provides capped) {
        MaterialTheme(colorScheme = colorScheme) {
            content()
        }
    }
}
