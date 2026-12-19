package com.klaudjoshkurta.hydro.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.hydro.R
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import com.klaudjoshkurta.hydro.ui.home.components.AddWaterBottomSheet
import com.klaudjoshkurta.hydro.utils.StickerImage

@Composable
fun HomeScreen(
    showAddSheet: Boolean,
    sheetVisible: Boolean,
    onShowAddSheet: (Boolean) -> Unit,
    onCustomAmount: (WaterUnit) -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToSettings: () -> Unit,
) {
    val unit = WaterUnit.ML

    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            StickerImage(
                drawableRes = R.drawable.fishbowl_dry,
                contentDescription = null,
                size = 400.dp,
            )

            Box(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = { onShowAddSheet(true) },
                    modifier = Modifier.width(100.dp).height(64.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_plus),
                        contentDescription = null
                    )
                }
            }
        }

        if (showAddSheet) {
            AddWaterBottomSheet(
                unit = unit,
                visible = sheetVisible,
                onDismiss = { onShowAddSheet(false) },
                onSelectContainer = { /**container -> onAddWater(container.amountMl, container)*/ },
                onCustomClick = { onCustomAmount(unit) },
            )
        }
    }
}
