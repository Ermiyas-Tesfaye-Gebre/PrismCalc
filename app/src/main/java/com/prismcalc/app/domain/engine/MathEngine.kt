package com.prismcalc.app.domain.engine

import com.prismcalc.app.domain.model.AngleUnit
import com.prismcalc.app.domain.model.UserPreferences
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.acosh
import kotlin.math.asin
import kotlin.math.asinh
import kotlin.math.atan
import kotlin.math.atanh
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

class MathEngine {

    fun evaluate(
        expression: String,
        angleUnit: AngleUnit,
        lastAnswer: String = "",
        decimalPrecision: Int = UserPreferences.PRECISION_AUTO,
        useGroupingSeparator: Boolean = true,
        useScientificSuperscript: Boolean = true
    ): CalculationResult {
        val trimmed = expression.trim()
        if (trimmed.isEmpty()) return CalculationResult.Empty

        return try {
            val tokens = MathLexer.tokenize(trimmed)
            if (tokens.isEmpty()) return CalculationResult.Empty

            val ansValue = lastAnswer.replace(",", "").toBigDecimalOrNull() ?: BigDecimal.ZERO
            val parser = Parser(tokens, angleUnit, ansValue)
            val rawValue = parser.parseExpression()

            if (!parser.isAtEnd()) {
                throw MathEvaluationException(MathErrorKind.SYNTAX, "Invalid expression")
            }

            val cleaned = cleanResult(rawValue)
            val plain = NumberFormatter.toPlainNormalized(cleaned)
            val formatted = NumberFormatter.format(
                value = cleaned,
                decimalPrecision = decimalPrecision,
                useGrouping = useGroupingSeparator,
                useSuperscript = useScientificSuperscript
            )
            CalculationResult.Success(
                value = cleaned,
                formatted = formatted,
                plainValue = plain,
                autoClosedParens = parser.autoClosedParens
            )
        } catch (e: MathEvaluationException) {
            CalculationResult.Error(e.kind, e.message)
        } catch (_: ArithmeticException) {
            CalculationResult.Error(MathErrorKind.OVERFLOW, "Value out of range")
        } catch (_: NumberFormatException) {
            CalculationResult.Error(MathErrorKind.SYNTAX, "Invalid number")
        }
    }

    fun countUnclosedParens(expression: String): Int {
        var balance = 0
        for (ch in expression) {
            when (ch) {
                '(' -> balance++
                ')' -> if (balance > 0) balance--
            }
        }
        return balance
    }

