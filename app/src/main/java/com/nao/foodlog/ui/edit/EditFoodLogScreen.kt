package com.nao.foodlog.ui.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nao.foodlog.R
import com.nao.foodlog.data.local.AppDatabase
import com.nao.foodlog.data.repository.FoodLogRepositoryImpl
import com.nao.foodlog.ui.add.component.CommonOutlinedTextField
import com.nao.foodlog.ui.add.component.RatingSelector
import com.nao.foodlog.ui.add.component.VisitDateField
import com.nao.foodlog.ui.component.FoodLogTopAppBar
import com.nao.foodlog.ui.component.LoadingContent
import com.nao.foodlog.ui.component.MessageContent
import com.nao.foodlog.ui.component.SelectableCategoryChip
import com.nao.foodlog.ui.model.CategoryType
import com.nao.foodlog.ui.theme.FoodLogTheme
import com.nao.foodlog.ui.theme.ThemePreview
import com.nao.foodlog.ui.theme.spacing
import com.nao.foodlog.ui.util.formatDate

@Composable
fun EditFoodLogRoute(
    foodLogId: Long,
    onUpdated: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val database = remember {
        AppDatabase.getDatabase(context)
    }
    val repository = remember {
        FoodLogRepositoryImpl(database.foodLogDao())
    }

    val viewModel: EditFoodLogViewModel = viewModel(
        key = "EditFoodLogViewModel_$foodLogId",
        factory = EditFoodLogViewModelFactory(
            repository = repository,
            foodLogId = foodLogId
        )
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val saveFailedMessage = stringResource(R.string.edit_food_log_update_failed)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                EditFoodLogEvent.Updated -> onUpdated()
                EditFoodLogEvent.UpdateFailed -> {
                    snackbarHostState.showSnackbar(saveFailedMessage)
                }
            }
        }
    }

    EditFoodLogScreen(
        contentState = uiState,
        onStoreNameChanged = viewModel::onStoreNameChanged,
        onCategorySelected = viewModel::onCategorySelected,
        onVisitDateChanged = viewModel::onVisitDateChanged,
        onRatingChanged = viewModel::onRatingChanged,
        onMemoChanged = viewModel::onMemoChanged,
        onUpdateClick = viewModel::saveChanges,
        onBackClick = onBackClick,
        snackbarHostState = snackbarHostState,
        modifier = modifier
    )
}

