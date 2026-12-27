package com.kookyar.app.core.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.kookyar.app.core.metronome.ClickSynth
import com.kookyar.app.core.metronome.MetronomeEngine
import com.kookyar.app.core.music.MusicTheory
import com.kookyar.app.data.model.InstrumentDef
import com.kookyar.app.data.model.TuningDef

/** CompositionLocal for the active language. */
val LocalAppLang = staticCompositionLocalOf { AppLanguage.FA }

/**
 * Every user-facing string of the app, resolved for the active language.
 * Access via `LocalStrings.current` inside composables, or `stringsOf(lang)`
 * in ViewModels / non-composable code.
 *
 * The texts live in the per-language packs (`LangFa.kt`, `LangEn.kt`,
 * `LangEs.kt`, …). Each getter below is a stable key; a missing key falls
 * back to English and then Persian, so a new language can never crash or
 * show an empty label.
 */
@Suppress("MemberVisibilityCanBePrivate")
class Strings(private val lang: AppLanguage) {

    private val pack: Map<String, String> = packFor(lang)

    /** Active language of this instance. */
    val language: AppLanguage get() = lang

    // ---- lookup helpers ----------------------------------------------------

    /** Active language → English → Persian → null. */
    private fun tOrNull(key: String): String? = pack[key] ?: LANG_EN[key] ?: LANG_FA[key]

    /** Active language → English → Persian → the key itself (never empty). */
    private fun t(key: String): String = tOrNull(key) ?: key

    /** Replaces `{name}` placeholders inside a translated template. */
    private fun fmt(key: String, vararg args: Pair<String, String>): String {
        var out = t(key)
        for ((name, value) in args) out = out.replace("{$name}", value)
        return out
    }

    // ---- bottom navigation & common ----------------------------------------
    val tabTuner get() = t("tabTuner")
    val tabMetronome get() = t("tabMetronome")
    val tabInstruments get() = t("tabInstruments")
    val tabEar get() = t("tabEar")
    val tabHistory get() = t("tabHistory")
    val tabBand get() = t("tabBand")
    val settings get() = t("settings")
    val hzSuffix get() = t("hzSuffix")
    val percentSuffix get() = t("percentSuffix")
    val minutesWord get() = t("minutesWord")
    val save get() = t("save")
    val cancel get() = t("cancel")
    val delete get() = t("delete")
    val instrumentWord get() = t("instrumentWord")

    // ---- tuner -------------------------------------------------------------
    val tunerTitle get() = t("tunerTitle")
    val tunerPrompt get() = t("tunerPrompt")
    val tunerPerfect get() = t("tunerPerfect")
    val tunerSubtitle get() = t("tunerSubtitle")
    val statusPerfect get() = t("statusPerfect")
    val statusAnalyzing get() = t("statusAnalyzing")
    val statusReady get() = t("statusReady")
    val centsUnit get() = t("centsUnit")
    val lockedCenter get() = t("lockedCenter")
    val micPermissionNeeded get() = t("micPermissionNeeded")
    val grantPermission get() = t("grantPermission")
    val stringsTitle get() = t("stringsTitle")
    val targetWord get() = t("targetWord")
    val waveOn get() = t("waveOn")
    val waveOff get() = t("waveOff")
    val noiseCalibrate get() = t("noiseCalibrate")
    val noiseCalibrating get() = t("noiseCalibrating")
    val noiseCalibrated get() = t("noiseCalibrated")
    val noiseCalibrateHint get() = t("noiseCalibrateHint")
    val noiseCalibrateFail get() = t("noiseCalibrateFail")
    val quickEar get() = t("quickEar")
    val quickHistory get() = t("quickHistory")
    val unknownNote get() = t("unknownNote")
    val panelWaiting get() = t("panelWaiting")
    val panelPlayHint get() = t("panelPlayHint")
    val panelDetecting get() = t("panelDetecting")
    val panelFlat get() = t("panelFlat")
    val panelSharp get() = t("panelSharp")
    val panelTuned get() = t("panelTuned")
    val panelTunedHint get() = t("panelTunedHint")

