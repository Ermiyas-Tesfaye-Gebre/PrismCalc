package com.prismcalc.app.domain.engine

data class ExpressionState(
    val text: String = "",
    val cursor: Int = 0
) {
    val safeCursor: Int get() = cursor.coerceIn(0, text.length)
}

object ExpressionEditor {

    private val BINARY_OPS = setOf('+', '−', '×', '÷', '^')

    fun insertAtCursor(state: ExpressionState, token: String): ExpressionState {
        val c = state.safeCursor
        val before = state.text.substring(0, c)
        val after = state.text.substring(c)

        // Prevent consecutive decimal points inside the same number segment
        if (token == ".") {
            val leftSegment = before.takeLastWhile { it.isDigit() || it == '.' }
            val rightSegment = after.takeWhile { it.isDigit() || it == '.' }
            if (leftSegment.contains('.') || rightSegment.contains('.')) return state
            val prefix = if (leftSegment.isEmpty()) "0." else "."
            val updated = before + prefix + after
            return ExpressionState(updated, c + prefix.length)
        }

        // Smart binary operator replacement (e.g. pressing × right after + replaces + with ×)
        if (token.length == 1 && token[0] in BINARY_OPS) {
            val op = token[0]
            if (before.isEmpty() && op != '−') {
                return state
            }
            if (before.isNotEmpty() && before.last() in BINARY_OPS) {
                // Allow unary minus after ×, ÷, ^
                if (op == '−' && before.last() in setOf('×', '÷', '^')) {
                    val updated = before + token + after
                    return ExpressionState(updated, c + token.length)
                }
                // Replace last operator (or pair like ×−)
                val trimCount = if (before.length >= 2 && before.last() == '−' && before[before.length - 2] in setOf('×', '÷', '^')) 2 else 1
                val trimmedBefore = before.dropLast(trimCount)
                if (trimmedBefore.isEmpty() && op != '−') return state
                val updated = trimmedBefore + token + after
                return ExpressionState(updated, trimmedBefore.length + token.length)
            }
        }

        val updated = before + token + after
        return ExpressionState(updated, c + token.length)
    }

    fun deleteBeforeCursor(state: ExpressionState): ExpressionState {
        val c = state.safeCursor
        if (c == 0) return state
        val before = state.text.substring(0, c)
        val after = state.text.substring(c)

        // Delete complete function/keyword tokens cleanly (e.g., "sin⁻¹(", "Ans", "mod")
        val atomicSuffixes = listOf(
            "sinh⁻¹(", "cosh⁻¹(", "tanh⁻¹(",
            "sin⁻¹(", "cos⁻¹(", "tan⁻¹(",
            "sinh(", "cosh(", "tanh(",
            "sin(", "cos(", "tan(",
            "log₂(", "log(", "ln(",
            "abs(", "√(", "∛(",
            "mod", "Ans"
        )
        val match = atomicSuffixes.firstOrNull { before.endsWith(it) }
        val deleteCount = match?.length ?: 1
        val newBefore = before.dropLast(deleteCount)
        return ExpressionState(newBefore + after, newBefore.length)
    }

    fun insertSmartParenthesis(state: ExpressionState): ExpressionState {
        val c = state.safeCursor
        val before = state.text.substring(0, c)
        val openCount = before.count { it == '(' }
        val closeCount = before.count { it == ')' }
        val lastChar = before.lastOrNull()

        val shouldClose = openCount > closeCount &&
            lastChar != null &&
            (lastChar.isDigit() || lastChar == ')' || lastChar == '%' || lastChar == '!' ||
                lastChar == 'π' || lastChar == 'e' || lastChar == 'φ' || before.endsWith("Ans"))

        val paren = if (shouldClose) ")" else "("
        return insertAtCursor(state, paren)
    }

    fun toggleSign(state: ExpressionState): ExpressionState {
        if (state.text.isEmpty()) return ExpressionState("(−", 2)
        val c = state.safeCursor
        val before = state.text.substring(0, c)
        val after = state.text.substring(c)

        // Find start of current number / constant / group immediately before cursor
        var start = before.length
        while (start > 0 && (before[start - 1].isDigit() || before[start - 1] == '.')) {
            start--
        }

        if (start == before.length) {
            return insertAtCursor(state, "(−")
        }

        val prefix = before.substring(0, start)
        val number = before.substring(start)

        return if (prefix.endsWith("(−")) {
            val newPrefix = prefix.dropLast(2)
            ExpressionState(newPrefix + number + after, newPrefix.length + number.length)
        } else if (prefix.endsWith("−") && (prefix.length == 1 || prefix[prefix.length - 2] in setOf('(', '+', '−', '×', '÷', '^'))) {
            val newPrefix = prefix.dropLast(1)
            ExpressionState(newPrefix + number + after, newPrefix.length + number.length)
        } else if (prefix.isEmpty()) {
            val updated = "−$number$after"
            ExpressionState(updated, number.length + 1)
        } else {
            val wrapped = "$prefix(−$number$after"
            ExpressionState(wrapped, prefix.length + 2 + number.length)
        }
    }
}
