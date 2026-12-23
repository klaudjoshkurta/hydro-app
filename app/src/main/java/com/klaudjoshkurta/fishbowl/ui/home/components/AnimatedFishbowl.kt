package com.klaudjoshkurta.fishbowl.ui.home.components

import com.klaudjoshkurta.fishbowl.utils.stickerPop

import androidx.compose.ui.res.stringResource
import com.klaudjoshkurta.fishbowl.R
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.util.lerp
import com.klaudjoshkurta.fishbowl.domain.model.BowlFish
import com.klaudjoshkurta.fishbowl.ui.home.FishbowlArtwork
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlSizes
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlMotion
import com.klaudjoshkurta.fishbowl.ui.preview.FishbowlPreview
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewSurface
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewData
import com.klaudjoshkurta.fishbowl.ui.home.rememberFishbowlSticker
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlStickers

// Coordinates in the artwork's 380-unit grid.
private const val FishThreshold = 0.5f
private const val SwimSurfaceY = 216f
private const val FullSurfaceY = 166f
private const val FishHalfHeight = 22f

@Composable
internal fun AnimatedFishbowl(
    artwork: FishbowlArtwork,
    selectedFish: BowlFish,
    onFishClick: () -> Unit,
    waterMl: Int,
    goalMl: Int,
    animation: IntakeAnimation,
    isForeground: Boolean,
    showMessages: Boolean,
    modifier: Modifier = Modifier,
) {
    val level by remember(animation, goalMl) {
        derivedStateOf { (animation.amountMl / goalMl).coerceIn(0f, 1f) }
    }
    val ripple by remember(animation) {
        derivedStateOf { (sin(animation.phase * 4 * PI) * (1f - animation.phase)).toFloat() }
    }

    val canSwim by remember(animation, goalMl) { derivedStateOf { level >= FishThreshold } }
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val active = isForeground && (LocalInspectionMode.current || lifecycleState == Lifecycle.State.RESUMED)
    val motionScale = rememberCoroutineScope().coroutineContext[MotionDurationScale]
    val fish = artwork.fish[selectedFish]
    val swim = if (canSwim && fish != null) {
        rememberFishMotion(selectedFish, running = active && motionScale?.scaleFactor != 0f)
    } else null
    val fishAlpha by animateFloatAsState(
        if (swim != null) 1f else 0f, FishbowlMotion.Fish.arrival, label = "Fish arrival",
    )
    val waterline = remember(animation, goalMl) {
        derivedStateOf {
            if (level < FishThreshold) {
                // Lift the first cup above the gravel, then fill up to swimming depth.
                lerp(286f, SwimSurfaceY, level / FishThreshold) +
                    12f * (1f - level / 0.075f).coerceAtLeast(0f)
            } else {
                lerp(SwimSurfaceY, FullSurfaceY, (level - FishThreshold) / (1f - FishThreshold))
            }
        }
    }
    val side = artwork.water.width
    val inset = (artwork.bowl.width - side) / 2
    val unit = side / 380f
    val fishName = selectedFish.displayName()
    fun swimSurface() = waterline.value + abs(ripple) * 9f
    BoxWithConstraints(modifier.stickerPop()) {
        Image(artwork.bowl, null, Modifier.matchParentSize())
        // Composite the fish against the water's alpha, never the opaque bowl underneath.
        Box(Modifier.matchParentSize().graphicsLayer {
            compositingStrategy = if (swim != null) CompositingStrategy.Offscreen else CompositingStrategy.Auto
        }) {
            WaterLayer(
                artwork = artwork,
                animation = animation,
                levelFraction = { level },
                waterline = { waterline.value },
                ripple = { ripple },
                modifier = Modifier.matchParentSize(),
            )
            if (swim != null && fish != null) {
                Canvas(Modifier.matchParentSize()) {
                    scale(size.width / artwork.bowl.width, pivot = Offset.Zero) {
                        drawFish(fish, swim.value, fishAlpha, swimSurface(), inset, unit)
                    }
                }
            }
        }
        if (swim != null) {
            val pixelsPerUnit = constraints.maxWidth * unit / artwork.bowl.width
            Box(
                Modifier.align(Alignment.Center)
                    .absoluteOffset {
                        val center = swim.value.position(swimSurface())
                        IntOffset(
                            ((center.x - 190f) * pixelsPerUnit).roundToInt(),
                            ((center.y - 190f) * pixelsPerUnit).roundToInt(),
                        )
                    }
                    .size(FishbowlSizes.fishTouchTarget)
                    .semantics { contentDescription = fishName }
                    .clickable(
                        interactionSource = null,
                        indication = null,
                        role = Role.Button,
                        onClickLabel = stringResource(R.string.choose_fish),
                        onClick = onFishClick,
                    ),
            )
            FishMessage(
                enabled = active && showMessages,
                species = selectedFish,
                waterMl = waterMl,
                goalMl = goalMl,
                position = { swim.value.position(swimSurface()) },
                artworkFraction = side.toFloat() / artwork.bowl.width,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

// This layer only observes intake changes. Swimming reuses the composited water.
@Composable
private fun WaterLayer(
    artwork: FishbowlArtwork,
    animation: IntakeAnimation,
    levelFraction: () -> Float,
    waterline: () -> Float,
    ripple: () -> Float,
    modifier: Modifier,
) {
    val surface = remember { Path() }
    val fill = remember { Path() }
    val side = artwork.water.width
    val inset = (artwork.bowl.width - side) / 2
    val unit = side / 380f
    val surfaceStroke = remember(unit) { Stroke(width = 3.5f * unit) }
    val rimCover = remember(artwork) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF78ACF7), Color(0x0078ACF7)),
            startY = inset + 184f * unit,
            endY = inset + 201f * unit,
        )
    }
    Canvas(modifier.graphicsLayer {
        compositingStrategy = CompositingStrategy.Offscreen
    }) {
        val level = levelFraction()
        if (level <= 0f) return@Canvas
        scale(size.width / artwork.bowl.width, pivot = Offset.Zero) {
            // Fit the surface to the curved glass in the artwork's 380-unit grid.
            val motion = sin(animation.phase * PI).toFloat()
            val original = (1f - (1f - level) * 25f - motion).coerceIn(0f, 1f)
            val offset = IntOffset(inset, inset)
            val bounds = IntSize(side, side)
            if (original == 1f) {
                drawImage(artwork.water, dstOffset = offset, dstSize = bounds)
                return@scale
            }
            val height = waterline()
            val dy = (height - 211f) / 115f
            val radius = 116f * sqrt(1f - dy * dy) * unit
            val center = inset + 185f * unit
            val y = inset + height * unit
            val depth = radius * 0.17f
            val tilt = ripple() * 9f * unit
            val left = center - radius
            val right = center + radius
            surface.reset()
            surface.moveTo(left, y + tilt)
            surface.cubicTo(
                left, y - depth + tilt, right, y - depth - tilt, right, y - tilt,
            )
            fill.reset()
            fill.addPath(surface)
            fill.lineTo((inset + side).toFloat(), y - tilt)
            fill.lineTo((inset + side).toFloat(), (inset + side).toFloat())
            fill.lineTo(inset.toFloat(), (inset + side).toFloat())
            fill.lineTo(inset.toFloat(), y + tilt)
            fill.close()
            surface.cubicTo(
                right, y + depth - tilt, left, y + depth + tilt, left, y + tilt,
            )
            surface.close()
            clipPath(fill) {
                drawImage(artwork.water, dstOffset = offset, dstSize = bounds)
            }
            // Cover the fixed waterline in the asset before drawing the moving one.
            drawRect(
                rimCover, size = Size(artwork.bowl.width.toFloat(), inset + 201f * unit),
                blendMode = BlendMode.SrcAtop,
            )
            drawPath(surface, Color(0xFFB4DEFF), alpha = 0.35f, blendMode = BlendMode.SrcAtop)
            drawPath(
                surface, Color(0xFF211D1A),
                style = surfaceStroke,
                blendMode = BlendMode.SrcAtop,
            )
            if (original > 0f) {
                drawImage(artwork.water, dstOffset = offset, dstSize = bounds, alpha = original)
            }
        }
    }
}

