package com.kookyar.app.core.i18n

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Supported UI languages of Kookyar.
 *
 * The app ships fully bilingual (فارسی / English). Strings live in code
 * (not in res/) so switching is instant, works on every device and does
 * not require an activity restart.
 */
enum class AppLanguage(val code: String) {
    FA("fa"),
    EN("en");

    val isFa: Boolean get() = this == FA

    /** Label of the OTHER language - shown on the switch button. */
    val switchLabel: String get() = if (isFa) "EN" else "فا"

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: FA
    }
}

/** CompositionLocal for the active language. */
val LocalAppLang = staticCompositionLocalOf { AppLanguage.FA }

/**
 * Every user-facing string of the app, resolved for the active language.
 * Access via `LocalStrings.current` inside composables.
 */
@Suppress("MemberVisibilityCanBePrivate")
class Strings(private val lang: AppLanguage) {

    private val fa = lang.isFa

    // ---- bottom navigation -------------------------------------------------
    val tabTuner get() = if (fa) "تیونر" else "Tuner"
    val tabMetronome get() = if (fa) "مترونوم" else "Metronome"
    val tabInstruments get() = if (fa) "سازها" else "Instruments"
    val tabEar get() = if (fa) "تمرین گوش" else "Ear"
    val tabHistory get() = if (fa) "تاریخچه" else "History"
    val tabBand get() = if (fa) "گروه" else "Band"

    // ---- shared ------------------------------------------------------------
    val settings get() = if (fa) "تنظیمات" else "Settings"
    val hzSuffix get() = if (fa) "هرتز" else "Hz"
    val percentSuffix get() = if (fa) "٪" else "%"
    val minutesWord get() = if (fa) "دقیقه" else "min"
    val save get() = if (fa) "ذخیره" else "Save"
    val cancel get() = if (fa) "لغو" else "Cancel"
    val delete get() = if (fa) "حذف" else "Delete"
    val instrumentWord get() = if (fa) "ساز" else "Instrument"

    // ---- tuner -------------------------------------------------------------
    val tunerTitle get() = if (fa) "تیونر" else "Tuner"
    val tunerPrompt get() = if (fa) "یه نت بزن تا کوک کنیم" else "Play a note to tune it"
    val tunerPerfect get() = if (fa) "کوک دقیق شد!" else "Perfectly tuned!"
    val tunerSubtitle get() = if (fa) "نت کامل، دقیق و هماهنگ" else "Pure, precise and in harmony"
    val statusPerfect get() = if (fa) "کوک عالی!" else "Perfect!"
    val statusAnalyzing get() = if (fa) "در حال تحلیل صدا" else "Analyzing sound"
    val statusReady get() = if (fa) "آماده کوک" else "Ready to tune"
    val centsUnit get() = if (fa) "سنت" else "cents"
    val lockedCenter get() = if (fa) "کوک شد" else "In tune!"
    val micPermissionNeeded get() = if (fa) "برای کوک کردن، اجازه میکروفون لازم است" else "Microphone permission is needed for tuning"
    val grantPermission get() = if (fa) "اجازه می‌دهم" else "Grant permission"
    val stringsTitle get() = if (fa) "سیم‌ها" else "Strings"
    val targetWord get() = if (fa) "هدف" else "Target"
    val waveOn get() = if (fa) "موج صوتی" else "Sound wave"
    val waveOff get() = if (fa) "خاموش" else "Off"
    val noiseCalibrate get() = if (fa) "کالیبراسیون محیط" else "Calibrate room"
    val noiseCalibrating get() = if (fa) "۳ ثانیه سکوت کن…" else "Stay quiet for 3 seconds…"
    val noiseCalibrated get() = if (fa) "کالیبراسیون انجام شد ✓" else "Calibrated ✓"
    val noiseCalibrateHint get() = if (fa) "در محیط شلوغ یک‌بار بزن تا نویز پس‌زمینه فیلتر شود" else "Run it once in a noisy room to filter background noise"
    val noiseCalibrateFail get() = if (fa) "اول میکروفن را روشن کن" else "Turn the microphone on first"
    val quickEar get() = if (fa) "تمرین گوش" else "Ear training"
    val quickHistory get() = if (fa) "تاریخچه کوک" else "Tuning history"
    val unknownNote get() = if (fa) "؟" else "?"