    // ---- practice timer ----------------------------------------------------
    val practiceTitle get() = t("practiceTitle")
    val practiceSubtitle get() = t("practiceSubtitle")
    val practiceNewProgram get() = t("practiceNewProgram")
    val practiceEmptyPrograms get() = t("practiceEmptyPrograms")
    val practiceEmptyProgramsHint get() = t("practiceEmptyProgramsHint")
    val practiceCreateProgram get() = t("practiceCreateProgram")
    val practiceProgramWord get() = t("practiceProgramWord")
    val practiceRename get() = t("practiceRename")
    val practiceDuplicate get() = t("practiceDuplicate")
    val practiceDeleteProgram get() = t("practiceDeleteProgram")
    val practiceDeleteProgramConfirm get() = t("practiceDeleteProgramConfirm")
    val practiceDeleteStepConfirm get() = t("practiceDeleteStepConfirm")
    val practiceSteps get() = t("practiceSteps")
    val practiceAddStep get() = t("practiceAddStep")
    val practiceEditStep get() = t("practiceEditStep")
    val practiceEmptySteps get() = t("practiceEmptySteps")
    val practiceEmptyHint get() = t("practiceEmptyHint")
    val practiceTotal get() = t("practiceTotal")
    val practiceStart get() = t("practiceStart")
    val practiceStartWithMetronome get() = t("practiceStartWithMetronome")
    val practiceStartWithMetronomeDesc get() = t("practiceStartWithMetronomeDesc")
    val practiceRepeat get() = t("practiceRepeat")
    val practiceRepeatDesc get() = t("practiceRepeatDesc")
    val practiceChime get() = t("practiceChime")
    val practiceChimeDesc get() = t("practiceChimeDesc")
    val practiceStepName get() = t("practiceStepName")
    val practiceProgramName get() = t("practiceProgramName")
    val practiceStepNameHint get() = t("practiceStepNameHint")
    val practiceDuration get() = t("practiceDuration")
    val practiceBpm get() = t("practiceBpm")
    val practiceBpmHint get() = t("practiceBpmHint")
    val practiceMetronome get() = t("practiceMetronome")
    val practiceRestAfter get() = t("practiceRestAfter")
    val practiceHourShort get() = t("practiceHourShort")
    val practiceMinShort get() = t("practiceMinShort")
    val practiceSecShort get() = t("practiceSecShort")
    val practiceNoBpm get() = t("practiceNoBpm")
    val practiceRest get() = t("practiceRest")
    val practiceStepOf get() = t("practiceStepOf")
    val practiceOf get() = t("practiceOf")
    val practiceRemaining get() = t("practiceRemaining")
    val practiceTotalRemaining get() = t("practiceTotalRemaining")
    val practiceNext get() = t("practiceNext")
    val practiceLastStep get() = t("practiceLastStep")
    val practicePause get() = t("practicePause")
    val practiceResume get() = t("practiceResume")
    val practiceSkip get() = t("practiceSkip")
    val practiceStop get() = t("practiceStop")
    val practiceFinished get() = t("practiceFinished")
    val practiceFinishedDesc get() = t("practiceFinishedDesc")
    val practiceBack get() = t("practiceBack")
    val practiceClose get() = t("practiceClose")
    val practiceAdd get() = t("practiceAdd")
    val practiceBpmChip get() = t("practiceBpmChip")
    /** Program/step names of the sample routine created on first launch. */
    val practiceSeedTitle get() = t("practiceSeedTitle")
    val practiceSeedLongTones get() = t("practiceSeedLongTones")
    val practiceSeedScales get() = t("practiceSeedScales")
    val practiceSeedShortBreak get() = t("practiceSeedShortBreak")

    // ---- tuner hints -------------------------------------------------------
    val hintMicOff get() = t("hintMicOff")
    val hintListening get() = t("hintListening")
    val hintPerfect get() = t("hintPerfect")
    val hintFlat get() = t("hintFlat")
    val hintSharp get() = t("hintSharp")

    // ---- cents ruler -------------------------------------------------------
    val centsMinus50 get() = t("centsMinus50")
    val centsMinus25 get() = t("centsMinus25")
    val centsPlus25 get() = t("centsPlus25")
    val centsPlus50 get() = t("centsPlus50")
    val centsZero get() = t("centsZero")

