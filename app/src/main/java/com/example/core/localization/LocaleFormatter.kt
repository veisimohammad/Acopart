package com.example.core.localization

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Monetary values are stored and calculated as integer Rial internally.
 * WooCommerce Store API prices arrive in Toman; conversion is performed at the API boundary.
 * Customer-facing prices are displayed in Toman.
 */
object LocaleFormatter {
    const val CURRENCY_CODE = "IRT"
    const val CURRENCY_FA = "تومان"
    const val CURRENCY_EN = "Toman"

    private val latinGroupingFormat = DecimalFormat("#,###", DecimalFormatSymbols(Locale.US))

    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when {
                ch in '0'..'9' -> sb.append(persianDigits[ch - '0'])
                ch == ',' -> sb.append('٬')
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toLatinDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when {
                ch in '۰'..'۹' -> sb.append(('0' + (ch - '۰')))
                ch in '٠'..'٩' -> sb.append(('0' + (ch - '٠')))
                ch == '٬' -> sb.append(',')
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatNumber(value: Long, language: AppLanguage): String {
        val grouped = latinGroupingFormat.format(value)
        return if (language == AppLanguage.PERSIAN) toPersianDigits(grouped) else grouped
    }

    fun formatInt(value: Int, language: AppLanguage): String {
        val raw = value.toString()
        return if (language == AppLanguage.PERSIAN) toPersianDigits(raw) else raw
    }

    fun formatPriceRial(priceRial: Long?, language: AppLanguage): String {
        if (priceRial == null) {
            return if (language == AppLanguage.PERSIAN) "استعلام قیمت" else "Price Inquiry"
        }
        val num = formatNumber(priceRial / 10L, language)
        return if (language == AppLanguage.PERSIAN) "$num $CURRENCY_FA" else "$num $CURRENCY_EN"
    }

    fun formatDiscountRial(discountRial: Long, language: AppLanguage): String {
        val num = formatNumber(discountRial.coerceAtLeast(0L) / 10L, language)
        return if (language == AppLanguage.PERSIAN) "-$num $CURRENCY_FA" else "-$num $CURRENCY_EN"
    }

    fun formatDate(epochMillis: Long, language: AppLanguage): String {
        val cal = Calendar.getInstance().apply { timeInMillis = epochMillis }
        return if (language == AppLanguage.PERSIAN) {
            val (jy, jm, jd) = gregorianToJalali(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
            val hour = cal.get(Calendar.HOUR_OF_DAY).toString().padStart(2, '0')
            val minute = cal.get(Calendar.MINUTE).toString().padStart(2, '0')
            val monthName = persianMonthName(jm)
            toPersianDigits("$jd $monthName $jy — $hour:$minute")
        } else {
            val fmt = SimpleDateFormat("dd MMM yyyy — HH:mm", Locale.US)
            fmt.format(Date(epochMillis))
        }
    }

    private fun persianMonthName(month: Int): String = when (month) {
        1 -> "فروردین"
        2 -> "اردیبهشت"
        3 -> "خرداد"
        4 -> "تیر"
        5 -> "مرداد"
        6 -> "شهریور"
        7 -> "مهر"
        8 -> "آبان"
        9 -> "آذر"
        10 -> "دی"
        11 -> "بهمن"
        12 -> "اسفند"
        else -> ""
    }

    /**
     * Converts a Gregorian date to Solar Hijri (Jalali) calendar without external dependencies.
     */
    fun gregorianToJalali(gyInput: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
        val gDaysInMonth = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy = if (gm > 2) gyInput + 1 else gyInput
        var days = 355666 + (365 * gyInput) + ((gy + 3) / 4) - ((gy + 99) / 100) +
            ((gy + 399) / 400) + gd + gDaysInMonth[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return Triple(jy, jm, jd)
    }

    fun normalizeForSearch(input: String): String {
        return toLatinDigits(input)
            .lowercase(Locale.ROOT)
            .replace('ي', 'ی')
            .replace('ك', 'ک')
            .replace('\u200c', ' ')
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