    // status panel under the gauge (TunerStatusPanel)
    val panelWaiting get() = if (fa) "منتظر صدای ساز..." else "Waiting for your instrument…"
    val panelPlayHint get() = if (fa) "برای شروع، یک نت بنوازید" else "Play a note to begin"
    val panelDetecting get() = if (fa) "در حال تشخیص فرکانس نت..." else "Detecting the note frequency…"
    val panelFlat get() = if (fa) "کمی بم‌تر است؛ بالاتر بکش" else "A little flat — tune up"
    val panelSharp get() = if (fa) "کمی زیرتر است؛ پایین بیا" else "A little sharp — tune down"
    val panelTuned get() = if (fa) "کوک شد!" else "In tune!"
    val panelTunedHint get() = if (fa) "کوک عالی؛ هارمونی کامل" else "Beautiful — perfect harmony"

    // ---- practice timer ----------------------------------------------------
    val practiceTitle get() = if (fa) "تایمر تمرین" else "Practice Timer"
    val practiceSubtitle get() = if (fa) "برنامهٔ تمرین خودت را بساز و یک‌جا اجرا کن" else "Build your practice routine and play it through"
    val practiceNewProgram get() = if (fa) "برنامهٔ جدید" else "New program"
    val practiceEmptyPrograms get() = if (fa) "هنوز برنامه‌ای نساختی" else "No programs yet"
    val practiceEmptyProgramsHint get() = if (fa) "با دکمهٔ «+» یک برنامهٔ تمرین بساز" else "Tap “+” to create your first program"
    val practiceCreateProgram get() = if (fa) "ساخت برنامه" else "Create program"
    val practiceProgramWord get() = if (fa) "برنامه" else "Timer"
    val practiceRename get() = if (fa) "تغییر نام" else "Rename"
    val practiceDuplicate get() = if (fa) "ساختن کپی" else "Duplicate"
    val practiceDeleteProgram get() = if (fa) "حذف برنامه" else "Delete program"
    val practiceDeleteProgramConfirm get() = if (fa)
        "این برنامه و همهٔ مرحله‌هایش حذف شود؟"
    else
        "Delete this program and all of its steps?"
    val practiceDeleteStepConfirm get() = if (fa)
        "این مرحله از برنامه حذف شود؟"
    else
        "Remove this step from the program?"
    val practiceSteps get() = if (fa) "مرحله‌های تمرین" else "Practice steps"
    val practiceAddStep get() = if (fa) "افزودن مرحله" else "Add step"
    val practiceEditStep get() = if (fa) "ویرایش مرحله" else "Edit step"
    val practiceEmptySteps get() = if (fa) "هنوز مرحله‌ای نداری" else "No steps yet"
    val practiceEmptyHint get() = if (fa)
        "با دکمهٔ «افزودن مرحله» اولین بخش تمرینت را بساز"
    else
        "Tap “Add step” to build the first part of your routine"
    val practiceTotal get() = if (fa) "مجموع" else "Total"
    val practiceStart get() = if (fa) "شروع تمرین" else "Start practice"
    val practiceStartWithMetronome get() = if (fa) "شروع با مترونوم" else "Start with metronome"
    val practiceStartWithMetronomeDesc get() = if (fa)
        "مترونوم با سرعت هر مرحله خودکار روشن می‌شود"
    else
        "The metronome follows each step's tempo automatically"
    val practiceRepeat get() = if (fa) "تکرار برنامه" else "Repeat"
    val practiceRepeatDesc get() = if (fa)
        "پس از پایان، از اول تکرار شود"
    else
        "Starts over when the last step ends"
    val practiceChime get() = if (fa) "صدای پایان مرحله" else "Step-end chime"
    val practiceChimeDesc get() = if (fa)
        "با تمام شدن هر مرحله یک صدای ملایم پخش می‌شود"
    else
        "A soft sound plays each time a step ends"
    val practiceStepName get() = if (fa) "نام مرحله" else "Step name"
    val practiceProgramName get() = if (fa) "نام برنامه" else "Program name"
    val practiceStepNameHint get() = if (fa) "مثلاً گام‌ها یا نت کشیده" else "e.g. Long tones or Scales"
    val practiceDuration get() = if (fa) "مدت زمان" else "Duration"
    val practiceBpm get() = if (fa) "سرعت مترونوم" else "Metronome tempo"
    val practiceBpmHint get() = if (fa) "اختیاری" else "optional"
    val practiceMetronome get() = if (fa) "مترونوم این مرحله" else "Metronome in this step"
    val practiceRestAfter get() = if (fa) "استراحت بعد از این مرحله" else "Rest after this step"
    val practiceHourShort get() = if (fa) "ساعت" else "h"
    val practiceMinShort get() = if (fa) "دقیقه" else "m"
    val practiceSecShort get() = if (fa) "ثانیه" else "s"
    val practiceNoBpm get() = if (fa) "بدون مترونوم" else "No metronome"
    val practiceRest get() = if (fa) "استراحت" else "Rest"
    val practiceStepOf get() = if (fa) "مرحله" else "Step"
    val practiceOf get() = if (fa) "از" else "of"
    val practiceRemaining get() = if (fa) "باقی‌ماندهٔ این مرحله" else "Step remaining"
    val practiceTotalRemaining get() = if (fa) "کل باقی‌مانده" else "Total left"
    val practiceNext get() = if (fa) "مرحلهٔ بعد" else "Next up"
    val practiceLastStep get() = if (fa) "آخرین مرحله" else "Last step"
    val practicePause get() = if (fa) "توقف موقت" else "Pause"
    val practiceResume get() = if (fa) "ادامه" else "Resume"
    val practiceSkip get() = if (fa) "مرحلهٔ بعد" else "Skip"
    val practiceStop get() = if (fa) "پایان" else "Stop"
    val practiceFinished get() = if (fa) "تمرین تمام شد!" else "Practice complete!"
    val practiceFinishedDesc get() = if (fa) "آفرین! خسته نباشی" else "Nice work — see you next session"
    val practiceBack get() = if (fa) "بازگشت به برنامه" else "Back to the program"
    val practiceClose get() = if (fa) "بستن" else "Close"
    val practiceAdd get() = if (fa) "افزودن" else "Add"
    val practiceBpmChip get() = if (fa) "BPM" else "BPM"