@Composable
fun EditFoodLogScreen(
    contentState: EditFoodLogUiState,
    onStoreNameChanged: (String) -> Unit,
    onCategorySelected: (CategoryType?) -> Unit,
    onVisitDateChanged: (Long?) -> Unit,
    onRatingChanged: (Int) -> Unit,
    onMemoChanged: (String) -> Unit,
    onUpdateClick: () -> Unit,
    onBackClick: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            FoodLogTopAppBar(
                title = stringResource(R.string.edit_food_log_title),
                onBackClick = onBackClick
            )
        },
        snackbarHost = {
            SnackbarHost(
                modifier = Modifier.semantics {
                    liveRegion = LiveRegionMode.Polite
                },
                hostState = snackbarHostState
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        when (contentState.contentState) {
            EditFoodLogContentState.Loading -> {
                LoadingContent(
                    modifier = Modifier.padding(innerPadding)
                )
            }

            is EditFoodLogContentState.Content -> {
                EditFoodLogContent(
                    contentState = contentState.contentState,
                    onStoreNameChanged = onStoreNameChanged,
                    onCategorySelected = onCategorySelected,
                    onVisitDateChanged = onVisitDateChanged,
                    onRatingChanged = onRatingChanged,
                    onMemoChanged = onMemoChanged,
                    onUpdateClick = onUpdateClick,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            EditFoodLogContentState.NotFound -> {
                MessageContent(
                    message = stringResource(
                        R.string.edit_food_log_not_found
                    ),
                    modifier = Modifier.padding(innerPadding)
                )
            }

            EditFoodLogContentState.Error -> {
                MessageContent(
                    message = stringResource(
                        R.string.edit_food_log_load_failed
                    ),
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun EditFoodLogContent(
    contentState: EditFoodLogContentState.Content,
    onStoreNameChanged: (String) -> Unit,
    onCategorySelected: (CategoryType?) -> Unit,
    onVisitDateChanged: (Long?) -> Unit,
    onRatingChanged: (Int) -> Unit,
    onMemoChanged: (String) -> Unit,
    onUpdateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visitDate = contentState.selectedDate?.let(::formatDate).orEmpty()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(MaterialTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(
            MaterialTheme.spacing.md
        )
    ) {
        item {
            CommonOutlinedTextField(
                value = contentState.storeName,
                onValueChange = onStoreNameChanged,
                label = stringResource(R.string.store_name),
                placeholder = stringResource(R.string.store_name_placeholder),
                isError = contentState.storeNameError,
                supportingText = if (contentState.storeNameError) {
                    stringResource(R.string.store_name_required)
                } else {
                    ""
                }
            )
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(
                    MaterialTheme.spacing.sm
                ),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(
                    top = MaterialTheme.spacing.md
                )
            ) {
                Text(
                    text = stringResource(R.string.category),
                    modifier = Modifier.padding(
                        horizontal = MaterialTheme.spacing.xs
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )

                FlowRow(
                    modifier = Modifier.selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(
                        MaterialTheme.spacing.sm
                    ),
                    horizontalArrangement = Arrangement.spacedBy(
                        MaterialTheme.spacing.sm
                    )
                ) {
                    CategoryType.entries.forEach { category ->
                        val isSelected =
                            contentState.selectedCategory == category

                        SelectableCategoryChip(
                            category = category,
                            isSelected = isSelected,
                            onClick = {
                                onCategorySelected(
                                    if (isSelected) null else category
                                )
                            }
                        )
                    }
                }
            }
        }

        item {
            RatingSelector(
                rating = contentState.rating,
                onRatingChanged = onRatingChanged
            )
        }

        item {
            VisitDateField(
                visitDate = visitDate,
                onDateSelected = onVisitDateChanged
            )
        }

        item {
            CommonOutlinedTextField(
                modifier = Modifier.height(250.dp),
                value = contentState.memo,
                onValueChange = onMemoChanged,
                label = stringResource(R.string.memo),
                placeholder = stringResource(R.string.memo_placeholder)
            )
        }

        item {
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onUpdateClick,
                enabled = !contentState.isUpdating
            ) {
                Text(
                    stringResource(
                        if (contentState.isUpdating) {
                            R.string.updating
                        } else {
                            R.string.update
                        }
                    )
                )
            }
        }
    }
}

@Composable
private fun EditFoodLogScreenPreviewContent(
    contentState: EditFoodLogContentState
) {
    FoodLogTheme {
        EditFoodLogScreen(
            contentState = EditFoodLogUiState(contentState),
            onStoreNameChanged = {},
            onCategorySelected = {},
            onVisitDateChanged = {},
            onRatingChanged = {},
            onMemoChanged = {},
            onUpdateClick = {},
            onBackClick = {},
            snackbarHostState = SnackbarHostState()
        )
    }
}

@ThemePreview
@Composable
private fun EditFoodLogScreenPreview() {
    EditFoodLogScreenPreviewContent(
        EditFoodLogContentState.Content(
            storeName = "カフェ青空",
            selectedCategory = CategoryType.CAFE,
            selectedDate = System.currentTimeMillis(),
            rating = 4,
            memo = "テラス席からの眺めが良かった。"
        )
    )
}

@ThemePreview
@Composable
private fun EditFoodLogScreenValidationErrorPreview() {
    EditFoodLogScreenPreviewContent(
        EditFoodLogContentState.Content(
            showValidationError = true
        )
    )
}

@ThemePreview
@Composable
private fun EditFoodLogScreenUpdatingPreview() {
    EditFoodLogScreenPreviewContent(
        EditFoodLogContentState.Content(
            storeName = "カフェ青空",
            selectedCategory = CategoryType.CAFE,
            selectedDate = System.currentTimeMillis(),
            rating = 4,
            memo = "テラス席からの眺めが良かった。",
            isUpdating = true
        )
    )
}

@ThemePreview
@Composable
private fun EditFoodLogScreenLoadingPreview() {
    EditFoodLogScreenPreviewContent(
        EditFoodLogContentState.Loading
    )
}

@ThemePreview
@Composable
private fun EditFoodLogScreenNotFoundPreview() {
    EditFoodLogScreenPreviewContent(
        EditFoodLogContentState.NotFound
    )
}
