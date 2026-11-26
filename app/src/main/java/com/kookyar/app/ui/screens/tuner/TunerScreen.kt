package com.kookyar.app.ui.screens.tuner

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kookyar.app.core.audio.Permission
import com.kookyar.app.core.i18n.LocalAppLang
import com.kookyar.app.core.i18n.LocalStrings
import com.kookyar.app.ui.components.ArcGauge
import com.kookyar.app.ui.components.CentsRuler
import com.kookyar.app.ui.components.GlassCard
import com.kookyar.app.ui.components.ParticleBurst
import com.kookyar.app.ui.components.StatusPill
import com.kookyar.app.ui.components.StringPill
import com.kookyar.app.ui.components.StringPillRow
import com.kookyar.app.ui.components.WaveTrace
import com.kookyar.app.ui.theme.KookTheme
import com.kookyar.app.ui.theme.Vazirmatn
import com.kookyar.app.utils.toNum

@Composable
fun TunerScreen(
    onOpenSettings: () -> Unit,
    onOpenInstruments: () -> Unit,
    onOpenBand: () -> Unit,
    onCycleTheme: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    val vm: TunerViewModel = viewModel()
    val state by vm.ui.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val palette = KookTheme.colors
    val s = LocalStrings.current
    val lang = LocalAppLang.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) vm.start(context)
    }

    DisposableEffect(Unit) {
        if (Permission.canRecordAudio(context)) {
            vm.start(context)
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
        onDispose { vm.stop() }
    }

    DisposableEffect(state.settings.keepScreenOn) {
        val window = context.findActivity()?.window
        if (state.settings.keepScreenOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ---------- top bar ---------- //
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Rounded.Settings, s.settings, tint = palette.textDim)
            }
            // band mode entry («کوک گروهی زنده») — next to settings
            IconButton(onClick = onOpenBand) {
                Icon(Icons.Rounded.Groups, s.tabBand, tint = palette.textDim)
            }
            Spacer(Modifier.weight(1f))
            StatusPill(
                text = "${s.instrumentWord}: ${state.instrument.localizedName(lang)} • ${state.tuning.localizedName(lang)}",
                tint = palette.textDim,
                onClick = onOpenInstruments
            )
            Spacer(Modifier.weight(1f))
            // language switch - right next to the theme button
            IconButton(onClick = onToggleLanguage) {
                Text(
                    lang.switchLabel,
                    fontFamily = Vazirmatn,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = palette.gold
                )
            }
            IconButton(onClick = onCycleTheme) {
                Text("✨", fontSize = 20.sp)
            }
        }

        // ---------- gauge hero (note + cents + hint live INSIDE the dial) ---------- //
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (state.settings.particles) {
                ParticleBurst(
                    burstKey = state.burstKey,
                    modifier = Modifier.fillMaxSize()
                )
            }
            ArcGauge(
                cents = state.displayCents,
                active = state.listening && state.frequency > 0,
                gaugeSize = 270.dp
            ) {
                val live = state.listening && state.frequency > 0
                when {
                    live && state.inTune -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(palette.mint.copy(alpha = 0.15f))
                                    .border(2.dp, palette.mint, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Check, null, tint = palette.mint, modifier = Modifier.size(24.dp))
                            }
                            Text(
                                s.lockedCenter,
                                fontFamily = Vazirmatn,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp,
                                color = palette.mint
                            )
                        }
                    }
                    live -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                state.displayNote,
                                fontFamily = Vazirmatn,
                                fontWeight = FontWeight.Black,
                                fontSize = 42.sp,
                                color = palette.onBackground
                            )
                            Text(
                                (if (state.displayCents >= 0) "+" else "\u2212") +
                                    kotlin.math.abs(state.displayCents.coerceIn(-50.0, 50.0)).toNum(lang, 1) +
                                    " ${s.centsUnit}",
                                fontFamily = Vazirmatn,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = palette.textDim
                            )
                            Text(
                                state.hint,
                                fontFamily = Vazirmatn,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = palette.mint,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 30.dp)
                            )
                        }
                    }
                    else -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                state.displayNote,
                                fontFamily = Vazirmatn,
                                fontWeight = FontWeight.Black,
                                fontSize = 42.sp,
                                color = palette.onBackground.copy(alpha = 0.45f)
                            )
                            Text(
                                if (state.listening) s.hintListening else s.statusReady,
                                fontFamily = Vazirmatn,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = palette.textDim,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 30.dp)
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        CentsRuler(
            cents = state.displayCents,
            active = state.listening && state.frequency > 0
        )

        Spacer(Modifier.height(10.dp))

        // ---------- merged status + waveform card ---------- //
        // (the old separate «در حال تحلیل صدا» card and «موج صوتی» card are
        //  one compact card now, so the tuner page fits without scrolling)
        GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                state.inTune -> palette.mint
                                state.listening && state.frequency > 0 -> palette.cyan
                                else -> palette.textDim.copy(alpha = 0.4f)
                            }
                        )
                )
                Spacer(Modifier.size(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        when {
                            state.inTune -> s.statusPerfect
                            state.listening -> s.statusAnalyzing
                            else -> s.statusReady
                        },
                        fontFamily = Vazirmatn,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (state.inTune) palette.mint else palette.onSurface,
                        maxLines = 1
                    )
                    Text(
                        state.hint,
                        fontFamily = Vazirmatn,
                        fontSize = 11.sp,
                        color = palette.textDim,
                        maxLines = 1
                    )
                }
                Spacer(Modifier.size(8.dp))
                AccuracyRing(
                    accuracy = state.accuracy,
                    active = state.listening && state.frequency > 0,
                    ringSize = 44.dp
                )
                Spacer(Modifier.size(8.dp))
                // smart noise filter: one-tap room calibration
                if (state.calibrating) {
                    Text(
                        s.noiseCalibrating,
                        fontFamily = Vazirmatn,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.cyan
                    )
                } else {
                    StatusPill(
                        text = s.noiseCalibrate,
                        tint = palette.cyan,
                        onClick = vm::calibrateNoise
                    )
                }
            }
            WaveTrace(
                samples = state.waveform,
                modifier = Modifier.fillMaxWidth(),
                active = state.listening
            )
            when (state.calibrationResult) {
                true -> Text(
                    s.noiseCalibrated,
                    fontFamily = Vazirmatn,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.mint
                )
                false -> Text(
                    s.noiseCalibrateFail,
                    fontFamily = Vazirmatn,
                    fontSize = 11.sp,
                    color = palette.coral
                )
                else -> {}
            }
        }

        // ---------- permission card ---------- //
        if (state.permissionDenied && !state.listening) {
            Spacer(Modifier.height(10.dp))
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    s.micPermissionNeeded,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textDim
                )
                Spacer(Modifier.height(8.dp))
                StatusPill(
                    text = s.grantPermission,
                    tint = palette.mint,
                    onClick = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                )
            }
        }

        // ---------- strings ---------- //
        if (state.tuning.strings.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                Text(
                    "🪕 ${s.stringsTitle}",
                    fontFamily = Vazirmatn,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = palette.textDim,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                StringPillRow(
                    pills = state.tuning.strings.map { spec ->
                        StringPill(
                            label = s.noteName(spec.step),
                            targetHz = com.kookyar.app.core.music.MusicTheory.frequency(
                                spec.step, spec.octave, state.settings.a4
                            ),
                            step = spec.step,
                            octave = spec.octave
                        )
                    },
                    selectedIndex = state.selectedString,
                    tunedIndexes = state.tunedStrings,
                    onSelect = vm::selectString
                )
                state.selectedString?.let { idx ->
                    val spec = state.tuning.strings.getOrNull(idx)
                    if (spec != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "${s.targetWord}: ${s.noteName(spec.step)} • " +
                                "${com.kookyar.app.core.music.MusicTheory.frequency(spec.step, spec.octave, state.settings.a4).toInt().toNum(lang)} ${s.hzSuffix}",
                            fontFamily = Vazirmatn,
                            fontSize = 11.sp,
                            color = palette.mint
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun AccuracyRing(accuracy: Int, active: Boolean, ringSize: Dp = 44.dp) {
    val palette = KookTheme.colors
    val s = LocalStrings.current
    Box(modifier = Modifier.size(ringSize), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(ringSize)) {
            val stroke = 5.dp.toPx()
            drawCircle(color = palette.cardStrong, style = Stroke(stroke))
            if (active && accuracy > 0) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(palette.cyan, palette.mint, palette.mint)),
                    startAngle = -90f,
                    sweepAngle = 360f * (accuracy / 100f),
                    useCenter = false,
                    style = Stroke(stroke)
                )
            }
        }
        Text(
            if (active) "${accuracy.toNum(LocalAppLang.current)}${s.percentSuffix}" else "–",
            fontFamily = Vazirmatn,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = if (accuracy >= 95) palette.mint else palette.textDim
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
