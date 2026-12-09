package com.kookyar.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kookyar.app.core.i18n.LocalAppLang
import com.kookyar.app.ui.theme.KookPalette
import com.kookyar.app.ui.theme.KookTheme
import com.kookyar.app.ui.theme.Vazirmatn
import com.kookyar.app.utils.toNum
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * The tuner's main dial («آمپر») — a wide-open half-circle gauge, rebuilt
 * 2026-12 to the second reference design:
 *
 *  - a 180° arc: both ends sit on the horizontal diameter at the bottom, the
 *    top is a clean open semicircle (no full ring anymore)
 *  - the coloured tube carries the whole violet → blue → neon-green → cyan
 *    story of the reference: purple/magenta on the −50 side, green right at
 *    12 o'clock, cyan/teal on the +50 side, with a three-pass glow so the band
 *    reads as a lit neon tube instead of a flat stroke
 *  - a clearly brighter, slightly thicker «in tune» block around 0 (±7 cents)
 *    that also gets an extra halo while the note is actually in tune
 *  - fine ticks every 2 cents (long every 10, longest at 0 / ±25 / ±50)
 *    plus the −50 / −25 / 0 / +25 / +50 labels, localised digits and all
 *  - a hair-thin glowing needle that grows out of a lit hub knob, its colour
 *    following the deviation (teal in tune → cyan → violet → coral)
 *  - a hairline orbit outside the band and a soft recessed hub for depth
 *
 * Only visuals changed: the inputs/outputs ([cents], [active], [gaugeSize],
 * [center]), the ±50-cent range and the cents→angle mapping stay the ones the
 * tuner already uses, so the audio engine is untouched. The needle is still
 * driven by real readings and only smoothed with a short tween (~320 ms).
 *
 * [center] content is laid out UNDER the hub (the free strip at the bottom of
 * the gauge), which is where the reference puts its deviation readout — the
 * half-circle itself stays clean.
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
    val lang = LocalAppLang.current
    val clamped = cents.coerceIn(-50.0, 50.0)

    // real reading -> needle angle, smoothed so the ~21 Hz stream glides
    val needle by animateFloatAsState(
        targetValue = angleOf(clamped.toFloat()),
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "needleAngle"
    )

    val tint by animateColorAsState(
        targetValue = deviationTint(abs(clamped), palette, active),
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "needleTint"
    )

    val inTune = active && abs(clamped) <= IN_TUNE_CENTS

    // The five scale labels are static — measure them once per language.
    val measurer = rememberTextMeasurer()
    val labels: List<TextLayoutResult> = remember(measurer, lang) {
        listOf(-50, -25, 0, 25, 50).map { v ->
            val text = if (v > 0) "+${v.toNum(lang)}" else v.toNum(lang)
            measurer.measure(
                text = AnnotatedString(text),
                style = TextStyle(
                    fontFamily = Vazirmatn,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp
                )
            )
        }
    }

    Box(
        modifier = modifier.size(width = gaugeSize, height = gaugeSize * HEIGHT_RATIO)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val bandR = w * BAND_R_RATIO              // radius of the band centre line
            val bandW = bandR * BAND_W_RATIO          // tube thickness
            val cx = w / 2f
            val cy = bandR + bandW / 2f + w * 0.030f  // pivot: the arc's centre

            fun polar(deg: Float, r: Float): Offset {
                val rad = Math.toRadians(deg.toDouble())
                // Compose angles: 0° = 3 o'clock, growing clockwise
                return Offset((cx + r * cos(rad)).toFloat(), (cy + r * sin(rad)).toFloat())
            }

            /** Half-circle stroke from 9 o'clock through 12 to 3 o'clock. */
            fun arc(
                color: Color,
                radius: Float,
                widthPx: Float,
                cap: StrokeCap = StrokeCap.Butt,
                startDeg: Float = 180f,
                sweepDeg: Float = 180f
            ) {
                drawArc(
                    color = color,
                    startAngle = startDeg,
                    sweepAngle = sweepDeg,
                    useCenter = false,
                    topLeft = Offset(cx - radius, cy - radius),
                    size = Size(radius * 2f, radius * 2f),
                    style = Stroke(width = widthPx, cap = cap)
                )
            }

            fun arc(brush: Brush, radius: Float, widthPx: Float, cap: StrokeCap = StrokeCap.Butt) {
                drawArc(
                    brush = brush,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(cx - radius, cy - radius),
                    size = Size(radius * 2f, radius * 2f),
                    style = Stroke(width = widthPx, cap = cap)
                )
            }

            // ---------------------------------------------------------------
            // 1) ambient glow — barely there, just lifts the dial off the page
            // ---------------------------------------------------------------
            val haloCenter = Offset(cx, cy - bandR * 0.35f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tint.copy(alpha = if (inTune) 0.10f else 0.055f), Color.Transparent),
                    center = haloCenter,
                    radius = w * 0.56f
                ),
                radius = w * 0.56f,
                center = haloCenter
            )

            // hairline orbit just outside the tube (glass rim in the reference)
            arc(
                color = palette.onBackground.copy(alpha = 0.14f),
                radius = bandR + bandW * 1.30f,
                widthPx = w * 0.0026f
            )

            // ---------------------------------------------------------------
            // 2) the neon tube: three widening glow passes, then the solid band
            // ---------------------------------------------------------------
            arc(bandBrush(cx, cy, palette, 0.05f), bandR, bandW * 2.65f, StrokeCap.Round)
            arc(bandBrush(cx, cy, palette, 0.10f), bandR, bandW * 1.72f, StrokeCap.Round)
            arc(bandBrush(cx, cy, palette, 0.20f), bandR, bandW * 1.22f, StrokeCap.Round)
            arc(bandBrush(cx, cy, palette, 1f), bandR, bandW, StrokeCap.Round)

            // inner shadow — a thin dark edge so the tube has depth
            arc(
                color = palette.onBackground.copy(alpha = 0.12f),
                radius = bandR - bandW * 0.40f,
                widthPx = bandW * 0.22f
            )
            // crisp outer highlight — the tube's lit edge
            arc(
                color = Color.White.copy(alpha = 0.16f),
                radius = bandR + bandW * 0.40f,
                widthPx = bandW * 0.16f
            )

            // rounded tube ends, each in its own colour
            val endLeft = polar(180f, bandR)
            val endRight = polar(0f, bandR)
            val capGlow = if (palette.isLight) 0.14f else 0.24f
            drawCircle(palette.violet.copy(alpha = capGlow), bandW * 0.95f, endLeft)
            drawCircle(lerp(palette.cyan, Color.White, 0.30f).copy(alpha = capGlow), bandW * 0.95f, endRight)
            drawCircle(palette.violet, bandW * 0.5f, endLeft)
            drawCircle(lerp(palette.cyan, Color.White, 0.22f), bandW * 0.5f, endRight)

            // ---------------------------------------------------------------
            // 3) the «in tune» block at 12 o'clock
            // ---------------------------------------------------------------
            val winDeg = (IN_TUNE_SEGMENT / 50.0 * 90.0).toFloat()
            drawArc(
                color = palette.mint.copy(alpha = if (inTune) 0.24f else 0.13f),
                startAngle = 270f - winDeg,
                sweepAngle = winDeg * 2f,
                useCenter = false,
                topLeft = Offset(cx - bandR, cy - bandR),
                size = Size(bandR * 2f, bandR * 2f),
                style = Stroke(width = bandW * 2.05f, cap = StrokeCap.Butt)
            )
            drawArc(
                color = palette.mint,
                startAngle = 270f - winDeg,
                sweepAngle = winDeg * 2f,
                useCenter = false,
                topLeft = Offset(cx - bandR, cy - bandR),
                size = Size(bandR * 2f, bandR * 2f),
                style = Stroke(width = bandW * 1.24f, cap = StrokeCap.Round)
            )
            drawArc(
                color = lerp(palette.mint, Color.White, 0.45f).copy(alpha = 0.75f),
                startAngle = 270f - winDeg * 0.82f,
                sweepAngle = winDeg * 1.64f,
                useCenter = false,
                topLeft = Offset(cx - bandR, cy - bandR),
                size = Size(bandR * 2f, bandR * 2f),
                style = Stroke(width = bandW * 0.34f, cap = StrokeCap.Round)
            )

            // ---------------------------------------------------------------
            // 4) ticks: every 2 cents, longer every 10, longest at 0 / ±25 / ±50
            // ---------------------------------------------------------------
            val tickOuter = bandR - bandW * 0.92f
            var c = -50
            while (c <= 50) {
                val deg = angleOf(c.toFloat())
                val major = c == 0 || c % 25 == 0
                val medium = !major && c % 10 == 0
                val len = when {
                    major -> bandR * 0.135f
                    medium -> bandR * 0.105f
                    else -> bandR * 0.075f
                }
                val alpha = when {
                    major -> 0.80f
                    medium -> 0.50f
                    else -> 0.30f
                }
                drawLine(
                    color = palette.onBackground.copy(alpha = alpha),
                    start = polar(deg, tickOuter),
                    end = polar(deg, tickOuter - len),
                    strokeWidth = when {
                        major -> w * 0.0062f
                        medium -> w * 0.0042f
                        else -> w * 0.0030f
                    },
                    cap = StrokeCap.Round
                )
                c += 2
            }

            // ---------------------------------------------------------------
            // 5) needle — thin, lit, driven by the real deviation
            // ---------------------------------------------------------------
            val hubR = w * HUB_R_RATIO
            val tip = polar(needle, bandR - bandW * 0.10f)
            val root = polar(needle, hubR * 1.15f)
            val needleColor = when {
                // on a light page a white-ish needle would vanish — darken it
                palette.isLight -> lerp(tint, palette.onBackground, 0.38f)
                active -> lerp(tint, Color.White, 0.30f)
                else -> lerp(tint, Color.White, 0.10f)
            }

            drawLine(
                color = tint.copy(alpha = if (!active) 0.06f else if (palette.isLight) 0.10f else 0.16f),
                start = root,
                end = tip,
                strokeWidth = w * 0.017f,
                cap = StrokeCap.Round
            )
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(needleColor.copy(alpha = 0.55f), needleColor),
                    start = root,
                    end = tip
                ),
                start = root,
                end = tip,
                strokeWidth = w * 0.0048f,
                cap = StrokeCap.Round
            )
            // the little lit bead where the needle meets the tube
            drawCircle(tint.copy(alpha = if (!active) 0.08f else if (palette.isLight) 0.16f else 0.22f), w * 0.022f, tip)
            drawCircle(tint, w * 0.0092f, tip)
            drawCircle(Color.White.copy(alpha = 0.90f), w * 0.0034f, tip)

            // ---------------------------------------------------------------
            // 6) scale numbers — drawn last so the needle never eats a digit
            // ---------------------------------------------------------------
            val labelR = bandR * 0.600f
            val labelColor = palette.onBackground.copy(alpha = 0.58f)
            listOf(-50, -25, 0, 25, 50).forEachIndexed { i, value ->
                val layout = labels[i]
                val p = polar(angleOf(value.toFloat()), labelR)
                drawText(
                    textLayoutResult = layout,
                    color = if (value == 0) palette.onBackground.copy(alpha = 0.88f) else labelColor,
                    topLeft = Offset(p.x - layout.size.width / 2f, p.y - layout.size.height / 2f)
                )
            }

            // ---------------------------------------------------------------
            // 7) hub — lit knob at the pivot (violet on the left, cyan right)
            // ---------------------------------------------------------------
            drawCircle(
                brush = Brush.sweepGradient(
                    0.00f to palette.cyan.copy(alpha = 0.22f),
                    0.50f to palette.violet.copy(alpha = 0.24f),
                    1.00f to palette.cyan.copy(alpha = 0.22f),
                    center = Offset(cx, cy)
                ),
                radius = hubR * 1.62f,
                center = Offset(cx, cy)
            )
            // on a light page the knob needs a soft contact shadow
            if (palette.isLight) {
                drawCircle(
                    color = palette.onBackground.copy(alpha = 0.10f),
                    radius = hubR * 1.06f,
                    center = Offset(cx, cy)
                )
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        lerp(palette.surfaceVariant, palette.surface, 0.15f),
                        palette.surface
                    ),
                    center = Offset(cx - hubR * 0.35f, cy - hubR * 0.40f),
                    radius = hubR * 1.35f
                ),
                radius = hubR,
                center = Offset(cx, cy)
            )
            drawCircle(
                brush = Brush.sweepGradient(
                    0.00f to palette.cyan.copy(alpha = 0.90f),
                    0.50f to palette.violet.copy(alpha = 0.90f),
                    1.00f to palette.cyan.copy(alpha = 0.90f),
                    center = Offset(cx, cy)
                ),
                radius = hubR,
                center = Offset(cx, cy),
                style = Stroke(width = w * 0.0038f)
            )
            drawCircle(
                color = palette.onBackground.copy(alpha = 0.10f),
                radius = hubR * 0.62f,
                center = Offset(cx, cy),
                style = Stroke(width = w * 0.0022f)
            )
            // small specular arc on top of the knob
            drawArc(
                color = Color.White.copy(alpha = 0.18f),
                startAngle = 205f,
                sweepAngle = 62f,
                useCenter = false,
                topLeft = Offset(cx - hubR * 0.80f, cy - hubR * 0.80f),
                size = Size(hubR * 1.60f, hubR * 1.60f),
                style = Stroke(width = w * 0.0022f, cap = StrokeCap.Round)
            )
        }

        // centre readout (in-tune celebration) — sits under the hub, so the
        // half-circle itself stays as clean as the reference
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = gaugeSize * 0.015f),
            contentAlignment = Alignment.Center
        ) {
            center()
        }
    }
}

