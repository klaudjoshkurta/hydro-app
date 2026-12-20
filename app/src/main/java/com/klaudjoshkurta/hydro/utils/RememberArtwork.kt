package com.klaudjoshkurta.hydro.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalInspectionMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Studio can capture the first frame before a background renderer has finished.
@Composable
internal fun <T> rememberArtwork(vararg keys: Any?, render: () -> T?): T? {
    if (LocalInspectionMode.current) return remember(*keys) { render() }
    return produceState<T?>(null, *keys) {
        value = withContext(Dispatchers.Default) { render() }
    }.value
}
