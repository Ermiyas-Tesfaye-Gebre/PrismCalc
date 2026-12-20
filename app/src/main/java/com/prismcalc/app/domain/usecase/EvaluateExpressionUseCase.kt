package com.prismcalc.app.domain.usecase

import com.prismcalc.app.domain.engine.CalculationResult
import com.prismcalc.app.domain.engine.MathEngine
import com.prismcalc.app.domain.model.AngleUnit
import com.prismcalc.app.domain.model.UserPreferences
import javax.inject.Inject

class EvaluateExpressionUseCase @Inject constructor(
    private val mathEngine: MathEngine
) {
    operator fun invoke(
        expression: String,
        angleUnit: AngleUnit,
        lastAnswer: String,
        decimalPrecision: Int = UserPreferences.PRECISION_AUTO,
        useGroupingSeparator: Boolean = true,
        useScientificSuperscript: Boolean = true
    ): CalculationResult = mathEngine.evaluate(
        expression = expression,
        angleUnit = angleUnit,
        lastAnswer = lastAnswer,
        decimalPrecision = decimalPrecision,
        useGroupingSeparator = useGroupingSeparator,
        useScientificSuperscript = useScientificSuperscript
    )

    fun countUnclosedParens(expression: String): Int = mathEngine.countUnclosedParens(expression)
}
