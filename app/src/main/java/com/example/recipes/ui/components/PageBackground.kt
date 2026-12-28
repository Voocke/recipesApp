package com.example.recipes.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.theme.accentColor
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/** Faint picture behind the content of a page. */
enum class PageBackground(val title: String, internal val draw: DrawScope.() -> Unit) {
    PETALS("Лепестки", { drawPetals() }),
    SPOTS("Пятна", { drawSpots() }),
    BLOTS("Кляксы", { drawBlots() }),
    FLOWERS("Цветы", { drawFlowers() }),
    LEAVES("Листья", { drawLeaves() }),
    WAVES("Волны", { drawWaves() }),
    CONTOURS("Разводы", { drawContours() }),
    CUP_RINGS("Следы чашки", { drawCupRings() }),
    TABLECLOTH("Скатерть", { drawTablecloth() })
}

enum class BackgroundBlur(val radius: Dp) {
    NONE(0.dp),
    LIGHT(8.dp),
    MEDIUM(24.dp),
    STRONG(56.dp);

    /** After the strongest blur comes no blur. */
    fun next(): BackgroundBlur = entries[(ordinal + 1) % entries.size]
}

/** Draws [background] behind the content. The blur works on Android 12 and newer. */
fun Modifier.pageBackground(background: PageBackground, blur: BackgroundBlur): Modifier = drawWithCache {
    val blurRadius = blur.radius.toPx()
    // Recorded once, so that scrolling doesn't draw and blur the picture again
    val layer = obtainGraphicsLayer()
    layer.renderEffect = if (blurRadius > 0f) BlurEffect(blurRadius, blurRadius, TileMode.Clamp) else null
    layer.record { background.draw(this) }
    onDrawBehind { drawLayer(layer) }
}

// Size of the page that the pictures below are drawn for
private const val PAGE_WIDTH = 375f
private const val PAGE_HEIGHT = 733f

/** Scales the picture so that it covers the whole screen. */
private fun DrawScope.fillPage(drawPicture: DrawScope.() -> Unit) {
    val zoom = maxOf(size.width / PAGE_WIDTH, size.height / PAGE_HEIGHT)
    val left = (size.width - PAGE_WIDTH * zoom) / 2
    val top = (size.height - PAGE_HEIGHT * zoom) / 2
    withTransform(
        transformBlock = {
            translate(left, top)
            scale(zoom, zoom, Offset.Zero)
        },
        drawBlock = drawPicture
    )
}

/** Fills [path] with a color that is transparent in the [center] and gets denser towards [radius]. */
private fun DrawScope.drawFading(path: Path, center: Offset, radius: Float, alpha: Float) {
    val colors = listOf(accentColor.copy(alpha = 0f), accentColor.copy(alpha = alpha))
    drawPath(path, Brush.radialGradient(colors, center, radius))
}

/** Smooth closed outline around [center]. [radiusAt] gives the distance to it for an angle in radians. */
private fun outline(center: Offset, radiusAt: (Float) -> Float): Path {
    val pointCount = 120
    val points = List(pointCount) { index ->
        val angle = 2 * PI.toFloat() * index / pointCount
        center + Offset(cos(angle), sin(angle)) * radiusAt(angle)
    }
    return Path().apply {
        val start = (points.last() + points.first()) / 2f
        moveTo(start.x, start.y)
        points.forEachIndexed { index, point ->
            val middle = (point + points[(index + 1) % pointCount]) / 2f
            quadraticTo(point.x, point.y, middle.x, middle.y)
        }
        close()
    }
}

/** Uneven round spot. Different [phase] values give different shapes. */
private fun spot(center: Offset, radius: Float, phase: Float): Path = outline(center) { angle ->
    val unevenness = 0.14f * sin(2 * angle + phase) +
        0.08f * sin(3 * angle + phase * 1.7f) +
        0.04f * sin(5 * angle + phase * 2.3f)
    radius * (1 + unevenness)
}

