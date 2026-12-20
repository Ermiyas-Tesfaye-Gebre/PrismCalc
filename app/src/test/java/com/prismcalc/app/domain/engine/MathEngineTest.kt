package com.prismcalc.app.domain.engine

import com.google.common.truth.Truth.assertThat
import com.prismcalc.app.domain.model.AngleUnit
import org.junit.Test

class MathEngineTest {

    private val engine = MathEngine()

    @Test
    fun `exact decimal addition avoids floating point noise`() {
        val result = engine.evaluate("0.1+0.2", AngleUnit.DEG) as CalculationResult.Success
        assertThat(result.formatted).isEqualTo("0.3")
    }

    @Test
    fun `operator precedence and right-associative exponents`() {
        val precedence = engine.evaluate("2+3×4", AngleUnit.DEG) as CalculationResult.Success
        assertThat(precedence.formatted).isEqualTo("14")

        val powerChain = engine.evaluate("2^3^2", AngleUnit.DEG) as CalculationResult.Success
        assertThat(powerChain.formatted).isEqualTo("512")

        val unaryVsPower = engine.evaluate("−2^2", AngleUnit.DEG) as CalculationResult.Success
        assertThat(unaryVsPower.formatted).isEqualTo("−4")

        val parenNegative = engine.evaluate("(−2)^2", AngleUnit.DEG) as CalculationResult.Success
        assertThat(parenNegative.formatted).isEqualTo("4")
    }

    @Test
    fun `smart percentage handles addition, subtraction, multiplication, and standalone`() {
        assertThat((engine.evaluate("200+10%", AngleUnit.DEG) as CalculationResult.Success).formatted)
            .isEqualTo("220")
        assertThat((engine.evaluate("200−10%", AngleUnit.DEG) as CalculationResult.Success).formatted)
            .isEqualTo("180")
        assertThat((engine.evaluate("200×10%", AngleUnit.DEG) as CalculationResult.Success).formatted)
            .isEqualTo("20")
        assertThat((engine.evaluate("50%", AngleUnit.DEG) as CalculationResult.Success).formatted)
            .isEqualTo("0.5")
    }

    @Test
    fun `implicit multiplication works across constants, parens, and functions`() {
        assertThat((engine.evaluate("2(3+4)", AngleUnit.DEG) as CalculationResult.Success).formatted)
            .isEqualTo("14")
        assertThat((engine.evaluate("(1+2)(3+4)", AngleUnit.DEG) as CalculationResult.Success).formatted)
            .isEqualTo("21")
        assertThat((engine.evaluate("4sin(30)", AngleUnit.DEG) as CalculationResult.Success).formatted)
            .isEqualTo("2")
        assertThat((engine.evaluate("2√(9)", AngleUnit.DEG) as CalculationResult.Success).formatted)
            .isEqualTo("6")
    }

    @Test
    fun `trig exact values in DEG, RAD, and GRAD`() {
        assertThat((engine.evaluate("sin(30)", AngleUnit.DEG) as CalculationResult.Success).formatted)
            .isEqualTo("0.5")
        assertThat((engine.evaluate("cos(90)", AngleUnit.DEG) as CalculationResult.Success).formatted)
            .isEqualTo("0")
        assertThat((engine.evaluate("tan(45)", AngleUnit.DEG) as CalculationResult.Success).formatted)
            .isEqualTo("1")
        assertThat((engine.evaluate("sin⁻¹(0.5)", AngleUnit.DEG) as CalculationResult.Success).formatted)
            .isEqualTo("30")
        assertThat((engine.evaluate("sin(100)", AngleUnit.GRAD) as CalculationResult.Success).formatted)
            .isEqualTo("1")
        assertThat((engine.evaluate("sin(π÷2)", AngleUnit.RAD) as CalculationResult.Success).formatted)
            .isEqualTo("1")
    }

    @Test
    fun `logarithms, roots, factorial, and Ans substitution`() {
        assertThat((engine.evaluate("log(1000)", AngleUnit.DEG) as CalculationResult.Success).formatted)
            .isEqualTo("3")
        assertThat((engine.evaluate("log₂(32)", AngleUnit.DEG) as CalculationResult.Success).formatted)
            .isEqualTo("5")
        assertThat((engine.evaluate("ln(e)", AngleUnit.DEG) as CalculationResult.Success).formatted)
            .isEqualTo("1")
        assertThat((engine.evaluate("5!", AngleUnit.DEG) as CalculationResult.Success).formatted)
            .isEqualTo("120")
        assertThat((engine.evaluate("∛(27)", AngleUnit.DEG) as CalculationResult.Success).formatted)
            .isEqualTo("3")
        assertThat((engine.evaluate("2×Ans", AngleUnit.DEG, lastAnswer = "21") as CalculationResult.Success).formatted)
            .isEqualTo("42")
    }

    @Test
    fun `auto closes trailing parentheses and reports count`() {
        val result = engine.evaluate("sin(30", AngleUnit.DEG) as CalculationResult.Success
        assertThat(result.formatted).isEqualTo("0.5")
        assertThat(result.autoClosedParens).isEqualTo(1)
    }

    @Test
    fun `typed errors for division by zero, undefined tan, domain, and overflow`() {
        val divZero = engine.evaluate("8÷0", AngleUnit.DEG) as CalculationResult.Error
        assertThat(divZero.kind).isEqualTo(MathErrorKind.DIVISION_BY_ZERO)

        val tan90 = engine.evaluate("tan(90)", AngleUnit.DEG) as CalculationResult.Error
        assertThat(tan90.kind).isEqualTo(MathErrorKind.UNDEFINED)

        val sqrtNeg = engine.evaluate("√(−4)", AngleUnit.DEG) as CalculationResult.Error
        assertThat(sqrtNeg.kind).isEqualTo(MathErrorKind.DOMAIN)

        val hugeFact = engine.evaluate("171!", AngleUnit.DEG) as CalculationResult.Error
        assertThat(hugeFact.kind).isEqualTo(MathErrorKind.OVERFLOW)
    }

    @Test
    fun `scientific superscript normalizes back to parser-safe expression`() {
        val normalized = NumberFormatter.normalizeForEditor("1.2×10⁻⁸")
        assertThat(normalized).isEqualTo("1.2×10^(−8)")
        val reEval = engine.evaluate(normalized, AngleUnit.DEG) as CalculationResult.Success
        assertThat(reEval.plainValue.toBigDecimal().compareTo("0.000000012".toBigDecimal())).isEqualTo(0)
    }
}
