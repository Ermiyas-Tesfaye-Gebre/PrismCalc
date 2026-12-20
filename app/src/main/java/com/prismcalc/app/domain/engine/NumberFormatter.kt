package com.prismcalc.app.domain.engine

import com.prismcalc.app.domain.model.UserPreferences
import java.math.BigDecimal
import java.math.RoundingMode

object NumberFormatter {

    private val SUPERSCRIPT_MAP = mapOf(
        '-' to '⁻',
        '+' to '⁺',
        '0' to '⁰',
        '1' to '¹',
        '2' to '²',
        '3' to '³',
        '4' to '⁴',
        '5' to '⁵',
        '6' to '⁶',
        '7' to '⁷',
        '8' to '⁸',
        '9' to '⁹'
    )

    private val SUPERSCRIPT_TO_ASCII = SUPERSCRIPT_MAP.entries.associate { (k, v) -> v to k }

    /**
     * Converts formatted scientific superscripts like "1.2×10⁻⁸" into parser-ready "1.2×10^(−8)".
     */
    fun normalizeForEditor(formatted: String): String {
        val noCommas = formatted.replace(",", "")
        val regex = Regex("×10([⁻⁺⁰¹²³⁴⁵⁶⁷⁸⁹]+)")
        return regex.replace(noCommas) { match ->
            val rawExp = match.groupValues[1].map { SUPERSCRIPT_TO_ASCII[it] ?: it }.joinToString("")
            val prettyExp = rawExp.replace('-', '−')
            "×10^($prettyExp)"
        }
    }

    fun toPlainNormalized(value: BigDecimal): String {
        if (value.compareTo(BigDecimal.ZERO) == 0) return "0"
        val stripped = value.stripTrailingZeros()
        val absVal = stripped.abs()
        return if (absVal >= SCIENTIFIC_UPPER || absVal < SCIENTIFIC_LOWER) {
            stripped.toString()
        } else {
            stripped.toPlainString()
        }
    }

    fun format(
        value: BigDecimal,
        decimalPrecision: Int = UserPreferences.PRECISION_AUTO,
        useGrouping: Boolean = true,
        useSuperscript: Boolean = true
    ): String {
        if (value.compareTo(BigDecimal.ZERO) == 0) return "0"

        val adjusted = if (decimalPrecision >= 0) {
            value.setScale(decimalPrecision, RoundingMode.HALF_UP)
        } else {
            value.stripTrailingZeros()
        }

        val absVal = adjusted.abs()
        val needsScientific = absVal >= SCIENTIFIC_UPPER ||
            (absVal.compareTo(BigDecimal.ZERO) > 0 && absVal < SCIENTIFIC_LOWER)

        if (needsScientific) {
            return formatScientific(value.stripTrailingZeros(), decimalPrecision, useSuperscript)
        }

        val plain = if (decimalPrecision >= 0) {
            adjusted.toPlainString()
        } else {
            adjusted.stripTrailingZeros().toPlainString()
        }

        return applyGrouping(plain, useGrouping)
    }

    fun formatExpressionForDisplay(expression: String, useGrouping: Boolean): String {
        if (!useGrouping || expression.isEmpty()) return expression
        val sb = StringBuilder(expression.length + 8)
        var i = 0
        while (i < expression.length) {
            val ch = expression[i]
            if (ch.isDigit()) {
                val start = i
                while (i < expression.length && expression[i].isDigit()) i++
                val isAfterDecimal = start > 0 && expression[start - 1] == '.'
                val isInExponent = start > 0 && (
                    expression[start - 1] == 'E' ||
                        ((expression[start - 1] == '-' || expression[start - 1] == '+' || expression[start - 1] == '−') &&
                            start > 1 && expression[start - 2] == 'E')
                    )
                val digits = expression.substring(start, i)
                if (!isAfterDecimal && !isInExponent && digits.length > 3) {
                    sb.append(groupIntegerDigits(digits))
                } else {
                    sb.append(digits)
                }
            } else {
                sb.append(ch)
                i++
            }
        }
        return sb.toString()
    }

    private fun formatScientific(
        value: BigDecimal,
        decimalPrecision: Int,
        useSuperscript: Boolean
    ): String {
        val isNegative = value.signum() < 0
        val absVal = value.abs()
        val exponent = absVal.precision() - absVal.scale() - 1
        val mantissaRaw = absVal.movePointLeft(exponent)
        val mantissaRounded = if (decimalPrecision >= 0) {
            mantissaRaw.setScale(decimalPrecision, RoundingMode.HALF_UP)
        } else {
            mantissaRaw.setScale(minOf(8, maxOf(0, mantissaRaw.stripTrailingZeros().scale())), RoundingMode.HALF_UP)
                .stripTrailingZeros()
        }

        val signPrefix = if (isNegative) "−" else ""
        val mantissaText = mantissaRounded.toPlainString()

        return if (useSuperscript) {
            val expSuperscript = exponent.toString().map { SUPERSCRIPT_MAP[it] ?: it }.joinToString("")
            "${signPrefix}${mantissaText}×10${expSuperscript}"
        } else {
            val expSign = if (exponent >= 0) "+" else ""
            "${signPrefix}${mantissaText}E${expSign}${exponent}"
        }
    }

    private fun applyGrouping(plain: String, useGrouping: Boolean): String {
        val isNegative = plain.startsWith("-")
        val unsigned = if (isNegative) plain.substring(1) else plain
        val parts = unsigned.split('.')
        val integerPart = if (useGrouping) groupIntegerDigits(parts[0]) else parts[0]
        val fractionalPart = parts.getOrNull(1)
        val sign = if (isNegative) "−" else ""
        return if (fractionalPart != null) {
            "$sign$integerPart.$fractionalPart"
        } else {
            "$sign$integerPart"
        }
    }

    private fun groupIntegerDigits(digits: String): String {
        if (digits.length <= 3) return digits
        val sb = StringBuilder(digits.length + digits.length / 3)
        val len = digits.length
        for (i in digits.indices) {
            sb.append(digits[i])
            val remaining = len - i - 1
            if (remaining > 0 && remaining % 3 == 0) {
                sb.append(',')
            }
        }
        return sb.toString()
    }

    private val SCIENTIFIC_UPPER = BigDecimal("1E12")
    private val SCIENTIFIC_LOWER = BigDecimal("1E-9")
}
