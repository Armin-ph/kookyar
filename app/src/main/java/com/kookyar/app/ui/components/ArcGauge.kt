package com.kookyar.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kookyar.app.ui.theme.KookPalette
import com.kookyar.app.ui.theme.KookTheme
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * The main tuner dial («آمپر») — redesigned 2026-12 to the premium,
 * futuristic reference look:
 *
 *  - a full 270° circular band with a 90° gap at the bottom (the same
 *    ±50-cent scale as before: 270° of arc = 100 cents)
 *  - a violet → blue → mint gradient painted straight into the band, with a
 *    soft outer glow pass for depth
 *  - a clearly highlighted ±3-cent «in tune» window at 12 o'clock (glowing
 *    rounded segment + soft halo)
 *  - fine ticks every 5 cents (major every 10) outside the band
 *  - a needle with a glowing tip bubble whose colour follows the deviation:
 *    teal = in tune, cyan → violet → coral as it drifts further out
 *  - a recessed centre disc with concentric rims; [center] content sits on it
 *  - a faint ambient halo + hairline orbit for the glassy 3-D feel
 *
 * Only the visuals changed: the inputs/outputs ([cents], [active],
 * [gaugeSize], [center]) and the exact cents→angle mapping are the same as
 * the previous implementation, so the tuner logic is untouched.
 *
 * The needle angle is ANIMATED with a ~340 ms critically-damped tween so raw
 * ~21 Hz readings glide into place instead of jumping.
 */