    // tuner hints (TunerViewModel)
    val hintMicOff get() = if (fa) "میکروفون خاموش است" else "Microphone is off"
    val hintListening get() = if (fa) "داره گوش می‌ده… یه نت بزن" else "Listening… play a note"
    val hintPerfect get() = if (fa) "کوک عالی! هارمونی کامل" else "In tune! Perfect harmony"
    val hintFlat get() = if (fa) "یه‌کم پایین‌تره؛ محکم‌تر بکش" else "A bit flat; tighten the string"
    val hintSharp get() = if (fa) "یه‌کم بالاست؛ شل‌تر کن" else "A bit sharp; loosen the string"

    // cents ruler + gauge scale
    val centsMinus50 get() = if (fa) "۵۰-" else "-50"
    val centsMinus25 get() = if (fa) "۲۵-" else "-25"
    val centsPlus25 get() = if (fa) "۲۵+" else "+25"
    val centsPlus50 get() = if (fa) "۵۰+" else "+50"
    val centsZero get() = if (fa) "۰" else "0"
    fun deviation(cents: String) = if (fa) "اختلاف: $cents سنت" else "Deviation: $cents cents"

    // ---- settings ----------------------------------------------------------
    val settingsTitle get() = if (fa) "تنظیمات" else "Settings"
    val micSensitivity get() = if (fa) "حساسیت میکروفون" else "Microphone sensitivity"
    val micSensitivityDesc get() = if (fa) "برای سازهای خفگ‌تر کمی بیشترش کن" else "Raise it a bit for quieter instruments"
    val quarterTones get() = if (fa) "پشتیبانی ربع‌پرده (سری و کرن)" else "Quarter tones (Sori & Koron)"
    val quarterTonesDesc get() = if (fa) "فعال‌سازی فواصل ربع‌پرده در موسیقی ایرانی" else "Enable Persian quarter-tone intervals"
    val hapticsTitle get() = if (fa) "لرزش هنگام کوک دقیق" else "Vibrate when in tune"
    val hapticsDesc get() = if (fa) "لرزش ملایم وقتی به کوک دقیق می‌رسی" else "A gentle buzz when you hit perfect pitch"
    val particlesTitle get() = if (fa) "انیمیشن ذرات" else "Particle animation"
    val particlesDesc get() = if (fa) "جشن ذرات هنگام کوک دقیق" else "A particle celebration on perfect tuning"
    val confirmSoundTitle get() = if (fa) "صدای تأیید کوک" else "Tuned confirmation sound"
    val confirmSoundDesc get() = if (fa) "پس از کوک دقیق، نت به‌صورت ملایم پخش می‌شود" else "Softly plays the note once you are in tune"
    val keepScreenOnTitle get() = if (fa) "روشن ماندن صفحه" else "Keep screen on"
    val keepScreenOnDesc get() = if (fa) "جلوگیری از خاموش‌شدن صفحه در حین کوک" else "Prevent the screen from sleeping while tuning"
    val refFreqTitle get() = if (fa) "فرکانس مرجع (لا / A4)" else "Reference frequency (A4)"
    val refFreqRange get() = if (fa) "بین ۴۳۰ تا ۴۵۰ هرتز" else "Between 430 and 450 Hz"
    val playReference get() = if (fa) "پخش نت مرجع" else "Play reference note"
    val themesSection get() = if (fa) "پیش‌نمایش تم‌ها" else "Theme preview"
    val themeLight get() = if (fa) "روشن" else "Light"
    val themeLightDesc get() = if (fa) "روشن • خوانا • مینیمال" else "Bright • Readable • Minimal"
    val themePersian get() = if (fa) "سنتی ایرانی" else "Persian classic"
    val themePersianDesc get() = if (fa) "اصیل • هنری • ایرانی" else "Authentic • Artistic • Persian"
    val themeNeon get() = if (fa) "نئون" else "Neon"
    val themeNeonDesc get() = if (fa) "پرجلوه • درخشان • شبانه" else "Vivid • Glowing • Night"
    val privacyNote get() = if (fa)
        "🔒 حریم خصوصی: هیچ صدایی ذخیره یا ارسال نمی‌شود؛ همه پردازش‌ها روی خود گوشی انجام می‌شود."
    else
        "🔒 Privacy: no audio is ever stored or sent; all processing happens on your device."

