package org.siepmann.intelbrasdevices.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test
import org.siepmann.intelbrasdevices.testing.SnapshotTest

class AppThemeTest : SnapshotTest() {
    @Test
    fun capsFontScaleAtOnePointTwo() {
        var scale = 0f
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(3f, fontScale = 2f)) {
                AppTheme { scale = LocalDensity.current.fontScale }
            }
        }
        compose.waitForIdle()
        assertEquals(1.2f, scale, 0f)
    }

    @Test
    fun keepsSmallerFontScale() {
        var scale = 0f
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(3f, fontScale = 1f)) {
                AppTheme { scale = LocalDensity.current.fontScale }
            }
        }
        compose.waitForIdle()
        assertEquals(1f, scale, 0f)
    }

    @Test
    fun palette() =
        snapshot("palette") {
            Column(Modifier.padding(AppSpacing.lg)) {
                listOf(
                    AppColor.primary,
                    AppColor.primarySoft,
                    AppColor.textPrimary,
                    AppColor.textSecondary,
                    AppColor.surface,
                    AppColor.surfaceStrong,
                    AppColor.borderField,
                    AppColor.error,
                    AppColor.surfaceDark,
                ).forEach { color ->
                    Box(Modifier.size(width = 200.dp, height = 32.dp).background(color))
                    Spacer(Modifier.height(AppSpacing.sm))
                }
                Text("Meus dispositivos", style = appText(24, AppFontWeight.Semibold))
                Text("3 dispositivos · 1 pendente", style = appText(14))
            }
        }
}
