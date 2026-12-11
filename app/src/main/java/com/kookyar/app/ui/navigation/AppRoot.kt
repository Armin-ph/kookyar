package com.kookyar.app.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kookyar.app.AppGraph
import com.kookyar.app.core.i18n.LocalAppLang
import com.kookyar.app.core.i18n.LocalStrings
import com.kookyar.app.core.updater.UpdateChecker
import com.kookyar.app.data.settings.AppSettings
import com.kookyar.app.data.settings.ThemeMode
import com.kookyar.app.ui.components.KookBottomBar
import com.kookyar.app.ui.components.KookEar
import com.kookyar.app.ui.components.KookGuitar
import com.kookyar.app.ui.components.KookMetronome
import com.kookyar.app.ui.components.KookTuningFork
import com.kookyar.app.ui.components.NavItem
import com.kookyar.app.ui.components.SparkleField
import com.kookyar.app.ui.screens.band.BandScreen
import com.kookyar.app.ui.screens.donate.DonitoPaymentScreen
import com.kookyar.app.ui.screens.ear.EarTrainingScreen
import com.kookyar.app.ui.screens.history.HistoryScreen
import com.kookyar.app.ui.screens.instruments.InstrumentsScreen
import com.kookyar.app.ui.screens.metronome.MetronomeScreen
import com.kookyar.app.ui.screens.practice.PracticeScreen
import com.kookyar.app.ui.screens.settings.SettingsScreen
import com.kookyar.app.ui.screens.tuner.TunerScreen
import com.kookyar.app.ui.theme.KookTheme
import com.kookyar.app.ui.theme.KookyarTheme
import com.kookyar.app.ui.theme.Vazirmatn
import kotlinx.coroutines.launch

enum class Routes { TUNER, METRONOME, INSTRUMENTS, EAR, HISTORY, BAND, SETTINGS }

@Composable
fun KookyarApp() {
    val settings by AppGraph.settingsStore.settings
        .collectAsStateWithLifecycle(initialValue = AppSettings())
    KookyarTheme(mode = settings.theme, language = settings.language) {
        AppRoot(themeMode = settings.theme)
    }
}

