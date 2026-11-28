package com.nicoapps.cooktime.ui.screens.recipe.execute

import androidx.annotation.StringRes
import com.nicoapps.cooktime.model.Ingredient
import com.nicoapps.cooktime.model.Instruction

data class ExecuteRecipeScreenState(
    val recipeId: Long = 0,
    val recipeName: String = "",
    val ingredients: List<IngredientState> = emptyList(),
    val instructions: List<InstructionState> = emptyList(),
    val isIngredientsPanelExpanded: Boolean = true,
    val hideUsedIngredients: Boolean = false,
    val keepScreenOn: Boolean = false,
    val isSaveExecutionDialogOpen: Boolean = false,
    val isSaving: Boolean = false,
    val isExecutionSaved: Boolean = false,
    @StringRes val errorMessageResourceId: Int? = null
) {
    val usedIngredientCount: Int = ingredients.count { it.isChecked }

    val completedInstructionCount: Int = instructions.count { it.isChecked }

    /** The ingredients shown in the panel: all of them, or only the unused ones. */
    val visibleIngredients: List<IngredientState> =
        if (hideUsedIngredients) ingredients.filterNot { it.isChecked } else ingredients

    val remainingIngredients: List<Ingredient> =
        ingredients.filterNot { it.isChecked }.map { it.ingredient }

    /** The first instruction not completed yet, or -1 when all of them are. */
    val currentInstructionIndex: Int = instructions.indexOfFirst { !it.isChecked }

    /** Whether any ingredient or instruction was checked, which makes the execution worth saving. */
    val isExecutionStarted: Boolean = usedIngredientCount > 0 || completedInstructionCount > 0

    /** Used ingredients and completed instructions, as a fraction of both lists together. */
    val progress: Float =
        (ingredients.size + instructions.size).let { total ->
            if (total == 0) 0f else (usedIngredientCount + completedInstructionCount).toFloat() / total
        }

    /** What [currentInstructionIndex] becomes once the instruction [instructionId] is (un)checked. */
    fun currentInstructionIndexAfter(instructionId: Long, isChecked: Boolean): Int =
        instructions.indexOfFirst {
            if (it.instruction.id == instructionId) !isChecked else !it.isChecked
        }
}

data class IngredientState(
    val ingredient: Ingredient,
    val isChecked: Boolean
)

data class InstructionState(
    val instruction: Instruction,
    val isChecked: Boolean
)