    // language section
    val languageTitle get() = if (fa) "زبان برنامه" else "App language"
    val languageDesc get() = if (fa) "فارسی یا English — همان لحظه اعمال می‌شود" else "Persian or English — applied instantly"
    val languageFa get() = "فارسی"
    val languageEn get() = "English"

    // version (shown inside «درباره اپلیکیشن»)
    val versionWord get() = if (fa) "نسخه" else "Version"

    // about app (collapsible card in settings)
    val aboutSection get() = if (fa) "درباره اپلیکیشن" else "About app"
    val aboutGitHub get() = if (fa) "سورس اپلیکیشن (گیت‌هاب)" else "Source code (GitHub)"
    val aboutGitHubDesc get() = if (fa) "کد برنامه در گیت‌هاب" else "App code on GitHub"
    val aboutTelegram get() = if (fa) "کانال تلگرام" else "Telegram channel"
    val aboutTelegramDesc get() = if (fa) "اخبار و اعلان‌های نسخه‌های جدید" else "News and release updates"
    val aboutWebsite get() = if (fa) "وبسایت شخصی" else "Personal website"
    val aboutWebsiteDesc get() = if (fa) "صفحهٔ سازندهٔ کوک‌یار" else "Kookyar's developer page"
    val aboutReportBug get() = if (fa) "گزارش مشکل" else "Report bug"
    val aboutReportBugDesc get() =
        if (fa) "فرم گزارش باگ در گیت‌هاب؛ اطلاعات دستگاه خودکار پر می‌شود"
        else "GitHub bug form — device info auto-filled"
    val supportTitle get() = if (fa) "حمایت از کوک‌یار (دونیتو)" else "Support Kookyar (Donito)"
    val supportDesc get() = if (fa)
        "اگر کوک‌یار به کارت اومده، ازش حمایت کن ❤ هر دو روش ریالی و کریپتو"
    else
        "If Kookyar helps you, support it ❤ both Rial and Crypto"
    val payRial get() = if (fa) "پرداخت با ریال" else "Pay with Rial"
    val payCrypto get() = if (fa) "پرداخت با کریپتو" else "Pay with Crypto"
    val linkComingSoon get() = if (fa) "لینک این بخش به‌زودی اضافه می‌شود" else "This link is coming soon"

