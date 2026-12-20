package com.prismcalc.app.domain.model

enum class CalculatorMode(val displayName: String) {
    SIMPLE("Simple"),
    SCIENTIFIC("Scientific");

    fun toggled(): CalculatorMode = if (this == SIMPLE) SCIENTIFIC else SIMPLE
}