@Composable
private fun AppRoot(themeMode: ThemeMode) {
    val palette = KookTheme.colors
    val s = LocalStrings.current
    val lang = LocalAppLang.current
    var tab by rememberSaveable { mutableStateOf(Routes.TUNER.name) }
    var showDonate by rememberSaveable { mutableStateOf(false) }
    var practiceOpen by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Silent update check on launch (settings toggle). When a newer release
    // is found, a compact banner offers «مشاهده» instead of interrupting.
    var autoRelease by remember { mutableStateOf<UpdateChecker.RemoteRelease?>(null) }
    var bannerDismissed by rememberSaveable { mutableStateOf(false) }
    var pendingUpdate by remember { mutableStateOf<UpdateChecker.RemoteRelease?>(null) }

    LaunchedEffect(Unit) {
        if (!AppGraph.settingsStore.shouldAutoCheck(AUTO_CHECK_INTERVAL_MS)) return@LaunchedEffect
        val result = UpdateChecker.check()
        AppGraph.settingsStore.setLastUpdateCheck(System.currentTimeMillis())
        result.getOrNull()
            ?.takeIf { UpdateChecker.isNewer(it) }
            ?.let { autoRelease = it }
    }

    // System back: every section (Settings, Band, Instruments, …) returns to the
    // tuner — the app's home screen — instead of leaving the app. On the tuner
    // itself the handler is disabled, so the default behaviour (exit) is kept.
    // The Donito overlay registers its own BackHandler later in the tree, which
    // takes precedence while the payment page is open.
    BackHandler(enabled = tab != Routes.TUNER.name) { tab = Routes.TUNER.name }

    val navItems = remember(lang) {
        listOf(
            NavItem(Routes.EAR.name, s.tabEar, KookEar),
            NavItem(Routes.HISTORY.name, s.tabHistory, Icons.Rounded.ShowChart),
            NavItem(Routes.TUNER.name, s.tabTuner, KookTuningFork),
            NavItem(Routes.INSTRUMENTS.name, s.tabInstruments, KookGuitar),
            NavItem(Routes.METRONOME.name, s.tabMetronome, KookMetronome)
        )
    }

    // FIX: give every Text outside a Surface the theme's onBackground color.
    // Without this, Compose's default LocalContentColor is black, which made
    // page titles (مترونوم، تاریخچه کوک، انتخاب ساز، ...) invisible on the dark
    // gradient background.
    CompositionLocalProvider(LocalContentColor provides palette.onBackground) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(palette.bgTop, palette.bgBottom)))
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    SparkleField(modifier = Modifier.fillMaxSize(), enabled = true)
                    when (Routes.valueOf(tab)) {
                        Routes.TUNER -> TunerScreen(
                            onOpenSettings = { tab = Routes.SETTINGS.name },
                            onOpenInstruments = { tab = Routes.INSTRUMENTS.name },
                            onOpenBand = { tab = Routes.BAND.name },
                            onCycleTheme = {
                                val next = when (themeMode) {
                                    ThemeMode.LIGHT -> ThemeMode.PERSIAN
                                    ThemeMode.PERSIAN -> ThemeMode.NEON
                                    ThemeMode.NEON -> ThemeMode.LIGHT
                                }
                                scope.launch { AppGraph.settingsStore.setTheme(next) }
                            },
                            onOpenPractice = { practiceOpen = true }
                        )
                        Routes.METRONOME -> MetronomeScreen(onOpenSettings = { tab = Routes.SETTINGS.name })
                        Routes.INSTRUMENTS -> InstrumentsScreen(onDone = { tab = Routes.TUNER.name })
                        Routes.EAR -> EarTrainingScreen(onOpenSettings = { tab = Routes.SETTINGS.name })
                        Routes.BAND -> BandScreen(onOpenSettings = { tab = Routes.SETTINGS.name })
                        Routes.HISTORY -> HistoryScreen(onOpenSettings = { tab = Routes.SETTINGS.name })
                        Routes.SETTINGS -> SettingsScreen(
                            onOpenDonate = { showDonate = true },
                            pendingUpdate = pendingUpdate,
                            onPendingUpdateShown = { pendingUpdate = null }
                        )
                    }
                }
                // «نسخهٔ جدید موجود است» — از بررسی خودکار هنگام باز شدن برنامه
                // (به‌جای پاپ‌آپ، یک نوار باریک بالای نوار پایین)
                AnimatedVisibility(
                    visible = autoRelease != null && !bannerDismissed,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    autoRelease?.let { release ->
                        UpdateBanner(
                            version = release.version,
                            onView = {
                                pendingUpdate = release
                                tab = Routes.SETTINGS.name
                            },
                            onDismiss = { bannerDismissed = true }
                        )
                    }
                }
                KookBottomBar(
                    items = navItems,
                    centerRoute = Routes.TUNER.name,
                    selectedRoute = tab,
                    onSelect = { route -> tab = route }
                )
            }

            // صفحهٔ پرداخت ریالی درون‌اپ دونیتو — لایهٔ تمام‌صفحه روی همه‌چیز
            // in-app Donito (Rial) payment screen - full-screen overlay
            if (showDonate) {
                DonitoPaymentScreen(onClose = { showDonate = false })
            }

            // Practice Timer — full-screen overlay opened from the tuner header
            if (practiceOpen) {
                PracticeScreen(onClose = { practiceOpen = false })
            }
        }
    }
}

/** Compact «new version available» bar shown above the bottom navigation. */
@Composable
private fun UpdateBanner(version: String, onView: () -> Unit, onDismiss: () -> Unit) {
    val palette = KookTheme.colors
    val s = LocalStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(palette.card)
            .border(1.dp, palette.mint.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Rounded.SystemUpdateAlt,
            contentDescription = null,
            tint = palette.mint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            "${s.newVersion} $version ${s.available}",
            fontFamily = Vazirmatn,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = palette.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onView) {
            Text(
                s.viewAction,
                fontFamily = Vazirmatn,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = palette.mint
            )
        }
        IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
            Icon(
                Icons.Rounded.Close,
                contentDescription = null,
                tint = palette.textDim,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/** Minimum gap between two background update checks (a manual check also resets it). */
private const val AUTO_CHECK_INTERVAL_MS = 6L * 60L * 60L * 1000L
