package com.nicoapps.cooktime.ui.screens.recipe.execute

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nicoapps.cooktime.R
import com.nicoapps.cooktime.ui.components.AppTitleTopBar
import com.nicoapps.cooktime.ui.screens.recipe.execute.appbar.ExecuteRecipeBottomAppBarActions
import com.nicoapps.cooktime.ui.screens.recipe.execute.appbar.ExecuteRecipeBottomAppBarFab
import com.nicoapps.cooktime.ui.screens.recipe.execute.dialogs.SaveExecutionDialog
import com.nicoapps.cooktime.ui.screens.recipe.execute.ingredients.IngredientsPanel
import com.nicoapps.cooktime.ui.screens.recipe.execute.instructions.InstructionList
import com.nicoapps.cooktime.ui.screens.recipe.execute.instructions.animateScrollToCenter
import com.nicoapps.cooktime.ui.transitions.bottomBarTransition
import com.nicoapps.cooktime.ui.transitions.screenContentTransition
import com.nicoapps.cooktime.ui.transitions.topBarTransition
import kotlinx.coroutines.launch

@Composable
fun ExecuteRecipeScreen(
    modifier: Modifier = Modifier,
    viewModel: ExecuteRecipeViewModel = hiltViewModel(),
    onFinished: () -> Unit
) {
    val screenState by viewModel.screenState.collectAsStateWithLifecycle()
    val errorMessage = screenState.errorMessageResourceId?.let { stringResource(it) }
    val snackbarHostState = remember { SnackbarHostState() }
    val instructionListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val resources = LocalResources.current

    val onBackPressedDispatcher =
        checkNotNull(LocalOnBackPressedDispatcherOwner.current).onBackPressedDispatcher

    // Only an execution with something checked asks whether to save it; otherwise back falls
    // through to the NavHost's handler and just leaves the screen.
    BackHandler(enabled = screenState.isExecutionStarted) {
        viewModel.onBackPressed()
    }

    LaunchedEffect(screenState.isExecutionSaved) {
        if (screenState.isExecutionSaved) {
            onFinished()
        }
    }

    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            snackbarHostState.showSnackbar(errorMessage)

            viewModel.onErrorShown()
        }
    }

    if (screenState.isSaveExecutionDialogOpen) {
        SaveExecutionDialog(
            onDismissRequest = viewModel::dismissSaveExecutionDialog,
            onConfirmed = viewModel::onSaveExecutionDialogConfirmed,
            onRejected = onFinished
        )
    }

    val onInstructionCheckChanged: (Long, Boolean) -> Unit = { instructionId, isChecked ->
        val newCurrentIndex = screenState.currentInstructionIndexAfter(instructionId, isChecked)

        viewModel.onInstructionCheckChanged(instructionId, isChecked)

        if (newCurrentIndex >= 0) {
            coroutineScope.launch {
                instructionListState.animateScrollToCenter(newCurrentIndex)
            }
        }
    }

    val onKeepScreenOnChange: (Boolean) -> Unit = { keepOn ->
        viewModel.onKeepScreenOnChanged(keepOn)

        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                resources.getString(
                    if (keepOn) {
                        R.string.execute_recipe_keep_screen_on_enabled
                    } else {
                        R.string.execute_recipe_keep_screen_on_disabled
                    }
                )
            )
        }
    }

    val ingredientsSection: @Composable (Modifier, Boolean) -> Unit = { panelModifier, fillHeight ->
        if (screenState.ingredients.isNotEmpty()) {
            IngredientsPanel(
                ingredients = screenState.ingredients,
                visibleIngredients = screenState.visibleIngredients,
                remainingIngredients = screenState.remainingIngredients,
                usedCount = screenState.usedIngredientCount,
                isExpanded = screenState.isIngredientsPanelExpanded,
                hideUsed = screenState.hideUsedIngredients,
                onToggleExpanded = viewModel::onIngredientsPanelToggled,
                onHideUsedChanged = viewModel::onHideUsedIngredientsChanged,
                onIngredientCheckChanged = viewModel::onIngredientCheckChanged,
                modifier = panelModifier,
                fillHeight = fillHeight
            )
        }
    }

    Scaffold(
        modifier = if (screenState.keepScreenOn) modifier.keepScreenOn() else modifier,
        containerColor = Color.Transparent,
        topBar = {
            AppTitleTopBar(
                modifier = Modifier.topBarTransition(),
                title = {
                    Text(text = screenState.recipeName)
                },
                onNavigationIconClick = { onBackPressedDispatcher.onBackPressed() }
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        bottomBar = {
            BottomAppBar(
                modifier = Modifier.bottomBarTransition(),
                actions = {
                    ExecuteRecipeBottomAppBarActions(
                        keepScreenOn = screenState.keepScreenOn,
                        onResetClick = {
                            viewModel.onReset()

                            coroutineScope.launch {
                                instructionListState.animateScrollToItem(0)
                            }
                        },
                        onKeepScreenOnChange = onKeepScreenOnChange
                    )
                },
                floatingActionButton = {
                    ExecuteRecipeBottomAppBarFab(
                        onClick = viewModel::onSaveExecutionDialogConfirmed
                    )
                }
            )
        }
    ) { paddingValues ->
        BoxWithConstraints(
            modifier = Modifier
                .screenContentTransition()
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            val isSideBySide = maxWidth > maxHeight

            Column {
                ExecutionProgress(progress = screenState.progress)

                if (isSideBySide) {
                    Row(modifier = Modifier.weight(1f)) {
                        ingredientsSection(
                            Modifier
                                .weight(1f)
                                .padding(start = 12.dp, top = 10.dp, bottom = 12.dp),
                            true
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            InstructionsSection(
                                screenState = screenState,
                                listState = instructionListState,
                                onInstructionCheckChanged = onInstructionCheckChanged
                            )
                        }
                    }
                } else {
                    ingredientsSection(
                        Modifier.padding(start = 12.dp, end = 12.dp, top = 10.dp),
                        false
                    )

                    InstructionsSection(
                        screenState = screenState,
                        listState = instructionListState,
                        onInstructionCheckChanged = onInstructionCheckChanged
                    )
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.InstructionsSection(
    screenState: ExecuteRecipeScreenState,
    listState: LazyListState,
    onInstructionCheckChanged: (Long, Boolean) -> Unit
) {
    if (screenState.instructions.isNotEmpty()) {
        InstructionsHeader(
            currentIndex = screenState.currentInstructionIndex,
            totalCount = screenState.instructions.size
        )

        InstructionList(
            instructions = screenState.instructions,
            currentIndex = screenState.currentInstructionIndex,
            state = listState,
            onInstructionCheckChanged = onInstructionCheckChanged,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }
}

@Composable
private fun ExecutionProgress(progress: Float) {
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "executionProgress")

    LinearProgressIndicator(
        progress = { animatedProgress },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    )
}

@Composable
private fun InstructionsHeader(currentIndex: Int, totalCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.view_recipe_instructions_tab),
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
            style = MaterialTheme.typography.titleSmall
        )

        Text(
            text = if (currentIndex < 0) {
                stringResource(R.string.execute_recipe_steps_done)
            } else {
                stringResource(R.string.execute_recipe_step_progress, currentIndex + 1, totalCount)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
