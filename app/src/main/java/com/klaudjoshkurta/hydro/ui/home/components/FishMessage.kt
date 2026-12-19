package com.klaudjoshkurta.hydro.ui.home.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.hydro.domain.model.BowlFish
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.random.Random

private fun BowlFish.encouragements(waterMl: Int, goalMl: Int): List<String> {
    val remaining = goalMl - waterMl
    if (remaining <= 0) return when (this) {
        BowlFish.GOLDFISH -> listOf("Goal met, buddy!", "You’re golden!", "High fin, friend!")
        BowlFish.CLOWNFISH -> listOf("Goal! Cue the bubbles!", "Sip, sip, hooray!", "Fin-tastic finish!")
        BowlFish.BETTA -> listOf("Goal met. Bravo!", "A toast to you!", "A flawless finish.")
        BowlFish.PUFFERFISH -> listOf("GOAL! I might burst!", "I’m puffed with pride!", "Round of applause!")
        BowlFish.AXOLOTL -> listOf("Goal met. Nap time?", "Let’s chill a bit.", "Cozy victory!")
        BowlFish.JELLYFISH -> listOf("Goal met. Let’s float.", "You’re glowing.", "Rest in the ripples.")
        BowlFish.OCTOPUS -> listOf("Goal! Eight thumbs up!", "All arms applaud!", "Ink-credible finish!")
    }

    val percent = waterMl * 100 / goalMl
    if (percent >= 75) return when (this) {
        BowlFish.GOLDFISH -> listOf("$remaining ml to go, pal!", "We’re so close!", "I’m rooting for you!")
        BowlFish.CLOWNFISH -> listOf("$remaining ml to the fin-ish!", "Sea the finish line?", "Almost fin-ished!")
        BowlFish.BETTA -> listOf("$remaining ml left. Exquisite.", "A grand finale awaits.", "Such finesse!")
        BowlFish.PUFFERFISH -> listOf("Just $remaining ml left!", "SO close!", "I can barely wait!")
        BowlFish.AXOLOTL -> listOf("$remaining ml left. No rush.", "Almost there, friend.", "Take your time.")
        BowlFish.JELLYFISH -> listOf("$remaining ml to the shore.", "Drifting closer…", "Easy does it.")
        BowlFish.OCTOPUS -> listOf("$remaining ml left. I counted!", "All arms on deck!", "Goal within reach!")
    }

    return when (this) {
        BowlFish.GOLDFISH -> listOf("$percent%! Look at us go!", "Sip buddies!", "You made my day!")
        BowlFish.CLOWNFISH -> listOf("$percent%? Holy mackerel!", "Water you up to?", "Making a splash!")
        BowlFish.BETTA -> listOf("$percent%. Simply splendid.", "Impeccable taste.", "A graceful pace.")
        BowlFish.PUFFERFISH -> listOf("$percent% already?!", "Tiny sip, BIG win!", "You’re a big deal!")
        BowlFish.AXOLOTL -> listOf("$percent% and cozy.", "Small sips count.", "I saved you a spot.")
        BowlFish.JELLYFISH -> listOf("$percent%. Go with the flow.", "Breathe in. Float.", "One ripple at a time.")
        BowlFish.OCTOPUS -> listOf("$percent%! High eight!", "You’ve got a grip!", "I’d lend you a hand.")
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
    var message by remember(species, waterMl, goalMl) { mutableStateOf("") }
    var visible by remember(species, waterMl, goalMl) { mutableStateOf(false) }
    LaunchedEffect(species, waterMl, goalMl) {
        val encouragements = species.encouragements(waterMl, goalMl)
        // Lead with the current milestone, then rotate through the fish's other lines.
        delay(if (waterMl >= goalMl) 1300L else Random.nextLong(3500, 6500))
        while (isActive) {
            message = if (message.isEmpty() && lastLine != encouragements.first()) {
                encouragements.first()
            } else {
                encouragements.filterNot { it == lastLine }.random()
            }
            lastLine = message
            visible = true
            delay(3400)
            visible = false
            delay(Random.nextLong(16000, 33000))
        }
    }
    val opacity by animateFloatAsState(if (visible) 1f else 0f, tween(240), label = "Encouragement")
    if (opacity == 0f || message.isEmpty()) return
    val ink = Color(0xFF211D1A)
    Box(
        modifier.graphicsLayer {
            val fish = position()
            val unit = size.width * artworkFraction / 380f
            translationX = (fish.x - 190f) * unit
            translationY = (fish.y - 190f - 32f) * unit - 28.dp.toPx()
            alpha = opacity
        },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = ink,
            modifier = Modifier.drawWithCache {
                val w = size.width
                val h = size.height
                val r = h / 2f
                val tail = 8.dp.toPx()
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
                    drawPath(bubble, ink, style = Stroke(2.dp.toPx()))
                }
            }.padding(horizontal = 18.dp, vertical = 9.dp),
        )
    }
}