private val PetalPaths = listOf(
    "M270.2 315.7C207.9 328.6 134 268.8 105.3 182C76.6 95.3 103.8 14.6 166.2 1.7" +
        "C228.5 -11.1 302.4 48.7 331.1 135.4C359.8 222.1 332.5 302.8 270.2 315.7Z",
    "M109.3 519.6C19.8 538.1 -68.9 504.1 -88.9 443.6C-109 383.2 -52.7 319.2 36.8 300.8" +
        "C126.2 282.3 214.9 316.3 235 376.7C255 437.2 198.7 501.1 109.3 519.6Z",
    "M303.5 416.3C365.9 403.5 439.7 463.3 468.4 550C497.2 636.7 469.9 717.4 407.6 730.3" +
        "C345.2 743.2 271.4 683.3 242.7 596.6C213.9 509.9 241.2 429.2 303.5 416.3Z",
    "M464.5 212.4C553.9 193.9 642.7 228 662.7 288.4C682.7 348.8 626.4 412.8 537 431.3" +
        "C447.5 449.8 358.8 415.7 338.8 355.3C318.8 294.9 375 230.9 464.5 212.4Z"
)

private fun DrawScope.drawPetals() = fillPage {
    PetalPaths.forEach { data ->
        val petal = PathParser().parsePathString(data).toPath()
        drawFading(petal, center = Offset(286.9f, 366f), radius = 420f, alpha = 0.24f)
    }
}

private fun DrawScope.drawSpots() = fillPage {
    fun drawSpot(x: Float, y: Float, radius: Float, phase: Float) {
        val center = Offset(x, y)
        drawFading(spot(center, radius, phase), center, radius * 1.2f, alpha = 0.2f)
    }
    drawSpot(x = 50f, y = 90f, radius = 130f, phase = 0.4f)
    drawSpot(x = 330f, y = 210f, radius = 105f, phase = 2.1f)
    drawSpot(x = 105f, y = 360f, radius = 95f, phase = 3.6f)
    drawSpot(x = 325f, y = 500f, radius = 135f, phase = 5.2f)
    drawSpot(x = 70f, y = 660f, radius = 115f, phase = 1.3f)
}

private fun DrawScope.drawBlots() = fillPage {
    val color = accentColor.copy(alpha = 0.12f)
    fun drawBlot(x: Float, y: Float, radius: Float, rays: Int, phase: Float) {
        val center = Offset(x, y)
        val blot = outline(center) { angle ->
            val ray = sin(rays * angle + phase + 0.6f * sin(2 * angle + phase)).coerceAtLeast(0f).pow(4)
            radius * (0.72f + 0.1f * sin(2 * angle + phase) + 0.4f * ray)
        }
        drawPath(blot, color)
        // Drops that flew off
        repeat(rays) { index ->
            val angle = 2 * PI.toFloat() * index / rays + phase
            val distance = radius * (1.4f + 0.22f * sin(index * 2.3f + phase))
            val dropRadius = radius * (0.07f + 0.04f * sin(index * 1.9f + phase))
            drawCircle(color, dropRadius, center + Offset(cos(angle), sin(angle)) * distance)
        }
    }
    drawBlot(x = 70f, y = 110f, radius = 95f, rays = 7, phase = 0.5f)
    drawBlot(x = 320f, y = 280f, radius = 80f, rays = 6, phase = 2.4f)
    drawBlot(x = 80f, y = 450f, radius = 70f, rays = 8, phase = 4.1f)
    drawBlot(x = 290f, y = 620f, radius = 105f, rays = 9, phase = 1.2f)
}

private fun DrawScope.drawFlowers() = fillPage {
    fun drawFlower(x: Float, y: Float, radius: Float, turn: Float) {
        val center = Offset(x, y)
        // Five petals
        val flower = outline(center) { angle -> radius * (0.5f + 0.5f * abs(cos(2.5f * angle + turn))) }
        drawFading(flower, center, radius, alpha = 0.22f)
        drawCircle(accentColor.copy(alpha = 0.14f), radius * 0.16f, center)
    }
    drawFlower(x = 60f, y = 80f, radius = 110f, turn = 0.3f)
    drawFlower(x = 320f, y = 190f, radius = 85f, turn = 1.1f)
    drawFlower(x = 130f, y = 330f, radius = 70f, turn = 0.7f)
    drawFlower(x = 330f, y = 470f, radius = 115f, turn = 0f)
    drawFlower(x = 70f, y = 560f, radius = 90f, turn = 1.4f)
    drawFlower(x = 240f, y = 690f, radius = 75f, turn = 0.9f)
}

