package com.nicoapps.cooktime.ui.screens.recipe.execute.instructions

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.nicoapps.cooktime.ui.components.AnimatedLineThroughText
import com.nicoapps.cooktime.ui.screens.recipe.execute.InstructionState

/** The numbered instructions, with the current one (the first not completed) highlighted. */
@Composable
fun InstructionList(
    instructions: List<InstructionState>,
    currentIndex: Int,
    state: LazyListState,
    onInstructionCheckChanged: (instructionId: Long, isChecked: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        state = state,
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 12.dp)
    ) {
        itemsIndexed(instructions, key = { _, it -> it.instruction.id }) { index, instructionState ->
            InstructionItem(
                number = index + 1,
                instructionState = instructionState,
                isCurrent = index == currentIndex,
                onCheckedChange = { onInstructionCheckChanged(instructionState.instruction.id, it) }
            )
        }
    }
}

@Composable
private fun InstructionItem(
    number: Int,
    instructionState: InstructionState,
    isCurrent: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val isDone = instructionState.isChecked
    val colors = MaterialTheme.colorScheme
    val containerColor by animateColorAsState(
        targetValue = if (isCurrent) colors.primaryContainer else Color.Transparent,
        label = "instructionContainerColor"
    )
    val textColor = when {
        isDone -> colors.outline
        isCurrent -> colors.onPrimaryContainer
        else -> colors.onSurface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor)
            .toggleable(value = isDone, role = Role.Checkbox, onValueChange = onCheckedChange)
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StepMarker(number = number, isDone = isDone, isCurrent = isCurrent)

        AnimatedLineThroughText(
            text = AnnotatedString(instructionState.instruction.text),
            modifier = Modifier.padding(top = 2.dp),
            isLinedThrough = isDone,
            style = MaterialTheme.typography.bodyLarge.copy(color = textColor)
        )
    }
}

/** The step's number in a circle, filled with a check mark once the step is done. */
@Composable
private fun StepMarker(number: Int, isDone: Boolean, isCurrent: Boolean) {
    val colors = MaterialTheme.colorScheme
    val containerColor by animateColorAsState(
        targetValue = if (isDone) colors.primary else Color.Transparent,
        label = "stepMarkerContainerColor"
    )
    val contentColor = when {
        isDone -> colors.onPrimary
        isCurrent -> colors.onPrimaryContainer
        else -> colors.onSurfaceVariant
    }
    val borderColor = when {
        isDone -> colors.primary
        isCurrent -> colors.onPrimaryContainer
        else -> colors.outline
    }

    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(containerColor)
            .border(BorderStroke(1.5.dp, borderColor), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (isDone) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = contentColor
            )
        } else {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = contentColor
            )
        }
    }
}

/**
 * Scrolls so the item at [index] sits in the middle of the viewport, as far as the list can
 * scroll. An item outside the viewport is first brought into it.
 */
suspend fun LazyListState.animateScrollToCenter(index: Int) {
    if (layoutInfo.visibleItemsInfo.none { it.index == index }) {
        animateScrollToItem(index)
    }

    val item = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index } ?: return

    animateScrollBy(
        centeringScrollDelta(
            itemOffset = item.offset,
            itemSize = item.size,
            viewportStart = layoutInfo.viewportStartOffset,
            viewportEnd = layoutInfo.viewportEndOffset
        ).toFloat()
    )
}

/** How far to scroll so an item's center lines up with the viewport's center. */
internal fun centeringScrollDelta(itemOffset: Int, itemSize: Int, viewportStart: Int, viewportEnd: Int) =
    (itemOffset + itemSize / 2) - (viewportStart + viewportEnd) / 2