    // in-app Donito payment screen (ریالی — WebView)
    val retry get() = if (fa) "تلاش مجدد" else "Retry"
    val donateScreenTitle get() = if (fa) "حمایت مالی" else "Donate"
    val donateSecureNote get() = if (fa) "پرداخت امن از طریق دونیتو" else "Secure payment via Donito"
    val donateError get() = if (fa)
        "باز کردن صفحهٔ پرداخت ناموفق بود؛ اتصال اینترنت را بررسی کن."
    else
        "Couldn't open the payment page; check your internet connection."
    val donateOpenInBrowser get() = if (fa) "باز کردن در مرورگر" else "Open in browser"

    // crypto wallets popup (پاپ‌آپ ولت‌های کریپتو)
    val cryptoWalletsTitle get() = if (fa) "ولت‌های کریپتو" else "Crypto wallets"
    val cryptoWalletsDesc get() = if (fa)
        "آدرس ولت را کپی کن و حمایتت را بفرست ❤"
    else
        "Copy a wallet address and send your support ❤"
    val copiedToast get() = if (fa) "آدرس کپی شد ✓" else "Address copied ✓"
    val closeWord get() = if (fa) "بستن" else "Close"

    // update section
    val updateSection get() = if (fa) "به‌روزرسانی برنامه" else "App updates"
    val checkForUpdate get() = if (fa) "بررسی به‌روزرسانی" else "Check for updates"
    val checkingNow get() = if (fa) "در حال بررسی…" else "Checking…"
    val lastCheck get() = if (fa) "آخرین بررسی" else "Last check"
    val neverChecked get() = if (fa) "هنوز بررسی نشده" else "Never checked"
    val upToDate get() = if (fa) "آخرین نسخه را داری ✓" else "You're up to date ✓"
    val updateFailed get() = if (fa) "بررسی ناموفق بود؛ اینترنت را چک کن" else "Check failed; check your connection"
    val updateNotFound get() = if (fa) "ریلیز جدیدی روی گیت‌هاب پیدا نشد (۴۰۴)" else "No release found on GitHub (404)"
    val updateServerError get() = if (fa) "سرور به‌روزرسانی پاسخ نداد؛ کمی بعد دوباره امتحان کن" else "Update server didn't respond; try again later"
    val newVersion get() = if (fa) "نسخه جدید" else "New version"
    val available get() = if (fa) "موجود است" else "available"
    val autoUpdateTitle get() = if (fa) "بررسی خودکار به‌روزرسانی" else "Check for updates automatically"
    val autoUpdateDesc get() = if (fa)
        "هنگام باز کردن برنامه نسخهٔ جدید را چک می‌کند و اطلاع می‌دهد"
    else
        "Checks for a new version on launch and lets you know"
    val viewAction get() = if (fa) "مشاهده" else "View"
    val downloadApk get() = if (fa) "دریافت فایل نصبی" else "Download APK"
    val downloading get() = if (fa) "در حال دریافت…" else "Downloading…"
    val readyToInstall get() = if (fa) "دریافت شد — نصب کن" else "Downloaded — install"
    val installNow get() = if (fa) "نصب" else "Install"
    val installPermissionNeeded get() = if (fa)
        "برای نصب، اجازه «نصب برنامه‌های ناشناس» لازم است"
    else
        "Allow \"install unknown apps\" to continue"