private fun DrawScope.drawLeaves() = fillPage {
    fun drawLeaf(x: Float, y: Float, length: Float, degrees: Float) {
        val halfLength = length / 2
        val width = length * 0.36f
        val leaf = Path().apply {
            moveTo(0f, -halfLength)
            cubicTo(width, -halfLength * 0.4f, width * 0.8f, halfLength * 0.5f, 0f, halfLength)
            cubicTo(-width * 0.8f, halfLength * 0.5f, -width, -halfLength * 0.4f, 0f, -halfLength)
            close()
        }
        withTransform({
            translate(x, y)
            rotate(degrees, Offset.Zero)
        }) {
            drawPath(leaf, accentColor.copy(alpha = 0.1f))
            // Vein and stem
            drawLine(
                color = accentColor.copy(alpha = 0.16f),
                start = Offset(0f, -halfLength * 0.6f),
                end = Offset(0f, halfLength * 1.35f),
                strokeWidth = 1.5f,
                cap = StrokeCap.Round
            )
        }
    }
    repeat(7) { row ->
        repeat(4) { column ->
            drawLeaf(
                x = column * 115f + if (row % 2 == 0) 0f else 57f,
                y = 40f + row * 110f,
                length = 70f + (row * 17 + column * 29) % 35,
                degrees = ((row * 67 + column * 131) % 360).toFloat()
            )
        }
    }
}

private fun DrawScope.drawWaves() = fillPage {
    repeat(7) { index ->
        fun heightAt(x: Float) =
            80f + index * 100f + 26f * sin(x / PAGE_WIDTH * 7.5f + index * 1.3f)

        val step = PAGE_WIDTH / 15
        val wave = Path().apply {
            moveTo(0f, heightAt(0f))
            repeat(15) { part ->
                val x = part * step
                val endHeight = heightAt(x + step)
                // Control point that makes the curve pass exactly through the middle of the part
                val controlHeight = 2 * heightAt(x + step / 2) - (heightAt(x) + endHeight) / 2
                quadraticTo(x + step / 2, controlHeight, x + step, endHeight)
            }
            lineTo(PAGE_WIDTH, PAGE_HEIGHT)
            lineTo(0f, PAGE_HEIGHT)
            close()
        }
        // The waves overlap, so the page gets denser towards the bottom
        drawPath(wave, accentColor.copy(alpha = 0.03f))
    }
}

private fun DrawScope.drawContours() = fillPage {
    fun drawRings(x: Float, y: Float, count: Int, phase: Float) {
        repeat(count) { index ->
            val ring = spot(Offset(x, y), radius = 24f + index * 26f, phase = phase + index * 0.16f)
            drawPath(ring, accentColor.copy(alpha = 0.2f), style = Stroke(width = 1.4f))
        }
    }
    drawRings(x = 40f, y = 150f, count = 9, phase = 0.6f)
    drawRings(x = 340f, y = 560f, count = 11, phase = 3.2f)
}

private fun DrawScope.drawCupRings() = fillPage {
    fun drawCupRing(x: Float, y: Float, radius: Float, startAngle: Float) {
        val center = Offset(x, y)
        drawCircle(accentColor.copy(alpha = 0.1f), radius, center, style = Stroke(width = 8f))
        drawCircle(accentColor.copy(alpha = 0.14f), radius - 5f, center, style = Stroke(width = 1.5f))
        // Side where more of the coffee was spilled
        drawArc(
            color = accentColor.copy(alpha = 0.12f),
            startAngle = startAngle,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = center - Offset(radius + 4f, radius + 4f),
            size = Size(2 * radius + 8f, 2 * radius + 8f),
            style = Stroke(width = 4f, cap = StrokeCap.Round)
        )
    }
    drawCupRing(x = 60f, y = 110f, radius = 85f, startAngle = 20f)
    drawCupRing(x = 325f, y = 250f, radius = 72f, startAngle = 200f)
    drawCupRing(x = 255f, y = 320f, radius = 72f, startAngle = 80f)
    drawCupRing(x = 75f, y = 520f, radius = 95f, startAngle = 300f)
    drawCupRing(x = 320f, y = 660f, radius = 80f, startAngle = 140f)
}

private fun DrawScope.drawTablecloth() {
    val color = accentColor.copy(alpha = 0.094f)
    val stripe = 24.dp.toPx()
    var x = 0f
    while (x < size.width) {
        drawRect(color, topLeft = Offset(x, 0f), size = Size(stripe, size.height))
        x += stripe * 2
    }
    var y = 0f
    while (y < size.height) {
        drawRect(color, topLeft = Offset(0f, y), size = Size(size.width, stripe))
        y += stripe * 2
    }
}
