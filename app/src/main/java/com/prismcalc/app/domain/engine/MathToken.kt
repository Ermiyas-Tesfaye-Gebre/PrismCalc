package com.prismcalc.app.domain.engine

sealed interface MathToken {
    data class Number(val raw: String) : MathToken
    data class Constant(val symbol: MathConstant) : MathToken
    data class Function(val function: MathFunction) : MathToken
    data class Operator(val op: BinaryOp) : MathToken
    data class Postfix(val op: PostfixOp) : MathToken
    data object LeftParen : MathToken
    data object RightParen : MathToken
}

enum class MathConstant(val token: String) {
    PI("π"),
    E("e"),
    PHI("φ"),
    ANS("Ans")
}

enum class MathFunction(val token: String) {
    SIN("sin"),
    COS("cos"),
    TAN("tan"),
    ASIN("sin⁻¹"),
    ACOS("cos⁻¹"),
    ATAN("tan⁻¹"),
    SINH("sinh"),
    COSH("cosh"),
    TANH("tanh"),
    ASINH("sinh⁻¹"),
    ACOSH("cosh⁻¹"),
    ATANH("tanh⁻¹"),
    LN("ln"),
    LOG10("log"),
    LOG2("log₂"),
    SQRT("√"),
    CBRT("∛"),
    ABS("abs")
}

enum class BinaryOp(val symbol: String) {
    ADD("+"),
    SUBTRACT("−"),
    MULTIPLY("×"),
    DIVIDE("÷"),
    MOD("mod"),
    POWER("^")
}

enum class PostfixOp(val symbol: String) {
    PERCENT("%"),
    FACTORIAL("!")
}

sealed interface CalculationResult {
    data class Success(
        val value: java.math.BigDecimal,
        val formatted: String,
        val plainValue: String,
        val autoClosedParens: Int = 0
    ) : CalculationResult

    data class Error(
        val kind: MathErrorKind,
        val message: String
    ) : CalculationResult

    data object Empty : CalculationResult
}

enum class MathErrorKind {
    DIVISION_BY_ZERO,
    DOMAIN,
    UNDEFINED,
    OVERFLOW,
    SYNTAX
}

class MathEvaluationException(
    val kind: MathErrorKind,
    override val message: String
) : RuntimeException(message)
