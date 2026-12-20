package com.prismcalc.app.domain.engine

object MathLexer {

    // Longest-first matching ensures inverse/hyperbolic/base-2 functions match before prefixes.
    private val functionAliases: List<Pair<String, MathFunction>> = listOf(
        "sinh⁻¹" to MathFunction.ASINH,
        "cosh⁻¹" to MathFunction.ACOSH,
        "tanh⁻¹" to MathFunction.ATANH,
        "sin⁻¹" to MathFunction.ASIN,
        "cos⁻¹" to MathFunction.ACOS,
        "tan⁻¹" to MathFunction.ATAN,
        "asinh" to MathFunction.ASINH,
        "acosh" to MathFunction.ACOSH,
        "atanh" to MathFunction.ATANH,
        "asin" to MathFunction.ASIN,
        "acos" to MathFunction.ACOS,
        "atan" to MathFunction.ATAN,
        "sinh" to MathFunction.SINH,
        "cosh" to MathFunction.COSH,
        "tanh" to MathFunction.TANH,
        "sin" to MathFunction.SIN,
        "cos" to MathFunction.COS,
        "tan" to MathFunction.TAN,
        "log₂" to MathFunction.LOG2,
        "log2" to MathFunction.LOG2,
        "log" to MathFunction.LOG10,
        "ln" to MathFunction.LN,
        "abs" to MathFunction.ABS,
        "√" to MathFunction.SQRT,
        "∛" to MathFunction.CBRT
    )

    fun tokenize(expression: String): List<MathToken> {
        val rawTokens = mutableListOf<MathToken>()
        val src = expression.replace(",", "").replace(" ", "")
        var i = 0

        while (i < src.length) {
            val ch = src[i]

            when {
                ch.isDigit() || ch == '.' -> {
                    val start = i
                    var hasDot = false
                    while (i < src.length && (src[i].isDigit() || src[i] == '.')) {
                        if (src[i] == '.') {
                            if (hasDot) {
                                throw MathEvaluationException(MathErrorKind.SYNTAX, "Invalid number")
                            }
                            hasDot = true
                        }
                        i++
                    }
                    // Optional scientific exponent notation like 1.2E-4 or 3E+8
                    if (i < src.length && (src[i] == 'E' || src[i] == 'e')) {
                        val expStart = i
                        var next = i + 1
                        if (next < src.length && (src[next] == '+' || src[next] == '-' || src[next] == '−')) {
                            next++
                        }
                        if (next < src.length && src[next].isDigit()) {
                            i = next
                            while (i < src.length && src[i].isDigit()) i++
                        } else {
                            // Leave 'e' to be parsed as Euler's constant (e.g., 2e -> 2 × e)
                            i = expStart
                        }
                    }
                    val numberText = src.substring(start, i).replace('−', '-')
                    if (numberText == ".") {
                        throw MathEvaluationException(MathErrorKind.SYNTAX, "Invalid number")
                    }
                    rawTokens.add(MathToken.Number(numberText))
                }

                ch == '(' -> {
                    rawTokens.add(MathToken.LeftParen)
                    i++
                }

                ch == ')' -> {
                    rawTokens.add(MathToken.RightParen)
                    i++
                }

                ch == '+' -> {
                    rawTokens.add(MathToken.Operator(BinaryOp.ADD))
                    i++
                }

                ch == '−' || ch == '-' -> {
                    rawTokens.add(MathToken.Operator(BinaryOp.SUBTRACT))
                    i++
                }

                ch == '×' || ch == '*' || ch == '·' -> {
                    rawTokens.add(MathToken.Operator(BinaryOp.MULTIPLY))
                    i++
                }

                ch == '÷' || ch == '/' -> {
                    rawTokens.add(MathToken.Operator(BinaryOp.DIVIDE))
                    i++
                }

                ch == '^' -> {
                    rawTokens.add(MathToken.Operator(BinaryOp.POWER))
                    i++
                }

                ch == '%' -> {
                    rawTokens.add(MathToken.Postfix(PostfixOp.PERCENT))
                    i++
                }

                ch == '!' -> {
                    rawTokens.add(MathToken.Postfix(PostfixOp.FACTORIAL))
                    i++
                }

                ch == 'π' -> {
                    rawTokens.add(MathToken.Constant(MathConstant.PI))
                    i++
                }

                ch == 'φ' -> {
                    rawTokens.add(MathToken.Constant(MathConstant.PHI))
                    i++
                }

                src.startsWith("Ans", i) -> {
                    rawTokens.add(MathToken.Constant(MathConstant.ANS))
                    i += 3
                }

                src.startsWith("mod", i) -> {
                    rawTokens.add(MathToken.Operator(BinaryOp.MOD))
                    i += 3
                }

                src.startsWith("pi", i, ignoreCase = true) -> {
                    rawTokens.add(MathToken.Constant(MathConstant.PI))
                    i += 2
                }

                else -> {
                    val matchedFn = functionAliases.firstOrNull { (alias, _) ->
                        src.startsWith(alias, i)
                    }
                    if (matchedFn != null) {
                        rawTokens.add(MathToken.Function(matchedFn.second))
                        i += matchedFn.first.length
                    } else if (ch == 'e') {
                        rawTokens.add(MathToken.Constant(MathConstant.E))
                        i++
                    } else {
                        throw MathEvaluationException(
                            MathErrorKind.SYNTAX,
                            "Unexpected symbol '$ch'"
                        )
                    }
                }
            }
        }

        return insertImplicitMultiplication(rawTokens)
    }

    private fun insertImplicitMultiplication(tokens: List<MathToken>): List<MathToken> {
        if (tokens.size < 2) return tokens
        val result = ArrayList<MathToken>(tokens.size + 4)
        for (idx in tokens.indices) {
            val current = tokens[idx]
            if (idx > 0) {
                val previous = tokens[idx - 1]
                if (endsValue(previous) && startsValue(current)) {
                    result.add(MathToken.Operator(BinaryOp.MULTIPLY))
                }
            }
            result.add(current)
        }
        return result
    }

    private fun endsValue(token: MathToken): Boolean = when (token) {
        is MathToken.Number,
        is MathToken.Constant,
        is MathToken.RightParen,
        is MathToken.Postfix -> true
        else -> false
    }

    private fun startsValue(token: MathToken): Boolean = when (token) {
        is MathToken.Number,
        is MathToken.Constant,
        is MathToken.Function,
        is MathToken.LeftParen -> true
        else -> false
    }
}
