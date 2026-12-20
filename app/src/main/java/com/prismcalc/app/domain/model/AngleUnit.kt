package com.prismcalc.app.domain.model

enum class AngleUnit(val shortLabel: String, val fullName: String) {
    DEG("DEG", "Degrees"),
    RAD("RAD", "Radians"),
    GRAD("GRAD", "Gradians");

    fun next(): AngleUnit = when (this) {
        DEG -> RAD
        RAD -> GRAD
        GRAD -> DEG
    }
}