    // ---- settings ----------------------------------------------------------
    val settingsTitle get() = t("settingsTitle")
    val micSensitivity get() = t("micSensitivity")
    val micSensitivityDesc get() = t("micSensitivityDesc")
    val quarterTones get() = t("quarterTones")
    val quarterTonesDesc get() = t("quarterTonesDesc")
    val hapticsTitle get() = t("hapticsTitle")
    val hapticsDesc get() = t("hapticsDesc")
    val particlesTitle get() = t("particlesTitle")
    val particlesDesc get() = t("particlesDesc")
    val confirmSoundTitle get() = t("confirmSoundTitle")
    val confirmSoundDesc get() = t("confirmSoundDesc")
    val keepScreenOnTitle get() = t("keepScreenOnTitle")
    val keepScreenOnDesc get() = t("keepScreenOnDesc")
    val refFreqTitle get() = t("refFreqTitle")
    val refFreqRange get() = t("refFreqRange")
    val playReference get() = t("playReference")
    val themesSection get() = t("themesSection")
    val themeLight get() = t("themeLight")
    val themeLightDesc get() = t("themeLightDesc")
    val themePersian get() = t("themePersian")
    val themePersianDesc get() = t("themePersianDesc")
    val themeNeon get() = t("themeNeon")
    val themeNeonDesc get() = t("themeNeonDesc")
    val privacyNote get() = t("privacyNote")
    val languageTitle get() = t("languageTitle")
    val languageDesc get() = t("languageDesc")
    val languageFa get() = t("languageFa")
    val languageEn get() = t("languageEn")
    val versionWord get() = t("versionWord")
    val aboutSection get() = t("aboutSection")
    val aboutGitHub get() = t("aboutGitHub")
    val aboutGitHubDesc get() = t("aboutGitHubDesc")
    val aboutTelegram get() = t("aboutTelegram")
    val aboutTelegramDesc get() = t("aboutTelegramDesc")
    val aboutWebsite get() = t("aboutWebsite")
    val aboutWebsiteDesc get() = t("aboutWebsiteDesc")
    val aboutReportBug get() = t("aboutReportBug")
    val aboutReportBugDesc get() = t("aboutReportBugDesc")
    val supportTitle get() = t("supportTitle")
    val supportDesc get() = t("supportDesc")
    val payRial get() = t("payRial")
    val payCrypto get() = t("payCrypto")
    val linkComingSoon get() = t("linkComingSoon")
    val retry get() = t("retry")
    val donateScreenTitle get() = t("donateScreenTitle")
    val donateSecureNote get() = t("donateSecureNote")
    val donateError get() = t("donateError")
    val donateOpenInBrowser get() = t("donateOpenInBrowser")
    val cryptoWalletsTitle get() = t("cryptoWalletsTitle")
    val cryptoWalletsDesc get() = t("cryptoWalletsDesc")
    val copiedToast get() = t("copiedToast")
    val closeWord get() = t("closeWord")

    // ---- updates -----------------------------------------------------------
    val updateSection get() = t("updateSection")
    val checkForUpdate get() = t("checkForUpdate")
    val checkingNow get() = t("checkingNow")
    val lastCheck get() = t("lastCheck")
    val neverChecked get() = t("neverChecked")
    val upToDate get() = t("upToDate")
    val updateFailed get() = t("updateFailed")
    val updateNotFound get() = t("updateNotFound")
    val updateServerError get() = t("updateServerError")
    val newVersion get() = t("newVersion")
    val available get() = t("available")
    val autoUpdateTitle get() = t("autoUpdateTitle")
    val autoUpdateDesc get() = t("autoUpdateDesc")
    val viewAction get() = t("viewAction")
    val downloadApk get() = t("downloadApk")
    val downloading get() = t("downloading")
    val readyToInstall get() = t("readyToInstall")
    val installNow get() = t("installNow")
    val installPermissionNeeded get() = t("installPermissionNeeded")

