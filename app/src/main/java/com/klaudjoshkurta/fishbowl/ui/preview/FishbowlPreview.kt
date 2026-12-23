package com.klaudjoshkurta.fishbowl.ui.preview

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlTheme

@Preview(name = "Light", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.BINARY)
internal annotation class FishbowlPreview

@Composable
internal fun PreviewSurface(content: @Composable () -> Unit) {
    // Let Studio wrap small components. Center them away from system bars on a device.
    val canvas = if (LocalInspectionMode.current) Modifier else Modifier.fillMaxSize()
    // Keep Studio's static canvas and Run Preview on a device in the same sample state.
    CompositionLocalProvider(LocalInspectionMode provides true) {
        FishbowlTheme {
            Surface(modifier = canvas, color = MaterialTheme.colorScheme.background) {
                Box(contentAlignment = Alignment.Center) { content() }
            }
        }
    }
}

// Layoutlib draws a single window, so position modal content on an inline scrim.
@Composable
internal fun PreviewOverlay(alignment: Alignment, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f)),
        contentAlignment = alignment,
    ) { content() }
}

internal object PreviewData {
    const val name = "Alex Morgan"
    const val goalMl = 2000
    const val intakeMl = 1350
}
