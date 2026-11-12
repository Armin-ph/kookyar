package com.kookyar.app.core.about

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

    // نکتهٔ امنیتی: توکن وب‌سرویس دونیتو عمداً داخل اپ قرار نمی‌گیرد؛
    // توکن‌های مخفی نباید در فایل APK (که قابل استخراج است) ذخیره شوند.
    // Security note: the Donito web-service token is intentionally NOT
    // embedded in the app - APK secrets can be extracted by anyone.
}
