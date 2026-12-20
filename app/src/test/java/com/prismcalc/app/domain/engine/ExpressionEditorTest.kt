package com.prismcalc.app.domain.engine

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ExpressionEditorTest {

    @Test
    fun `inserts token cleanly in the middle of expression at cursor`() {
        val state = ExpressionState("12+45", cursor = 2)
        val updated = ExpressionEditor.insertAtCursor(state, "3")
        assertThat(updated.text).isEqualTo("123+45")
        assertThat(updated.cursor).isEqualTo(3)
    }

    @Test
    fun `prevents duplicate decimal points in same number segment`() {
        val state = ExpressionState("12.3", cursor = 4)
        val updated = ExpressionEditor.insertAtCursor(state, ".")
        assertThat(updated.text).isEqualTo("12.3")
    }

    @Test
    fun `replaces consecutive binary operators gracefully`() {
        val state = ExpressionState("12+", cursor = 3)
        val updated = ExpressionEditor.insertAtCursor(state, "×")
        assertThat(updated.text).isEqualTo("12×")
        assertThat(updated.cursor).isEqualTo(3)
    }

    @Test
    fun `allows unary minus after multiply or divide`() {
        val state = ExpressionState("6×", cursor = 2)
        val updated = ExpressionEditor.insertAtCursor(state, "−")
        assertThat(updated.text).isEqualTo("6×−")
    }

    @Test
    fun `deletes atomic scientific function tokens in one tap`() {
        val state = ExpressionState("2+sin⁻¹(", cursor = 8)
        val updated = ExpressionEditor.deleteBeforeCursor(state)
        assertThat(updated.text).isEqualTo("2+")
        assertThat(updated.cursor).isEqualTo(2)
    }

    @Test
    fun `smart parenthesis alternates open and close`() {
        val opened = ExpressionEditor.insertSmartParenthesis(ExpressionState("", 0))
        assertThat(opened.text).isEqualTo("(")

        val closed = ExpressionEditor.insertSmartParenthesis(ExpressionState("(3+4", 4))
        assertThat(closed.text).isEqualTo("(3+4)")
    }
}