@Composable
fun ArcGauge(
    cents: Double,
    modifier: Modifier = Modifier,
    active: Boolean = true,
    gaugeSize: Dp = 250.dp,
    center: @Composable () -> Unit = {}
) {
    val palette = KookTheme.colors
    val clamped = cents.coerceIn(-50.0, 50.0)

    val needleDeg by animateFloatAsState(
        targetValue = (clamped / 50.0 * SPAN_DEG).toFloat(),
        animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing),
        label = "needleDeg"
    )

    val tint by animateColorAsState(
        targetValue = deviationTint(abs(clamped), palette, active),
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "needleTint"
    )

    val inTune = active && abs(clamped) <= MusicTheoryInTuneCents

    Box(
        modifier = modifier.size(width = gaugeSize, height = gaugeSize * GAUGE_HEIGHT_RATIO),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = min(size.width, size.height)
            val cx = size.width / 2f
            val cy = size.height / 2f

            val bandR = s * 0.355f   // radius of the coloured band
            val bandW = s * 0.052f   // band thickness
            val discR = s * 0.195f   // recessed centre disc
            val needleR0 = s * 0.215f
            val needleR1 = bandR

            fun polar(deg: Float, r: Float): Offset {
                val rad = Math.toRadians(deg.toDouble())
                return Offset((cx + r * sin(rad)).toFloat(), (cy - r * cos(rad)).toFloat())
            }

            fun bandArc(color: Color, width: Float, alpha: Float = 1f) {
                drawArc(
                    color = color.copy(alpha = alpha),
                    startAngle = 135f,          // bottom-left …
                    sweepAngle = SWEEP_DEG,     // … through the top …
                    useCenter = false,          // … to bottom-right
                    topLeft = Offset(cx - bandR, cy - bandR),
                    size = Size(bandR * 2f, bandR * 2f),
                    style = Stroke(width = width, cap = StrokeCap.Butt)
                )
            }

            // 0) ambient halo — a soft glow that follows the needle colour
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tint.copy(alpha = if (inTune) 0.16f else 0.09f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = s * 0.50f
                ),
                radius = s * 0.50f,
                center = Offset(cx, cy)
            )

            // 1) hairline orbit around the whole dial (depth / glass feel)
            drawCircle(
                color = palette.cardBorder.copy(alpha = 0.32f),
                radius = s * 0.475f,
                center = Offset(cx, cy),
                style = Stroke(width = s * 0.0035f)
            )

            // 2) recessed groove behind the band
            bandArc(palette.cardStrong, bandW * 1.45f, 0.55f)
            bandArc(palette.card, bandW * 1.18f, 0.35f)

            // 3) coloured band: soft wide glow pass + crisp band
            drawArc(
                brush = arcBrush(cx, cy, palette, alpha = 0.30f),
                startAngle = 135f,
                sweepAngle = SWEEP_DEG,
                useCenter = false,
                topLeft = Offset(cx - bandR, cy - bandR),
                size = Size(bandR * 2f, bandR * 2f),
                style = Stroke(width = bandW * 2.05f, cap = StrokeCap.Butt)
            )
            drawArc(
                brush = arcBrush(cx, cy, palette, alpha = 1f),
                startAngle = 135f,
                sweepAngle = SWEEP_DEG,
                useCenter = false,
                topLeft = Offset(cx - bandR, cy - bandR),
                size = Size(bandR * 2f, bandR * 2f),
                style = Stroke(width = bandW, cap = StrokeCap.Butt)
            )
            // rounded end caps (violet on the left, teal on the right)
            drawCircle(palette.violet, bandW / 2f, polar(-SPAN_DEG, bandR))
            drawCircle(palette.mint, bandW / 2f, polar(SPAN_DEG, bandR))

            // 4) the «in tune» window at 12 o'clock (±3 cents)
            if (active) {
                val win = (MusicTheoryInTuneCents / 50.0 * SPAN_DEG).toFloat()
                val start = -90f - win
                drawArc(
                    color = palette.mint.copy(alpha = 0.12f),
                    startAngle = start,
                    sweepAngle = win * 2f,
                    useCenter = false,
                    topLeft = Offset(cx - bandR, cy - bandR),
                    size = Size(bandR * 2f, bandR * 2f),
                    style = Stroke(width = bandW * 1.90f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = palette.mint.copy(alpha = if (inTune) 1f else 0.85f),
                    startAngle = start,
                    sweepAngle = win * 2f,
                    useCenter = false,
                    topLeft = Offset(cx - bandR, cy - bandR),
                    size = Size(bandR * 2f, bandR * 2f),
                    style = Stroke(width = bandW * 0.42f, cap = StrokeCap.Round)
                )
            }

            // 5) measurement ticks: minor every 5 cents, major every 10
            var c = -50
            while (c <= 50) {
                val deg = (c / 50f) * SPAN_DEG
                val major = c % 10 == 0
                val r0 = bandR + bandW * 0.78f
                val r1 = r0 + bandW * (if (major) 0.95f else 0.55f)
                drawLine(
                    color = if (major) palette.onBackground.copy(alpha = 0.55f)
                    else palette.textDim.copy(alpha = 0.38f),
                    start = polar(deg, r0),
                    end = polar(deg, r1),
                    strokeWidth = if (major) s * 0.0055f else s * 0.0032f,
                    cap = StrokeCap.Round
                )
                c += 5
            }

            // 6) recessed centre disc (the [center] slot sits on it)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.cardStrong.copy(alpha = 0.85f),
                        palette.card.copy(alpha = 0.35f)
                    ),
                    center = Offset(cx, cy),
                    radius = discR
                ),
                radius = discR,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = palette.cardBorder.copy(alpha = 0.55f),
                radius = discR,
                center = Offset(cx, cy),
                style = Stroke(width = s * 0.004f)
            )
            drawCircle(
                color = palette.cardBorder.copy(alpha = 0.22f),
                radius = discR * 0.83f,
                center = Offset(cx, cy),
                style = Stroke(width = s * 0.0025f)
            )

            // 7) needle: glowing tip bubble + gradient stem
            val tip = polar(needleDeg, needleR1)
            val base = polar(needleDeg, needleR0)

            // halo around the pivot ring (keeps the short stem intentional)
            drawCircle(
                color = tint.copy(alpha = 0.10f),
                radius = s * 0.030f,
                center = base
            )
            // soft glow behind the tip
            drawCircle(color = tint.copy(alpha = 0.10f), radius = s * 0.072f, center = tip)
            drawCircle(color = tint.copy(alpha = 0.20f), radius = s * 0.042f, center = tip)
            // stem grows out of the centre ring toward the band
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(tint.copy(alpha = 0.20f), tint),
                    start = base,
                    end = tip
                ),
                start = base,
                end = tip,
                strokeWidth = s * 0.012f,
                cap = StrokeCap.Round
            )
            // tip bubble sitting on the band
            drawCircle(color = palette.card, radius = s * 0.021f, center = tip)
            drawCircle(color = tint, radius = s * 0.0135f, center = tip)
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = s * 0.005f,
                center = tip
            )
        }

        // centre readout (cents / status / celebration) — same slot as before
        Box(modifier = Modifier.align(Alignment.Center), contentAlignment = Alignment.Center) {
            center()
        }
    }
}