    // ---- metronome ---------------------------------------------------------
    val metronomeTitle get() = if (fa) "مترونوم" else "Metronome"
    val slower get() = if (fa) "آهسته‌تر" else "Slower"
    val faster get() = if (fa) "تندتر" else "Faster"
    val playStop get() = if (fa) "پخش یا توقف" else "Play or stop"
    val subdivisionTitle get() = if (fa) "تقسیم‌بندی" else "Subdivision"
    val timeSigTitle get() = if (fa) "میزان" else "Time signature"
    val beatCountWord get() = if (fa) "تعداد ضرب" else "Beats"
    val less get() = if (fa) "کمتر" else "Less"
    val more get() = if (fa) "بیشتر" else "More"
    val accentPattern get() = if (fa) "الگوی تاکید" else "Accent pattern"
    val accentStrong get() = if (fa) "قوی" else "Strong"
    val accentMedium get() = if (fa) "ملایم" else "Medium"
    val accentNone get() = if (fa) "بدون تاکید" else "None"
    val tapTitle get() = if (fa) "ضربه بزن (TAP)" else "Tap tempo"
    val tapLast get() = if (fa) "آخرین" else "Last"
    val tapHint get() = if (fa) "با ریتم آهنگ ضربه بزن" else "Tap along with the music"
    val practiceTime get() = if (fa) "زمان تمرین" else "Practice time"
    val resetWord get() = if (fa) "صفر کردن" else "Reset"
    val autoRamp get() = if (fa) "تندشونده خودکار" else "Auto speed-up"
    val targetWord2 get() = if (fa) "هدف" else "Target"
    val targetBpm get() = if (fa) "BPM هدف" else "Target BPM"
    val soundType get() = if (fa) "نوع صدا" else "Sound"
    val presetsTitle get() = if (fa) "پیش‌تنظیم‌ها" else "Presets"
    val presetsEmpty get() = if (fa) "تنظیم فعلی را با اسم دلخواه ذخیره کن" else "Save your current setup with a custom name"
    val beatsSuffix get() = if (fa) "ضرب" else "beats"
    val savePresetTitle get() = if (fa) "ذخیره پیش‌تنظیم" else "Save preset"
    val presetNameHint get() = if (fa) "مثلاً: تمرین ۶/۸" else "e.g. 6/8 practice"
    val customSig get() = if (fa) "دلخواه" else "Custom"
    val customSigTitle get() = if (fa) "میزان دلخواه" else "Custom time signature"
    val customSigHint get() = if (fa) "تعداد ضرب‌ها را انتخاب کن" else "Choose the number of beats"
    val applyWord get() = if (fa) "اعمال" else "Apply"

