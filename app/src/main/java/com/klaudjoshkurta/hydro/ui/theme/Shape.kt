package com.klaudjoshkurta.hydro.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** Hydro-specific shapes complement the standard Material theme shapes. */
internal object HydroShapes {
    val card = RoundedCornerShape(28.dp)
    val profileField = RoundedCornerShape(18.dp)
    val keypadKey = RoundedCornerShape(22.dp)
    val circle = CircleShape

    private val selectorRadius = 32.dp
    val selector = RoundedCornerShape(selectorRadius)
    val selectorOption = RoundedCornerShape(selectorRadius - Space.selectorInset)
}