/**
 * Needle tint by deviation: teal when in tune, then cyan → violet → coral
 * as the note drifts further away. Muted when the mic is not listening.
 */
private fun deviationTint(dev: Double, p: KookPalette, active: Boolean): Color {
    if (!active) return p.textDim
    return when {
        dev <= MusicTheoryInTuneCents -> p.mint
        dev <= 12.0 -> lerp(p.mint, p.cyan, ((dev - MusicTheoryInTuneCents) / (12.0 - MusicTheoryInTuneCents)).toFloat())
        dev <= 30.0 -> lerp(p.cyan, p.violet, ((dev - 12.0) / 18.0).toFloat())
        else -> lerp(p.violet, p.coral, ((dev - 30.0) / 20.0).toFloat().coerceIn(0f, 1f))
    }
}

/**
 * The band gradient, expressed in sweep-gradient stops. Compose's sweep
 * gradient starts at 3 o'clock (0°) and runs clockwise, while the arc runs
 * from 135° (bottom-left) through the top (270°) to 45° (bottom-right) — so
 * the visible range is 0.375 → 1.0 → 0.125 of the gradient. The colours keep
 * the same value on both sides of the 0/1 seam so the join is invisible.
 *
 *  - 0.375 bottom-left → violet
 *  - 0.50  left        → violet/blue
 *  - 0.62  top-left    → cyan
 *  - 0.75  top         → mint (teal, right at the in-tune window)
 *  - 0.88  top-right   → cyan
 *  - 1.00  right       → mint  (continues into 0.0 at the seam)
 *  - 0.125 bottom-right→ mint (soft teal end cap)
 */
private fun arcBrush(cx: Float, cy: Float, p: KookPalette, alpha: Float): Brush =
    Brush.sweepGradient(
        0.000f to p.mint.copy(alpha = alpha),
        0.125f to p.mint.copy(alpha = alpha),
        0.375f to p.violet.copy(alpha = alpha),
        0.500f to lerp(p.violet, p.cyan, 0.50f).copy(alpha = alpha),
        0.620f to p.cyan.copy(alpha = alpha),
        0.750f to p.mint.copy(alpha = alpha),
        0.880f to p.cyan.copy(alpha = alpha),
        1.000f to p.mint.copy(alpha = alpha),
        center = Offset(cx, cy)
    )

/** Compact circular dial used inside the theme preview cards. */
@Composable
fun MiniGauge(
    modifier: Modifier = Modifier,
    needleTint: Color = KookTheme.colors.gold,
    trackColor: Color? = null
) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.09f
        val radius = size.minDimension / 2f - stroke
        drawArc(
            color = trackColor ?: Color.White.copy(alpha = 0.25f),
            startAngle = 150f,
            sweepAngle = 240f,
            useCenter = false,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        drawArc(
            brush = Brush.sweepGradient(listOf(needleTint.copy(alpha = 0.15f), needleTint, needleTint.copy(alpha = 0.15f))),
            startAngle = 240f,
            sweepAngle = 60f,
            useCenter = false,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        // needle tilted right like the mockups
        val rad = Math.toRadians(285.0)
        drawLine(
            color = needleTint,
            start = Offset(
                (size.width / 2 + (radius - stroke) * cos(rad)).toFloat(),
                (size.height / 2 + (radius - stroke) * sin(rad)).toFloat()
            ),
            end = Offset(
                (size.width / 2 + (radius - stroke * 3) * cos(rad)).toFloat(),
                (size.height / 2 + (radius - stroke * 3) * sin(rad)).toFloat()
            ),
            strokeWidth = stroke * 0.5f,
            cap = StrokeCap.Round
        )
    }
}

/** Total needle sweep in degrees (±50 cents); unchanged scale. */
private const val SPAN_DEG = 135f

/** Arc sweep of the band: 270° with a 90° gap at the bottom. */
private const val SWEEP_DEG = 270f

/** Canvas height / width ratio — keeps the dial 1:1 without wasting layout. */
private const val GAUGE_HEIGHT_RATIO = 0.88f

/** The tuner's in-tune tolerance (2-3 cents), mirrored for the visuals only. */
private const val MusicTheoryInTuneCents = 3.0