    // ---- band mode (کوک گروهی زنده) ---------------------------------------
    val bandTitle get() = if (fa) "کوک گروهی زنده" else "Live band tuning"
    val bandSubtitle get() = if (fa)
        "همهٔ اعضا به یک وای‌فای وصل باشند؛ یکی گروه را می‌سازد و بقیه می‌پیوندند"
    else
        "Everyone on the same Wi-Fi; one creates the group and the rest join"
    val bandYourName get() = if (fa) "اسم شما" else "Your name"
    val bandNameHint get() = if (fa) "مثلاً: آرش — تار" else "e.g. Armin — Tar"
    val bandRoomName get() = if (fa) "اسم گروه" else "Group name"
    val bandRoomHint get() = if (fa) "مثلاً: تمرین جمعه" else "e.g. Friday practice"
    val bandHostCta get() = if (fa) "ساخت گروه" else "Create group"
    val bandJoinCta get() = if (fa) "پیوستن به یک گروه" else "Join a group"
    val bandSearching get() = if (fa) "در جستجوی گروه‌های اطراف…" else "Searching for nearby groups…"
    val bandNothingFound get() = if (fa) "هنوز گروهی پیدا نشد؛ از دوستانت بخواه یکی بسازد" else "No group yet; ask a friend to create one"
    val bandDiscoverFailed get() = if (fa) "جستجو ناموفق بود؛ وای‌فای را چک کن" else "Discovery failed; check the Wi-Fi"
    val bandJoining get() = if (fa) "در حال پیوستن…" else "Joining…"
    val bandConnectFailed get() = if (fa) "اتصال به گروه ناموفق بود" else "Couldn't connect to the group"
    val bandMembers get() = if (fa) "اعضا" else "Members"
    val bandYou get() = if (fa) "شما" else "You"
    val bandHostBadge get() = if (fa) "میزبان" else "Host"
    val bandLeave get() = if (fa) "خروج از گروه" else "Leave group"
    val bandEndSession get() = if (fa) "پایان گروه" else "End group"
    val bandWaiting get() = if (fa) "منتظر نت…" else "Waiting for a note…"
    val bandBack get() = if (fa) "بازگشت" else "Back"

    // ---- ear training ------------------------------------------------------
    val earTitle get() = if (fa) "تمرین گوش" else "Ear training"
    val difficulty get() = if (fa) "سطح سختی" else "Difficulty"
    val optionsWord get() = if (fa) "گزینه" else "options"
    val playRefFirst get() = if (fa) "پخش نت مرجع (لا) قبل از هر تمرین" else "Play the reference (A) before each round"
    val scoreRound get() = if (fa) "راند" else "Round"
    val scorePoints get() = if (fa) "امتیاز" else "Score"
    val scoreStreak get() = if (fa) "زنجیره" else "Streak"
    val scoreBest get() = if (fa) "رکورد" else "Best"
    val earStartPrompt get() = if (fa) "شروع کن و گوشت را بیازما" else "Start and test your ear"
    val earListenPrompt get() = if (fa) "گوش کن و نت درست را انتخاب کن" else "Listen and pick the right note"
    val btnStartRound get() = if (fa) "شروع تمرین" else "Start"
    val btnNextRound get() = if (fa) "راند بعدی" else "Next round"
    val btnReplayNote get() = if (fa) "پخش دوباره نت" else "Replay note"
    val earHint get() = if (fa) "هر راند یک نت پخش می‌شود؛ انتخاب کن و ببین درست بود یا نه" else "Each round plays one note; guess it and see if you were right"
    val praiseList get() = if (fa)
        listOf("آفرین!", "عالی بود!", "دقیق بود!", "همینه!", "داری عالی می‌شی!")
    else
        listOf("Well done!", "Great!", "Spot on!", "That's it!", "You're on fire!")
    fun wrongAnswer(note: String) = if (fa) "نشد! جواب: $note" else "Not quite! It was $note"

