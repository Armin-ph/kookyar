package com.kookyar.app.utils

import com.kookyar.app.core.i18n.AppLanguage
import java.util.Locale

/**
 * Digit helpers for the localized UI.
 *
 * IMPORTANT: Only [faDigits] / [arabicIndicDigits] live inside this object.
 * The `toFa()` extensions MUST be declared at file top level (see below) — if
 * they are declared inside `object Fa` they become "member extensions", which
 * cannot be imported or called outside the object (that was the source of the
 * "Unresolved reference 'toFa'" errors).
 */
object Fa {
    private val digits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    private val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    private fun convert(s: String, target: CharArray): String {
        val sb = StringBuilder(s.length)
        for (c in s) {
            sb.append(if (c in '0'..'9') target[c - '0'] else c)
        }
        return sb.toString()
    }

    /** Converts every Latin digit in [s] to its Persian equivalent (۰-۹). */
    fun faDigits(s: String): String = convert(s, digits)

    /** Converts every Latin digit in [s] to its Arabic-Indic equivalent (٠-٩). */
    fun arabicIndicDigits(s: String): String = convert(s, arabicDigits)
}

/* ------------------------------------------------------------------ */
/* Top-level Persian-digit extensions — importable everywhere via:     */
/*   import com.kookyar.app.utils.toFa                                 */
/* ------------------------------------------------------------------ */

fun Int.toFa(): String = Fa.faDigits(toString())

fun Long.toFa(): String = Fa.faDigits(toString())

fun Double.toFa(decimals: Int = 1): String = Fa.faDigits(String.format(Locale.US, "%.${decimals}f", this))

fun Float.toFa(decimals: Int = 1): String = toDouble().toFa(decimals)

/* ------------------------------------------------------------------ */
/* Language-aware helpers — digits follow the UI language:             */
/*   FA  → Persian digits ۰-۹ with the «٫» decimal separator           */
/*   AR  → Arabic-Indic digits ٠-٩ with the «٫» decimal separator      */
/*   others → Latin digits; decimal separator per locale (, or .)      */
/* Import via: import com.kookyar.app.utils.toNum                      */
/* ------------------------------------------------------------------ */

fun Int.toNum(lang: AppLanguage): String = toString().toNum(lang)

fun Long.toNum(lang: AppLanguage): String = toString().toNum(lang)

fun Double.toNum(lang: AppLanguage, decimals: Int = 1): String {
    // Always format with a dot first, then apply the language's decimal
    // separator and digits, so the result never depends on the device locale.
    val raw = String.format(Locale.US, "%.${decimals}f", this)
    return raw.replace('.', lang.decimalSeparator).toNum(lang)
}

fun Float.toNum(lang: AppLanguage, decimals: Int = 1): String = toDouble().toNum(lang, decimals)

fun String.toNum(lang: AppLanguage): String = when {
    lang.usesPersianDigits -> Fa.faDigits(this)
    lang.usesArabicIndicDigits -> Fa.arabicIndicDigits(this)
    else -> this
}