    private fun cleanResult(value: BigDecimal): BigDecimal {
        if (value.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO
        val stripped = value.stripTrailingZeros()
        // Guard against extreme scale growth beyond decimal128 precision
        val normalized = if (stripped.precision() > 16) {
            stripped.round(DISPLAY_SNAP_CONTEXT).stripTrailingZeros()
        } else {
            stripped
        }
        return if (normalized.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else normalized
    }

    private data class EvalValue(
        val value: BigDecimal,
        val wasPercentTerm: Boolean = false
    )

    private class Parser(
        private val tokens: List<MathToken>,
        private val angleUnit: AngleUnit,
        private val ansValue: BigDecimal
    ) {
        private var pos = 0
        var autoClosedParens = 0
            private set

        fun isAtEnd(): Boolean = pos >= tokens.size

        private fun peek(): MathToken? = tokens.getOrNull(pos)

        private fun advance(): MathToken = tokens[pos++]

        fun parseExpression(): BigDecimal = parseAdditive()

        private fun parseAdditive(): BigDecimal {
            var left = parseMultiplicative()
            while (true) {
                val op = (peek() as? MathToken.Operator)?.op
                if (op != BinaryOp.ADD && op != BinaryOp.SUBTRACT) break
                advance()
                val rightEval = parseMultiplicativeWithPercentFlag()
                val rhs = if (rightEval.wasPercentTerm) {
                    // Calculator smart percentage: 200 + 10% = 220, 200 - 10% = 180
                    left.multiply(rightEval.value, MC)
                } else {
                    rightEval.value
                }
                left = if (op == BinaryOp.ADD) {
                    left.add(rhs, MC)
                } else {
                    left.subtract(rhs, MC)
                }
            }
            return left
        }

        private fun parseMultiplicative(): BigDecimal = parseMultiplicativeWithPercentFlag().value

        private fun parseMultiplicativeWithPercentFlag(): EvalValue {
            var left = parseUnaryWithPercentFlag()
            var hasMoreOps = false
            while (true) {
                val op = (peek() as? MathToken.Operator)?.op
                if (op != BinaryOp.MULTIPLY && op != BinaryOp.DIVIDE && op != BinaryOp.MOD) break
                hasMoreOps = true
                advance()
                val right = parseUnaryWithPercentFlag().value
                left = EvalValue(
                    value = when (op) {
                        BinaryOp.MULTIPLY -> left.value.multiply(right, MC)
                        BinaryOp.DIVIDE -> {
                            if (right.compareTo(BigDecimal.ZERO) == 0) {
                                throw MathEvaluationException(
                                    MathErrorKind.DIVISION_BY_ZERO,
                                    "Cannot divide by zero"
                                )
                            }
                            left.value.divide(right, MC)
                        }
                        BinaryOp.MOD -> {
                            if (right.compareTo(BigDecimal.ZERO) == 0) {
                                throw MathEvaluationException(
                                    MathErrorKind.DIVISION_BY_ZERO,
                                    "Cannot divide by zero"
                                )
                            }
                            left.value.remainder(right, MC)
                        }
                        else -> error("Unreachable")
                    },
                    wasPercentTerm = false
                )
            }
            return if (hasMoreOps) left.copy(wasPercentTerm = false) else left
        }

        private fun parseUnaryWithPercentFlag(): EvalValue {
            val op = (peek() as? MathToken.Operator)?.op
            if (op == BinaryOp.ADD) {
                advance()
                return parseUnaryWithPercentFlag()
            }
            if (op == BinaryOp.SUBTRACT) {
                advance()
                val inner = parseUnaryWithPercentFlag()
                return EvalValue(inner.value.negate(), wasPercentTerm = false)
            }
            return parsePowerWithPercentFlag()
        }

        private fun parsePowerWithPercentFlag(): EvalValue {
            val base = parsePostfixWithPercentFlag()
            val next = (peek() as? MathToken.Operator)?.op
            if (next == BinaryOp.POWER) {
                advance()
                val exponent = parseUnaryWithPercentFlag().value
                return EvalValue(evaluatePower(base.value, exponent), wasPercentTerm = false)
            }
            return base
        }

        private fun parsePostfixWithPercentFlag(): EvalValue {
            var current = parsePrimary()
            var isSinglePercent = false
            while (true) {
                val postfix = (peek() as? MathToken.Postfix)?.op ?: break
                advance()
                when (postfix) {
                    PostfixOp.PERCENT -> {
                        current = current.divide(ONE_HUNDRED, MC)
                        isSinglePercent = true
                    }
                    PostfixOp.FACTORIAL -> {
                        current = evaluateFactorial(current)
                        isSinglePercent = false
                    }
                }
            }
            return EvalValue(current, wasPercentTerm = isSinglePercent)
        }

        private fun parsePrimary(): BigDecimal {
            val token = peek()
                ?: throw MathEvaluationException(MathErrorKind.SYNTAX, "Incomplete expression")

            return when (token) {
                is MathToken.Number -> {
                    advance()
                    token.raw.toBigDecimalOrNull()
                        ?: throw MathEvaluationException(MathErrorKind.SYNTAX, "Invalid number")
                }

                is MathToken.Constant -> {
                    advance()
                    when (token.symbol) {
                        MathConstant.PI -> PI_DECIMAL
                        MathConstant.E -> E_DECIMAL
                        MathConstant.PHI -> PHI_DECIMAL
                        MathConstant.ANS -> ansValue
                    }
                }

                is MathToken.LeftParen -> {
                    advance()
                    val inner = parseExpression()
                    if (peek() is MathToken.RightParen) {
                        advance()
                    } else {
                        autoClosedParens++
                    }
                    inner
                }

                is MathToken.Function -> {
                    advance()
                    val arg = if (peek() is MathToken.LeftParen) {
                        advance()
                        val inside = parseExpression()
                        if (peek() is MathToken.RightParen) {
                            advance()
                        } else {
                            autoClosedParens++
                        }
                        inside
                    } else {
                        // Allow shorthand like √9 or sin30 gracefully
                        parsePowerWithPercentFlag().value
                    }
                    evaluateFunction(token.function, arg)
                }

                else -> throw MathEvaluationException(MathErrorKind.SYNTAX, "Invalid expression")
            }
        }

        private fun evaluatePower(base: BigDecimal, exponent: BigDecimal): BigDecimal {
            if (exponent.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ONE
            if (base.compareTo(BigDecimal.ZERO) == 0) {
                if (exponent.signum() < 0) {
                    throw MathEvaluationException(
                        MathErrorKind.DIVISION_BY_ZERO,
                        "Cannot divide by zero"
                    )
                }
                return BigDecimal.ZERO
            }
            if (base.compareTo(BigDecimal.ONE) == 0) return BigDecimal.ONE

            // Exact BigDecimal power for modest integer exponents
            if (isExactInteger(exponent)) {
                val intExp = exponent.toIntOrNullSafe()
                if (intExp != null && abs(intExp) <= 500) {
                    val estLog = abs(intExp) * log10(abs(base.toDouble()).coerceAtLeast(1e-300))
                    if (estLog < 300.0 && base.abs().compareTo(BigDecimal.ONE) >= 0) {
                        return if (intExp >= 0) {
                            base.pow(intExp, MC)
                        } else {
                            BigDecimal.ONE.divide(base.pow(-intExp, MC), MC)
                        }
                    }
                    if (base.abs().compareTo(BigDecimal.ONE) < 0) {
                        val invLog = abs(intExp) * abs(log10(abs(base.toDouble()).coerceAtLeast(1e-300)))
                        if (invLog < 300.0) {
                            return if (intExp >= 0) {
                                base.pow(intExp, MC)
                            } else {
                                BigDecimal.ONE.divide(base.pow(-intExp, MC), MC)
                            }
                        }
                    }
                }
            }

            val b = base.toDouble()
            val e = exponent.toDouble()
            if (b < 0.0 && !isExactInteger(exponent)) {
                throw MathEvaluationException(MathErrorKind.DOMAIN, "Out of domain")
            }
            val res = b.pow(e)
            return doubleToBigDecimal(res)
        }

        private fun evaluateFactorial(value: BigDecimal): BigDecimal {
            if (!isExactInteger(value) || value.signum() < 0) {
                throw MathEvaluationException(MathErrorKind.DOMAIN, "Factorial requires non-negative integer")
            }
            val n = value.toIntOrNullSafe()
                ?: throw MathEvaluationException(MathErrorKind.OVERFLOW, "Value too large")
            if (n > 170) {
                throw MathEvaluationException(MathErrorKind.OVERFLOW, "Value too large")
            }
            var acc = BigDecimal.ONE
            for (k in 2..n) {
                acc = acc.multiply(BigDecimal.valueOf(k.toLong()), MC)
            }
            return acc
        }

        private fun evaluateFunction(fn: MathFunction, arg: BigDecimal): BigDecimal {
            val d = arg.toDouble()
            return when (fn) {
                MathFunction.SIN -> evalSin(d)
                MathFunction.COS -> evalCos(d)
                MathFunction.TAN -> evalTan(d)

                MathFunction.ASIN -> {
                    if (d < -1.0 || d > 1.0) throw domainError()
                    fromRadians(asin(d))
                }

                MathFunction.ACOS -> {
                    if (d < -1.0 || d > 1.0) throw domainError()
                    fromRadians(acos(d))
                }

                MathFunction.ATAN -> fromRadians(atan(d))

                MathFunction.SINH -> doubleToBigDecimal(sinh(d))
                MathFunction.COSH -> doubleToBigDecimal(cosh(d))
                MathFunction.TANH -> doubleToBigDecimal(tanh(d))

                MathFunction.ASINH -> doubleToBigDecimal(asinh(d))
                MathFunction.ACOSH -> {
                    if (d < 1.0) throw domainError()
                    doubleToBigDecimal(acosh(d))
                }
                MathFunction.ATANH -> {
                    if (d <= -1.0 || d >= 1.0) throw domainError()
                    doubleToBigDecimal(atanh(d))
                }

                MathFunction.LN -> {
                    if (d <= 0.0) throw domainError()
                    doubleToBigDecimal(ln(d), snapNearInteger = true)
                }

                MathFunction.LOG10 -> {
                    if (d <= 0.0) throw domainError()
                    doubleToBigDecimal(log10(d), snapNearInteger = true)
                }

                MathFunction.LOG2 -> {
                    if (d <= 0.0) throw domainError()
                    doubleToBigDecimal(log2(d), snapNearInteger = true)
                }

                MathFunction.SQRT -> {
                    if (arg.signum() < 0) throw domainError()
                    val doubleRoot = sqrt(d)
                    val snapped = doubleToBigDecimal(doubleRoot, snapNearInteger = true)
                    // Prefer exact square root when argument is a perfect integer square
                    if (isExactInteger(snapped) && snapped.multiply(snapped, MC).compareTo(arg) == 0) {
                        snapped
                    } else {
                        doubleToBigDecimal(doubleRoot)
                    }
                }

                MathFunction.CBRT -> doubleToBigDecimal(cbrt(d), snapNearInteger = true)
                MathFunction.ABS -> arg.abs()
            }
        }

        private fun evalSin(value: Double): BigDecimal {
            val normalizedDeg = normalizeToDegreesOrNull(value)
            if (normalizedDeg != null) {
                when {
                    isClose(normalizedDeg, 0.0) || isClose(normalizedDeg, 180.0) || isClose(normalizedDeg, 360.0) -> return BigDecimal.ZERO
                    isClose(normalizedDeg, 90.0) -> return BigDecimal.ONE
                    isClose(normalizedDeg, 270.0) -> return BigDecimal.ONE.negate()
                    isClose(normalizedDeg, 30.0) || isClose(normalizedDeg, 150.0) -> return HALF
                    isClose(normalizedDeg, 210.0) || isClose(normalizedDeg, 330.0) -> return HALF.negate()
                }
            }
            return doubleToBigDecimal(sin(toRadians(value)), snapZeroThreshold = 1e-14)
        }

        private fun evalCos(value: Double): BigDecimal {
            val normalizedDeg = normalizeToDegreesOrNull(value)
            if (normalizedDeg != null) {
                when {
                    isClose(normalizedDeg, 0.0) || isClose(normalizedDeg, 360.0) -> return BigDecimal.ONE
                    isClose(normalizedDeg, 180.0) -> return BigDecimal.ONE.negate()
                    isClose(normalizedDeg, 90.0) || isClose(normalizedDeg, 270.0) -> return BigDecimal.ZERO
                    isClose(normalizedDeg, 60.0) || isClose(normalizedDeg, 300.0) -> return HALF
                    isClose(normalizedDeg, 120.0) || isClose(normalizedDeg, 240.0) -> return HALF.negate()
                }
            }
            return doubleToBigDecimal(cos(toRadians(value)), snapZeroThreshold = 1e-14)
        }

        private fun evalTan(value: Double): BigDecimal {
            val normalizedDeg = normalizeToDegreesOrNull(value)
            if (normalizedDeg != null) {
                when {
                    isClose(normalizedDeg, 90.0) || isClose(normalizedDeg, 270.0) -> {
                        throw MathEvaluationException(MathErrorKind.UNDEFINED, "Undefined")
                    }
                    isClose(normalizedDeg, 0.0) || isClose(normalizedDeg, 180.0) || isClose(normalizedDeg, 360.0) -> return BigDecimal.ZERO
                    isClose(normalizedDeg, 45.0) || isClose(normalizedDeg, 225.0) -> return BigDecimal.ONE
                    isClose(normalizedDeg, 135.0) || isClose(normalizedDeg, 315.0) -> return BigDecimal.ONE.negate()
                }
            } else {
                // Radians asymptote check (odd multiples of pi/2)
                val halfPiRatio = value / (PI / 2.0)
                val nearestOdd = round(halfPiRatio)
                if (abs(nearestOdd % 2.0) == 1.0 && abs(halfPiRatio - nearestOdd) < 1e-12) {
                    throw MathEvaluationException(MathErrorKind.UNDEFINED, "Undefined")
                }
            }
            return doubleToBigDecimal(tan(toRadians(value)), snapZeroThreshold = 1e-14)
        }

        private fun normalizeToDegreesOrNull(value: Double): Double? {
            if (!value.isFinite()) return null
            val deg = when (angleUnit) {
                AngleUnit.DEG -> value
                AngleUnit.GRAD -> value * 0.9
                AngleUnit.RAD -> return null
            }
            var mod = deg % 360.0
            if (mod < 0.0) mod += 360.0
            return mod
        }

        private fun toRadians(value: Double): Double = when (angleUnit) {
            AngleUnit.DEG -> value * PI / 180.0
            AngleUnit.RAD -> value
            AngleUnit.GRAD -> value * PI / 200.0
        }

        private fun fromRadians(radians: Double): BigDecimal {
            val raw = when (angleUnit) {
                AngleUnit.DEG -> radians * 180.0 / PI
                AngleUnit.RAD -> radians
                AngleUnit.GRAD -> radians * 200.0 / PI
            }
            return doubleToBigDecimal(raw, snapNearInteger = angleUnit != AngleUnit.RAD)
        }

        private fun doubleToBigDecimal(
            value: Double,
            snapZeroThreshold: Double = 0.0,
            snapNearInteger: Boolean = false
        ): BigDecimal {
            if (value.isNaN()) throw domainError()
            if (value.isInfinite()) {
                throw MathEvaluationException(MathErrorKind.OVERFLOW, "Value too large")
            }
            if (snapZeroThreshold > 0.0 && abs(value) < snapZeroThreshold) return BigDecimal.ZERO
            if (snapNearInteger) {
                val rounded = round(value)
                if (abs(value - rounded) < 1e-12) {
                    return BigDecimal.valueOf(rounded).stripTrailingZeros()
                }
            }
            return BigDecimal.valueOf(value).round(DOUBLE_RESULT_CONTEXT).stripTrailingZeros()
        }

        private fun isClose(a: Double, b: Double): Boolean = abs(a - b) < 1e-11

        private fun isExactInteger(value: BigDecimal): Boolean {
            return value.stripTrailingZeros().scale() <= 0
        }

        private fun BigDecimal.toIntOrNullSafe(): Int? = try {
            this.intValueExact()
        } catch (_: ArithmeticException) {
            null
        }

        private fun domainError() = MathEvaluationException(MathErrorKind.DOMAIN, "Out of domain")
    }

    companion object {
        private val MC = MathContext(34, RoundingMode.HALF_EVEN)
        private val DOUBLE_RESULT_CONTEXT = MathContext(15, RoundingMode.HALF_EVEN)
        private val DISPLAY_SNAP_CONTEXT = MathContext(15, RoundingMode.HALF_EVEN)

        private val ONE_HUNDRED = BigDecimal("100")
        private val HALF = BigDecimal("0.5")
        private val PI_DECIMAL = BigDecimal("3.141592653589793238462643383279503")
        private val E_DECIMAL = BigDecimal("2.718281828459045235360287471352662")
        private val PHI_DECIMAL = BigDecimal("1.618033988749894848204586834365638")
    }
}