    // ---- history -----------------------------------------------------------
    val historyTitle get() = if (fa) "تاریخچه کوک" else "Tuning history"
    val clearHistory get() = if (fa) "پاک کردن تاریخچه" else "Clear history"
    val chartTitle get() = if (fa) "دقت کوک در طول روزها" else "Tuning accuracy over days"
    val chartSubtitle get() = if (fa) "میزان دقت کوک شما نسبت به نت مرجع" else "Your accuracy against the reference pitch"
    val last7Days get() = if (fa) "۷ روز اخیر" else "Last 7 days"
    val legendDaily get() = if (fa) "دقت روزانه" else "Daily accuracy"
    val legendWeekAvg get() = if (fa) "میانگین هفته" else "Week average"
    val statWeekCount get() = if (fa) "کوک این هفته" else "This week"
    val statBestDay get() = if (fa) "بهترین روز" else "Best day"
    val statAvgAcc get() = if (fa) "دقت متوسط" else "Avg accuracy"
    val trendTitle get() = if (fa) "روندی کلی" else "Overall trend"
    val trendEmpty get() = if (fa) "هنوز کوکی ثبت نشده؛ اولین نت را کوک کن!" else "Nothing recorded yet; tune your first note!"
    fun trendUp(delta: String) = if (fa)
        "دقت کوک شما $delta٪ بهتر از هفته پیش بوده. عالی! ادامه بده."
    else
        "Your tuning accuracy is $delta% better than last week. Keep it up!"
    fun trendDown(delta: String) = if (fa)
        "دقت کوک $delta٪ کمتر از هفته پیش شده؛ کمی تمرین گوش کمکت می‌کند."
    else
        "Accuracy dropped $delta% versus last week; some ear training will help."
    val recentTunings get() = if (fa) "کوک‌های اخیر" else "Recent tunings"
    val nothingYet get() = if (fa) "هنوز چیزی نیست" else "Nothing yet"

    fun weekday(javaDay: java.time.DayOfWeek): String = when {
        fa -> when (javaDay) {
            java.time.DayOfWeek.SATURDAY -> "شنبه"
            java.time.DayOfWeek.SUNDAY -> "یکشنبه"
            java.time.DayOfWeek.MONDAY -> "دوشنبه"
            java.time.DayOfWeek.TUESDAY -> "سه‌شنبه"
            java.time.DayOfWeek.WEDNESDAY -> "چهارشنبه"
            java.time.DayOfWeek.THURSDAY -> "پنجشنبه"
            java.time.DayOfWeek.FRIDAY -> "جمعه"
        }
        else -> when (javaDay) {
            java.time.DayOfWeek.SATURDAY -> "Sat"
            java.time.DayOfWeek.SUNDAY -> "Sun"
            java.time.DayOfWeek.MONDAY -> "Mon"
            java.time.DayOfWeek.TUESDAY -> "Tue"
            java.time.DayOfWeek.WEDNESDAY -> "Wed"
            java.time.DayOfWeek.THURSDAY -> "Thu"
            java.time.DayOfWeek.FRIDAY -> "Fri"
        }
    }

    // ---- instruments -------------------------------------------------------
    val pickInstrument get() = if (fa) "انتخاب ساز" else "Choose instrument"
    fun tuningsOf(name: String) = if (fa) "کوک‌های $name" else "$name tunings"
    val chromaticAll get() = if (fa) "همه نت‌ها" else "All notes"
    val standardTuning get() = if (fa) "کوک استاندارد" else "Standard tuning"

    /** Localized 24-TET note name (دو/ر/… or C/D/…). */
    fun noteName(step: Int): String = if (fa)
        com.kookyar.app.core.music.MusicTheory.faName(step)
    else
        com.kookyar.app.core.music.MusicTheory.enName(step)
}

/** CompositionLocal holding the active [Strings]. */
val LocalStrings = staticCompositionLocalOf { Strings(AppLanguage.FA) }

/** Returns the [Strings] for a language (used by ViewModels / non-composable code). */
fun stringsOf(lang: AppLanguage): Strings = Strings(lang)