    // ---- metronome ---------------------------------------------------------
    val metronomeTitle get() = t("metronomeTitle")
    val slower get() = t("slower")
    val faster get() = t("faster")
    val playStop get() = t("playStop")
    val playAction get() = t("playAction")
    val stopAction get() = t("stopAction")
    val subdivisionTitle get() = t("subdivisionTitle")
    val timeSigTitle get() = t("timeSigTitle")
    val beatCountWord get() = t("beatCountWord")
    val less get() = t("less")
    val more get() = t("more")
    val accentPattern get() = t("accentPattern")
    val accentStrong get() = t("accentStrong")
    val accentMedium get() = t("accentMedium")
    val accentNone get() = t("accentNone")
    val accentHint get() = t("accentHint")
    val tapTitle get() = t("tapTitle")
    val tapLast get() = t("tapLast")
    val tapHint get() = t("tapHint")
    val practiceTime get() = t("practiceTime")
    val resetWord get() = t("resetWord")
    val autoRamp get() = t("autoRamp")
    val targetWord2 get() = t("targetWord2")
    val targetBpm get() = t("targetBpm")
    val soundType get() = t("soundType")
    val presetsTitle get() = t("presetsTitle")
    val presetsEmpty get() = t("presetsEmpty")
    val beatsSuffix get() = t("beatsSuffix")
    val savePresetTitle get() = t("savePresetTitle")
    val presetNameHint get() = t("presetNameHint")
    val customSig get() = t("customSig")
    val customSigTitle get() = t("customSigTitle")
    val customSigHint get() = t("customSigHint")
    val applyWord get() = t("applyWord")

    /** Localized label of a metronome subdivision (4/4, 2/4, …). */
    fun subdivisionLabel(sub: MetronomeEngine.Subdivision): String = t(
        when (sub) {
            MetronomeEngine.Subdivision.WHOLE -> "subdivisionWhole"
            MetronomeEngine.Subdivision.HALF -> "subdivisionHalf"
            MetronomeEngine.Subdivision.QUARTER -> "subdivisionQuarter"
            MetronomeEngine.Subdivision.EIGHTH -> "subdivisionEighth"
            MetronomeEngine.Subdivision.SIXTEENTH -> "subdivisionSixteenth"
            MetronomeEngine.Subdivision.THIRTY_SECOND -> "subdivisionThirtySecond"
        }
    )

    /** Localized name of a click sound (Wood, Classic, Digital, Kick, Tombak). */
    fun soundLabel(sound: ClickSynth.ClickSound): String = t(
        when (sound) {
            ClickSynth.ClickSound.WOOD -> "soundWood"
            ClickSynth.ClickSound.CLASSIC -> "soundClassic"
            ClickSynth.ClickSound.DIGITAL -> "soundDigital"
            ClickSynth.ClickSound.KICK -> "soundKick"
            ClickSynth.ClickSound.TOMBAK -> "soundTombak"
        }
    )

    // ---- live band ---------------------------------------------------------
    val bandTitle get() = t("bandTitle")
    val bandSubtitle get() = t("bandSubtitle")
    val bandYourName get() = t("bandYourName")
    val bandNameHint get() = t("bandNameHint")
    val bandRoomName get() = t("bandRoomName")
    val bandRoomHint get() = t("bandRoomHint")
    val bandHostCta get() = t("bandHostCta")
    val bandJoinCta get() = t("bandJoinCta")
    val bandSearching get() = t("bandSearching")
    val bandNothingFound get() = t("bandNothingFound")
    val bandDiscoverFailed get() = t("bandDiscoverFailed")
    val bandJoining get() = t("bandJoining")
    val bandConnectFailed get() = t("bandConnectFailed")
    val bandMembers get() = t("bandMembers")
    val bandYou get() = t("bandYou")
    val bandHostBadge get() = t("bandHostBadge")
    val bandLeave get() = t("bandLeave")
    val bandEndSession get() = t("bandEndSession")
    val bandWaiting get() = t("bandWaiting")
    val bandBack get() = t("bandBack")

