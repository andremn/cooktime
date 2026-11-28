package com.nicoapps.cooktime.ui.screens.recipe.execute.ingredients

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.nicoapps.cooktime.R
import com.nicoapps.cooktime.model.Ingredient
import com.nicoapps.cooktime.ui.components.AnimatedLineThroughText
import com.nicoapps.cooktime.ui.components.recipe.unitLabel
import com.nicoapps.cooktime.ui.screens.recipe.execute.IngredientState
import com.nicoapps.cooktime.utils.FloatUtils.formatQuantity

/**
 * The ingredients, pinned above the instructions: tapping one marks it as used. Collapsed, it
 * shows in one line what is left to use, with the quantities.
 *
 * With [fillHeight], the grid takes the panel's whole height (for a panel beside the instructions)
 * instead of stopping at a fixed height.
 */
@Composable
fun IngredientsPanel(
    ingredients: List<IngredientState>,
    visibleIngredients: List<IngredientState>,
    remainingIngredients: List<Ingredient>,
    usedCount: Int,
    isExpanded: Boolean,
    hideUsed: Boolean,
    onToggleExpanded: () -> Unit,
    onHideUsedChanged: (Boolean) -> Unit,
    onIngredientCheckChanged: (ingredientId: Long, isChecked: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    fillHeight: Boolean = false
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(modifier = Modifier.animateContentSize()) {
            Header(
                usedCount = usedCount,
                totalCount = ingredients.size,
                isExpanded = isExpanded,
                onClick = onToggleExpanded
            )

            if (isExpanded) {
                IngredientGrid(
                    ingredients = visibleIngredients,
                    onIngredientCheckChanged = onIngredientCheckChanged,
                    modifier = if (fillHeight) {
                        Modifier.weight(1f, fill = false)
                    } else {
                        Modifier.heightIn(max = 236.dp)
                    }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                HideUsedFilter(hideUsed = hideUsed, onHideUsedChanged = onHideUsedChanged)
            } else {
                RemainingSummary(remainingIngredients)
            }
        }
    }
}

@Composable
private fun Header(usedCount: Int, totalCount: Int, isExpanded: Boolean, onClick: () -> Unit) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 0f else 180f,
        label = "chevronRotation"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = stringResource(
                    if (isExpanded) R.string.cd_collapse_ingredients else R.string.cd_expand_ingredients
                ),
                onClick = onClick
            )
            .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.view_recipe_ingredients_tab),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleSmall
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = if (usedCount == totalCount) {
                stringResource(R.string.execute_recipe_ingredients_all_used)
            } else {
                pluralStringResource(R.plurals.execute_recipe_ingredients_used, totalCount, usedCount, totalCount)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            imageVector = Icons.Default.KeyboardArrowUp,
            contentDescription = null,
            modifier = Modifier.rotate(chevronRotation),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun IngredientGrid(
    ingredients: List<IngredientState>,
    onIngredientCheckChanged: (ingredientId: Long, isChecked: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
            .padding(bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (ingredients.isEmpty()) {
            item(key = "allUsed", span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = stringResource(R.string.execute_recipe_no_ingredients_left),
                    modifier = Modifier
                        .animateItem()
                        .padding(4.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(ingredients, key = { it.ingredient.id }) { ingredientState ->
            IngredientItem(
                ingredientState = ingredientState,
                onCheckedChange = { onIngredientCheckChanged(ingredientState.ingredient.id, it) },
                modifier = Modifier.animateItem()
            )
        }
    }
}

@Composable
private fun IngredientItem(
    ingredientState: IngredientState,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val isUsed = ingredientState.isChecked
    val colors = MaterialTheme.colorScheme
    val containerColor by animateColorAsState(
        targetValue = if (isUsed) Color.Transparent else colors.surface,
        label = "ingredientContainerColor"
    )
    val textColor = if (isUsed) colors.outline else colors.onSurface
    val quantityColor = if (isUsed) colors.outline else colors.onSurfaceVariant

    Surface(
        modifier = modifier.toggleable(
            value = isUsed,
            role = Role.Checkbox,
            onValueChange = onCheckedChange
        ),
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        border = BorderStroke(1.dp, if (isUsed) colors.outlineVariant else Color.Transparent)
    ) {
        Column(modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isUsed) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = textColor
                    )
                }

                AnimatedLineThroughText(
                    text = AnnotatedString(ingredientState.ingredient.name),
                    isLinedThrough = isUsed,
                    style = MaterialTheme.typography.titleSmall.copy(color = textColor)
                )
            }

            AnimatedLineThroughText(
                text = AnnotatedString(ingredientState.ingredient.quantityLabel()),
                isLinedThrough = isUsed,
                style = MaterialTheme.typography.bodyMedium.copy(color = quantityColor)
            )
        }
    }
}

@Composable
private fun HideUsedFilter(hideUsed: Boolean, onHideUsedChanged: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = hideUsed, role = Role.Checkbox, onValueChange = onHideUsedChanged)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = hideUsed, onCheckedChange = null, modifier = Modifier.padding(10.dp))

        Text(
            text = stringResource(R.string.execute_recipe_hide_used_ingredients),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RemainingSummary(remainingIngredients: List<Ingredient>) {
    val text = if (remainingIngredients.isEmpty()) {
        stringResource(R.string.execute_recipe_no_ingredients_left)
    } else {
        stringResource(
            R.string.execute_recipe_ingredients_remaining,
            remainingIngredients
                .map { "${it.name} (${it.quantityLabel()})" }
                .joinToString(separator = ", ")
        )
    }

    Text(
        text = text,
        modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 10.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun Ingredient.quantityLabel() = "${quantity.formatQuantity()} ${unitLabel()}"