private fun FishPose.position(surfaceY: Float): Offset {
    val top = surfaceY + 18f + FishHalfHeight
    val bottom = maxOf(top, 283f - FishHalfHeight)
    return Offset(x, lerp(top, bottom, depth))
}

private fun DrawScope.drawFish(
    fish: ImageBitmap,
    pose: FishPose,
    alpha: Float,
    surfaceY: Float,
    inset: Int,
    unit: Float,
) {
    val (x, y) = pose.position(surfaceY)
    val zoom = FishHalfHeight * 2f * unit / (fish.height * 0.8f)
    withTransform({
        translate(inset + x * unit, inset + y * unit)
        rotate(pose.tilt, Offset.Zero)
        scale(zoom * pose.facing, zoom * pose.stretch, Offset.Zero)
    }) {
        // The water's alpha keeps the fish behind the plant, rocks and glass glints.
        drawImage(
            fish,
            topLeft = Offset(-fish.width * 0.51f, -fish.height * 0.5f),
            alpha = alpha,
            blendMode = BlendMode.SrcAtop,
        )
    }
}

@FishbowlPreview
@Composable
private fun AnimatedFishbowlPreview() {
    PreviewSurface {
        rememberFishbowlSticker()?.let { artwork ->
            AnimatedFishbowl(
                artwork = artwork,
                selectedFish = BowlFish.GOLDFISH,
                onFishClick = {},
                waterMl = PreviewData.intakeMl,
                goalMl = PreviewData.goalMl,
                animation = rememberIntakeAnimation(PreviewData.intakeMl),
                isForeground = true,
                showMessages = true,
                modifier = Modifier.size(FishbowlStickers.fishbowl.size),
            )
        }
    }
}
