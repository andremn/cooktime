package com.nicoapps.cooktime.ui.screens.recipe.execute

import com.nicoapps.cooktime.model.Ingredient
import com.nicoapps.cooktime.model.Instruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExecuteRecipeScreenStateTest {

    private fun ingredient(id: Long, isChecked: Boolean) = IngredientState(
        ingredient = Ingredient(id = id, name = "Ingredient $id", quantity = 1f, measurementUnit = null),
        isChecked = isChecked
    )

    private fun instruction(id: Long, isChecked: Boolean) = InstructionState(
        instruction = Instruction(id = id, text = "Step $id"),
        isChecked = isChecked
    )

    private val state = ExecuteRecipeScreenState(
        ingredients = listOf(ingredient(1, true), ingredient(2, false), ingredient(3, false)),
        instructions = listOf(instruction(10, true), instruction(11, false), instruction(12, true))
    )

    @Test
    fun countsUsedIngredientsAndCompletedInstructions() {
        assertEquals(1, state.usedIngredientCount)
        assertEquals(2, state.completedInstructionCount)
    }

    @Test
    fun executionIsStarted_onceAnythingIsChecked() {
        val nothingChecked = ExecuteRecipeScreenState(
            ingredients = listOf(ingredient(1, false)),
            instructions = listOf(instruction(10, false))
        )

        assertFalse(nothingChecked.isExecutionStarted)
        assertTrue(nothingChecked.copy(ingredients = listOf(ingredient(1, true))).isExecutionStarted)
        assertTrue(nothingChecked.copy(instructions = listOf(instruction(10, true))).isExecutionStarted)
    }

    @Test
    fun progress_coversIngredientsAndInstructions() {
        assertEquals(0.5f, state.progress, 0.0001f)
    }

    @Test
    fun progress_isZeroForAnEmptyRecipe() {
        assertEquals(0f, ExecuteRecipeScreenState().progress)
    }

    @Test
    fun currentInstruction_isTheFirstNotCompleted() {
        assertEquals(1, state.currentInstructionIndex)
    }

    @Test
    fun currentInstruction_isNoneWhenAllAreCompleted() {
        val allDone = state.copy(instructions = listOf(instruction(10, true), instruction(11, true)))

        assertEquals(-1, allDone.currentInstructionIndex)
    }

    @Test
    fun hidingUsedIngredients_leavesOnlyTheUnusedOnes() {
        assertEquals(3, state.visibleIngredients.size)
        assertEquals(
            listOf(2L, 3L),
            state.copy(hideUsedIngredients = true).visibleIngredients.map { it.ingredient.id }
        )
    }

    @Test
    fun remainingIngredients_areTheUnusedOnes() {
        assertEquals(listOf(2L, 3L), state.remainingIngredients.map { it.id })
    }

    @Test
    fun checkingTheCurrentInstruction_movesToTheNextNotCompleted() {
        assertEquals(-1, state.currentInstructionIndexAfter(instructionId = 11, isChecked = true))
    }

    @Test
    fun uncheckingAnEarlierInstruction_makesItTheCurrentOne() {
        assertEquals(0, state.currentInstructionIndexAfter(instructionId = 10, isChecked = false))
    }

    @Test
    fun uncheckingALaterInstruction_keepsTheCurrentOne() {
        assertEquals(1, state.currentInstructionIndexAfter(instructionId = 12, isChecked = false))
    }
}
