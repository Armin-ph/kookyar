package com.kookyar.app.core.about

import android.os.Build
import com.kookyar.app.BuildConfig
import java.net.URLEncoder

/**
 * همهٔ لینک‌های خارجی برنامه در یک‌جا.
 *
 * برای تغییر لینک‌ها فقط همین فایل را ویرایش کن؛ هیچ بخش دیگری از کد لازم
 * نیست عوض شود. اگر یک لینک خالی ("") بماند، اپ به‌جای باز کردن پیام
 * «به‌زودی» نشان می‌دهد.
 *
 * All external links of the app live in ONE place. Replace the URLs here -
 * a blank link shows a «به‌زودی» toast instead of opening anything.
 */
object AboutLinks {

    /** مخزن گیت‌هاب — سورس اپلیکیشن (GitHub repository / source code). */
    const val GITHUB = "https://github.com/Armin-ph/kookyar"

    /** کانال تلگرام (Telegram channel). */
    const val TELEGRAM = "https://t.me/armidev"

    /** وبسایت شخصی (Personal website). */
    const val WEBSITE = "http://armidev.ir"

    /**
     * صفحهٔ دونیتو — درگاه پرداخت ریالی (تومانی).
     * پرداخت ریالی با WebView داخل اپ باز می‌شود؛ آدرس‌های کریپتو در
     * پاپ‌آپ «ولت‌های کریپتو» داخل خود اپ نمایش داده می‌شوند.
     *
     * Donito page - the Rial (Toman) payment gateway, opened inside the
     * app via a WebView. Crypto addresses live in the in-app
     * «Crypto wallets» popup instead.
     */
    const val DONITO_PROFILE = "https://donito.me/armidev"

    /**
     * «گزارش مشکل» — فرم گزارش باگ گیت‌هاب (قالب bug_report.yml).
     *
     * [bugReportUrl] لینک را لحظهٔ لمس می‌سازد تا اطلاعات همین دستگاه
     * همراهش برود (URL-encoded):
     *  - `title`           → پیش‌پُر شدن عنوان ایسو
     *  - `body`            → متن ایسو (پارامتر رسمی گیت‌هاب؛ روی فرم‌های yml
     *                       ممکن است نادیده گرفته شود — اطلاعات اصلی از title
     *                       و فیلدهای زیر ردیف می‌شود)
     *  - `device`          → فیلد `id: device` فرم (Device Model)
     *  - `android-version` → فیلد `id: android-version` فرم (Android Version)
     *
     * Report Bug — the GitHub bug-report issue form. Per GitHub's docs
     * ("Creating an issue from a URL query"), a form field's `id` doubles
     * as a URL query parameter, which is how the device info lands in the
     * form fields; the app version rides in the title (the form has no
     * app-version field of its own).
     */
    const val BUG_REPORT_TEMPLATE_URL =
        "https://github.com/Armin-ph/kookyar/issues/new?template=bug_report.yml"

    /** لینک گزارش باگ با اطلاعات خودکار همین دستگاه (Report-bug link). */
    fun bugReportUrl(): String {
        val device = deviceModel()
        val os = "${Build.VERSION.RELEASE ?: "?"} (API ${Build.VERSION.SDK_INT})"
        val android = "Android $os"
        val appVersion = BuildConfig.VERSION_NAME
        val title = "[BUG] $device - $android - Kookyar $appVersion"
        val body = "Device: $device\nAndroid: $os\nApp version: $appVersion"
        return BUG_REPORT_TEMPLATE_URL +
                "&title=" + urlEnc(title) +
                "&body=" + urlEnc(body) +
                "&device=" + urlEnc(device) +
                "&android-version=" + urlEnc(android)
    }

    /** نام دستگاه به سبک «Xiaomi M2012K11AC» (سازنده + مدل). */
    private fun deviceModel(): String =
        listOfNotNull(Build.MANUFACTURER?.trim(), Build.MODEL?.trim())
            .joinToString(" ")
            .ifBlank { "unknown device" }

    private fun urlEnc(value: String): String = URLEncoder.encode(value, "UTF-8")

    // نکتهٔ امنیتی: توکن وب‌سرویس دونیتو عمداً داخل اپ قرار نمی‌گیرد؛
    // توکن‌های مخفی نباید در فایل APK (که قابل استخراج است) ذخیره شوند.
    // Security note: the Donito web-service token is intentionally NOT
    // embedded in the app - APK secrets can be extracted by anyone.
}
