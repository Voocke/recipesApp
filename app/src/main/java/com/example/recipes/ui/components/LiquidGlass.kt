package com.example.recipes.ui.components

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.theme.PaperCream

/** Width of the curved edge that bends the content. */
private val BevelWidth = 16.dp
private val RimWidth = 1.2.dp

/** How much the glass darkens at the very edge. */
private const val EDGE_SHADE = 0.14f

/**
 * Draws the content behind the glass once more, slightly blurred and bent at the edges like in a lens.
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
internal fun Modifier.liquidGlass(state: GlassState, shape: Shape, tint: GlassTint): Modifier {
    val lensLayer = rememberGraphicsLayer()
    val lensShader = remember { RuntimeShader(LENS_SHADER) }
    val tintColor = tint.color.copy(alpha = tint.liquidAlpha)
    var contentOffset by remember { mutableStateOf(Offset.Zero) }

    return this
        .onGloballyPositioned { glass ->
            val content = state.contentCoordinates
            if (content != null && content.isAttached) {
                contentOffset = glass.localPositionOf(content, Offset.Zero)
            }
        }
        .clip(shape)
        .drawWithCache {
            lensLayer.renderEffect = lensEffect(lensShader, shape, tintColor, tint.liquidBlur).asComposeRenderEffect()
            onDrawBehind {
                drawThroughLens(lensLayer, state.contentLayer, contentOffset)
            }
        }
}

private fun DrawScope.drawThroughLens(
    lensLayer: GraphicsLayer,
    contentLayer: GraphicsLayer,
    contentOffset: Offset
) {
    lensLayer.record {
        // The content can have transparent gaps where the page shows through
        drawRect(PaperCream)
        translate(contentOffset.x, contentOffset.y) {
            drawLayer(contentLayer)
        }
    }
    drawLayer(lensLayer)
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun CacheDrawScope.lensEffect(
    shader: RuntimeShader,
    shape: Shape,
    tint: Color,
    blur: Dp
): RenderEffect {
    val outline = shape.createOutline(size, layoutDirection, this)
    val cornerRadius = (outline as? Outline.Rounded)?.roundRect?.topLeftCornerRadius?.x ?: 0f
    val bevel = minOf(BevelWidth.toPx(), size.minDimension / 2).coerceAtLeast(1f)

    shader.setFloatUniform("size", size.width, size.height)
    shader.setFloatUniform("cornerRadius", cornerRadius)
    shader.setFloatUniform("bevel", bevel)
    shader.setFloatUniform("rim", RimWidth.toPx())
    // On a small glass the curved edge takes up all of it, so the shade would darken it completely
    val isSmall = size.minDimension < 2 * BevelWidth.toPx()
    shader.setFloatUniform("shade", if (isSmall) 0f else EDGE_SHADE)
    shader.setFloatUniform(
        "tint", tint.red, tint.green, tint.blue, tint.alpha
    )

    val blurRadius = blur.toPx()
    return RenderEffect.createChainEffect(
        RenderEffect.createRuntimeShaderEffect(shader, "content"),
        RenderEffect.createBlurEffect(blurRadius, blurRadius, Shader.TileMode.CLAMP)
    )
}

private const val LENS_SHADER = """
uniform shader content;
uniform float2 size;
uniform float cornerRadius;
uniform float bevel;
uniform float rim;
uniform float shade;
uniform float4 tint;

const float3 LUMA = float3(0.2126, 0.7152, 0.0722);

float3 contentAt(float2 position) {
    return float3(content.eval(clamp(position, float2(0.5), size - 0.5)).rgb);
}

half4 main(float2 position) {
    // Distance to the edge of the rounded rectangle and the direction to it
    float2 fromCenter = position - size * 0.5;
    float2 corner = abs(fromCenter) - size * 0.5 + cornerRadius;
    float toEdge = cornerRadius - length(max(corner, float2(0.0))) - min(max(corner.x, corner.y), 0.0);
    float2 direction = corner.x > corner.y ? float2(1.0, 0.0) : float2(0.0, 1.0);
    if (corner.x > 0.0 && corner.y > 0.0) {
        direction = normalize(corner);
    }
    direction *= sign(fromCenter);

    // Flat in the middle, round at the edge. Colors bend a little differently, like in real glass
    float slope = clamp(1.0 - toEdge / bevel, 0.0, 1.0);
    float2 bend = direction * (1.0 - sqrt(1.0 - slope * slope)) * bevel;
    float3 color = float3(
        contentAt(position - bend * 0.92).r,
        contentAt(position - bend).g,
        contentAt(position - bend * 1.08).b
    );

    // Livelier colors, then the tint. It is denser over content that is far from it
    // in brightness, so what is written on the glass stays readable
    color = clamp(mix(float3(dot(color, LUMA)), color, 1.3), 0.0, 1.0);
    float difference = abs(dot(color, LUMA) - dot(tint.rgb, LUMA));
    color = mix(color, tint.rgb, tint.a + (1.0 - tint.a) * 0.5 * difference);

    // Soft shade along the edge and a highlight on the rim, brighter where the light falls
    color *= 1.0 - shade * slope * slope;
    float light = 0.35 + 0.65 * abs(dot(direction, float2(0.5, 0.866)));
    color = mix(color, float3(1.0), 0.75 * light * (1.0 - smoothstep(0.0, rim, toEdge)));

    return half4(half3(color), 1.0);
}
"""