/** Cents → Compose angle on the half circle: −50 = 180° (left), 0 = 270° (top), +50 = 360° (right). */
private fun angleOf(cents: Float): Float = 270f + cents / 50f * 90f

/**
 * Needle tint by deviation: teal when in tune, then cyan → violet → coral as
 * the note drifts further away. Muted when the mic is not listening.
 */
private fun deviationTint(dev: Double, p: KookPalette, active: Boolean): Color {
    if (!active) return p.textDim
    return when {
        dev <= IN_TUNE_CENTS -> p.mint
        dev <= 12.0 -> lerp(p.mint, p.cyan, ((dev - IN_TUNE_CENTS) / (12.0 - IN_TUNE_CENTS)).toFloat())
        dev <= 30.0 -> lerp(p.cyan, p.violet, ((dev - 12.0) / 18.0).toFloat())
        else -> lerp(p.violet, p.coral, ((dev - 30.0) / 20.0).toFloat().coerceIn(0f, 1f))
    }
}

/**
 * Tube gradient. Compose's sweep gradient starts at 3 o'clock (0°) and runs
 * clockwise, so the half circle covers 0.5 → 0.75 (top) → 1.0. Cents map to
 * t = 0.75 + cents × 0.005, so the green stays tight around 0 and the left
 * half really is magenta → violet → indigo → royal blue, like the reference:
 *
 *  - 0.500 left end  (−50c) → magenta-violet
 *  - 0.545 (−41c)           → violet
 *  - 0.600 (−30c)           → indigo  (deepened blend)
 *  - 0.655 (−19c)           → royal blue (deepened blend)
 *  - 0.700 (−10c)           → azure
 *  - 0.727 (−5c)            → teal
 *  - 0.750 top (0c)         → neon mint (under the «in tune» block)
 *  - 0.782 (+6c)            → teal → cyan
 *  - 0.830 (+16c)           → cyan
 *  - 0.900 (+30c)           → cyan
 *  - 1.000 right end (+50c) → lighter cyan
 */
