package com.klaudjoshkurta.fishbowl.ui.home.components

import com.klaudjoshkurta.fishbowl.R
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.fishbowl.domain.model.BowlFish
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import com.klaudjoshkurta.fishbowl.ui.theme.Space
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlType
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlSizes
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlMotion
import androidx.compose.ui.platform.LocalInspectionMode
import com.klaudjoshkurta.fishbowl.ui.preview.FishbowlPreview
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewSurface
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewData
import androidx.compose.foundation.layout.size

@Composable
private fun BowlFish.encouragements(waterMl: Int, goalMl: Int): List<String> {
    val remaining = goalMl - waterMl
    val percent = waterMl * 100 / goalMl
    val messages = if (remaining <= 0) when (this) {
        BowlFish.GOLDFISH -> R.array.message_goldfish_goal
        BowlFish.CLOWNFISH -> R.array.message_clownfish_goal
        BowlFish.BETTA -> R.array.message_betta_goal
        BowlFish.PUFFERFISH -> R.array.message_pufferfish_goal
        BowlFish.AXOLOTL -> R.array.message_axolotl_goal
        BowlFish.JELLYFISH -> R.array.message_jellyfish_goal
        BowlFish.OCTOPUS -> R.array.message_octopus_goal
    } else if (percent >= 75) when (this) {
        BowlFish.GOLDFISH -> R.array.message_goldfish_close
        BowlFish.CLOWNFISH -> R.array.message_clownfish_close
        BowlFish.BETTA -> R.array.message_betta_close
        BowlFish.PUFFERFISH -> R.array.message_pufferfish_close
        BowlFish.AXOLOTL -> R.array.message_axolotl_close
        BowlFish.JELLYFISH -> R.array.message_jellyfish_close
        BowlFish.OCTOPUS -> R.array.message_octopus_close
    } else when (this) {
        BowlFish.GOLDFISH -> R.array.message_goldfish_progress
        BowlFish.CLOWNFISH -> R.array.message_clownfish_progress
        BowlFish.BETTA -> R.array.message_betta_progress
        BowlFish.PUFFERFISH -> R.array.message_pufferfish_progress
        BowlFish.AXOLOTL -> R.array.message_axolotl_progress
        BowlFish.JELLYFISH -> R.array.message_jellyfish_progress
        BowlFish.OCTOPUS -> R.array.message_octopus_progress
    }
    val resources = LocalResources.current
    val argument = if (percent >= 75) remaining else percent
    return remember(resources, LocalConfiguration.current, messages, argument) {
        resources.getStringArray(messages).map { it.format(argument) }
    }
}

@Composable
internal fun FishMessage(
    enabled: Boolean,
    species: BowlFish,
    waterMl: Int,
    goalMl: Int,
    position: () -> Offset,
    artworkFraction: Float,
    modifier: Modifier = Modifier,
) {
    var lastLine by rememberSaveable(species) { mutableStateOf("") }
    if (!enabled) return
    val encouragements = species.encouragements(waterMl, goalMl)
    val inspecting = LocalInspectionMode.current
    var message by remember(species, waterMl, goalMl) {
        mutableStateOf(if (inspecting) encouragements.first() else "")
    }
    var visible by remember(species, waterMl, goalMl) { mutableStateOf(inspecting) }
    LaunchedEffect(species, waterMl, goalMl, encouragements) {
        if (inspecting) return@LaunchedEffect
        // Lead with the current milestone, then rotate through the fish's other lines.
        delay(FishbowlMotion.Fish.firstMessageDelayMillis(waterMl >= goalMl))
        while (isActive) {
            message = if (message.isEmpty() && lastLine != encouragements.first()) {
                encouragements.first()
            } else {
                encouragements.filterNot { it == lastLine }.random()
            }
            lastLine = message
            visible = true
            delay(FishbowlMotion.Fish.messageVisibleMillis)
            visible = false
            delay(FishbowlMotion.Fish.nextMessageDelayMillis())
        }
    }
    val opacity = animateFloatAsState(if (visible) 1f else 0f, FishbowlMotion.Fish.messageFade, label = "Encouragement")
    // Only the layer needs every fade frame. Remove the bubble once it is transparent.
    val showing by remember(opacity) { derivedStateOf { opacity.value > 0f } }
    if (!showing || message.isEmpty()) return
    val ink = Color(0xFF211D1A)
    Box(
        modifier.graphicsLayer {
            val fish = position()
            val unit = size.width * artworkFraction / 380f
            translationX = (fish.x - 190f) * unit
            translationY = (fish.y - 190f - 32f) * unit - 28.dp.toPx()
            alpha = opacity.value
        },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            style = FishbowlType.rowTitle,
            color = ink,
            modifier = Modifier.drawWithCache {
                val w = size.width
                val h = size.height
                val r = h / 2f
                val tail = FishbowlSizes.speechBubbleTail.toPx()
                val bubble = Path().apply {
                    moveTo(r, 0f)
                    lineTo(w - r, 0f)
                    cubicTo(w + r / 3, 0f, w + r / 3, h, w - r, h)
                    lineTo(w / 2 + tail, h)
                    lineTo(w / 2, h + tail)
                    lineTo(w / 2 - tail, h)
                    lineTo(r, h)
                    cubicTo(-r / 3, h, -r / 3, 0f, r, 0f)
                    close()
                }
                onDrawBehind {
                    drawPath(bubble, Color.White)
                    drawPath(bubble, ink, style = Stroke(FishbowlSizes.speechBubbleStroke.toPx()))
                }
            }.padding(horizontal = Space.bubbleHorizontal, vertical = Space.bubbleVertical),
        )
    }
}

@FishbowlPreview
@Composable
private fun FishMessagePreview() {
    PreviewSurface {
        FishMessage(
            enabled = true,
            species = BowlFish.JELLYFISH,
            waterMl = PreviewData.intakeMl,
            goalMl = PreviewData.goalMl,
            position = { Offset(190f, 222f) },
            artworkFraction = 1f,
            modifier = Modifier.size(320.dp, 160.dp),
        )
    }
}
