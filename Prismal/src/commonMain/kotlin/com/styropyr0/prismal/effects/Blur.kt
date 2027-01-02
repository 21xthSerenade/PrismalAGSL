package com.styropyr0.prismal.effects

import androidx.annotation.FloatRange
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import com.styropyr0.prismal.PrismalGlassEffectProvider
import com.styropyr0.prismal.PrismalGlassEffectScopeImpl
import com.styropyr0.prismal.isRenderEffectSupported
import kotlin.math.max

/**
 * Applies a Gaussian blur to the backdrop sample.
 *
 * @param radius Blur radius in pixels.
 * @param edgeTreatment Tile mode for pixels outside the sampled region.
 */
fun PrismalGlassEffectProvider.prismalBlur(
    @FloatRange(from = 0.0) radius: Float,
    edgeTreatment: TileMode = TileMode.Clamp
) {
    if (!isRenderEffectSupported()) {
        if (radius > 0f) {
            legacyFrostStrength = max(
                legacyFrostStrength,
                (radius / 24f).coerceIn(0f, 1f) * 0.42f
            )
        }
        return
    }
    if (radius <= 0f) return

    if (edgeTreatment != TileMode.Clamp || renderEffect != null) {
        if (radius > padding) padding = radius
    }

    val impl = this as? PrismalGlassEffectScopeImpl
    impl?.hasBlur = true
    val layerRadius = radius * (impl?.backdropScale ?: 1f)
    renderEffect = cachedBlurEffect(renderEffect, layerRadius, edgeTreatment)
}

private var lastBlurInput: androidx.compose.ui.graphics.RenderEffect? = null
private var lastBlurRadius: Float = -1f
private var lastBlurEdge: TileMode? = null
private var lastBlurEffect: BlurEffect? = null

/** Reuses the last blur chain when nothing it depends on changed. */
private fun cachedBlurEffect(
    input: androidx.compose.ui.graphics.RenderEffect?,
    radius: Float,
    edgeTreatment: TileMode,
): BlurEffect {
    val cached = lastBlurEffect
    if (cached != null && lastBlurInput === input &&
        lastBlurRadius == radius && lastBlurEdge == edgeTreatment
    ) {
        return cached
    }
    return BlurEffect(input, radius, radius, edgeTreatment).also {
        lastBlurInput = input
        lastBlurRadius = radius
        lastBlurEdge = edgeTreatment
        lastBlurEffect = it
    }
}