private fun bandBrush(cx: Float, cy: Float, p: KookPalette, alpha: Float): Brush =
    Brush.sweepGradient(
        0.500f to lerp(p.violet, p.coral, 0.18f).copy(alpha = alpha),
        0.545f to p.violet.copy(alpha = alpha),
        0.600f to deepBlue(p.violet, p.cyan, 0.32f).copy(alpha = alpha),
        0.655f to deepBlue(p.violet, p.cyan, 0.62f).copy(alpha = alpha),
        0.700f to lerp(p.violet, p.cyan, 0.90f).copy(alpha = alpha),
        0.727f to lerp(p.cyan, p.mint, 0.45f).copy(alpha = alpha),
        0.750f to p.mint.copy(alpha = alpha),
        0.782f to lerp(p.mint, p.cyan, 0.55f).copy(alpha = alpha),
        0.830f to p.cyan.copy(alpha = alpha),
        0.900f to p.cyan.copy(alpha = alpha),
        1.000f to lerp(p.cyan, Color.White, 0.22f).copy(alpha = alpha),
        center = Offset(cx, cy)
    )

/**
 * A plain sRGB blend of violet and cyan only reaches a pale periwinkle, but
 * the reference dial runs through a deep royal blue. This darkens the green /
 * red channels of the blend (the hue still comes from the theme accents) so
 * the middle of the arc reads as saturated blue in every palette.
 */
private fun deepBlue(a: Color, b: Color, t: Float): Color {
    val m = lerp(a, b, t)
    return Color(
        red = m.red * 0.74f,
        green = m.green * 0.58f,
        blue = (m.blue * 0.98f).coerceIn(0f, 1f),
        alpha = m.alpha
    )
}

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

/** Band centre radius as a fraction of the gauge width. */
private const val BAND_R_RATIO = 0.452f

/** Tube thickness as a fraction of the band radius (slim, like the reference). */
private const val BAND_W_RATIO = 0.080f

/** Hub (pivot knob) radius as a fraction of the gauge width. */
private const val HUB_R_RATIO = 0.048f

/** Draw height / width — the lower strip holds the [ArcGauge] centre slot. */
private const val HEIGHT_RATIO = 0.86f

/** Half-width of the highlighted «in tune» block, in cents. */
private const val IN_TUNE_SEGMENT = 7.0

/** The tuner's in-tune tolerance (2-3 cents), mirrored for the visuals only. */
private const val IN_TUNE_CENTS = 3.0