    // ---- ear training ------------------------------------------------------
    val earTitle get() = t("earTitle")
    val difficulty get() = t("difficulty")
    val optionsWord get() = t("optionsWord")
    val playRefFirst get() = t("playRefFirst")
    val scoreRound get() = t("scoreRound")
    val scorePoints get() = t("scorePoints")
    val scoreStreak get() = t("scoreStreak")
    val scoreBest get() = t("scoreBest")
    val earStartPrompt get() = t("earStartPrompt")
    val earListenPrompt get() = t("earListenPrompt")
    val btnStartRound get() = t("btnStartRound")
    val btnNextRound get() = t("btnNextRound")
    val btnReplayNote get() = t("btnReplayNote")
    val earHint get() = t("earHint")
    val praiseList get() = t("praiseList").split("|")
    fun wrongAnswer(note: String) = fmt("wrongAnswer", "note" to note)

    // ---- history -----------------------------------------------------------
    val historyTitle get() = t("historyTitle")
    val clearHistory get() = t("clearHistory")
    val chartTitle get() = t("chartTitle")
    val chartSubtitle get() = t("chartSubtitle")
    val last7Days get() = t("last7Days")
    val legendDaily get() = t("legendDaily")
    val legendWeekAvg get() = t("legendWeekAvg")
    val statWeekCount get() = t("statWeekCount")
    val statBestDay get() = t("statBestDay")
    val statAvgAcc get() = t("statAvgAcc")
    val trendTitle get() = t("trendTitle")
    val trendEmpty get() = t("trendEmpty")
    val recentTunings get() = t("recentTunings")
    val nothingYet get() = t("nothingYet")
    fun trendUp(delta: String) = fmt("trendUp", "delta" to delta)
    fun trendDown(delta: String) = fmt("trendDown", "delta" to delta)

    /** Short localized weekday name for the 7-day chart. */
    fun weekday(javaDay: java.time.DayOfWeek): String = t(
        when (javaDay) {
            java.time.DayOfWeek.SATURDAY -> "weekdaySat"
            java.time.DayOfWeek.SUNDAY -> "weekdaySun"
            java.time.DayOfWeek.MONDAY -> "weekdayMon"
            java.time.DayOfWeek.TUESDAY -> "weekdayTue"
            java.time.DayOfWeek.WEDNESDAY -> "weekdayWed"
            java.time.DayOfWeek.THURSDAY -> "weekdayThu"
            java.time.DayOfWeek.FRIDAY -> "weekdayFri"
        }
    )

    // ---- instruments -------------------------------------------------------
    val pickInstrument get() = t("pickInstrument")
    val chromaticAll get() = t("chromaticAll")
    val standardTuning get() = t("standardTuning")

    /** Localized instrument name (Persian names in FA, translated otherwise). */
    fun instrumentName(inst: InstrumentDef): String =
        if (lang == AppLanguage.FA) inst.faName
        else tOrNull("inst_" + inst.id) ?: inst.enName

    /**
     * Localized tuning name. Persian keeps the repository name; the other
     * languages translate the descriptive names and fall back to the Latin
     * notation (C–G–C, DADGAD, C4 …), which is international.
     */
    fun tuningName(def: TuningDef): String {
        if (lang == AppLanguage.FA) return def.name
        val key = when (def.latinName) {
            "Standard" -> "tuningStandard"
            "Drop D" -> "tuningDropD"
            "Half-step down" -> "tuningHalfDown"
            "Open G" -> "tuningOpenG"
            "DADGAD" -> "tuningDadgad"
            "G tuning" -> "tuningGTuning"
            "A tuning" -> "tuningATuning"
            "All notes" -> "tuningAllNotes"
            else -> null
        }
        return key?.let { tOrNull(it) } ?: def.latinName.ifBlank { def.name }
    }

    fun tuningsOf(name: String) = fmt("tuningsOf", "name" to name)

    /** Deviation label of the cents ruler, e.g. «اختلاف: 12 سنت». */
    fun deviation(cents: String) = fmt("deviation", "cents" to cents)

    /** Localized 24-TET note name (دو/ر/…, C/D/…, Do/Ré/…, ド/レ/…). */
    fun noteName(step: Int): String = MusicTheory.localizedName(step, lang)
}

/** CompositionLocal holding the active [Strings]. */
val LocalStrings = staticCompositionLocalOf { Strings(AppLanguage.FA) }

/** Returns the [Strings] for a language (used by ViewModels / non-composable code). */
fun stringsOf(lang: AppLanguage): Strings = Strings(lang)
