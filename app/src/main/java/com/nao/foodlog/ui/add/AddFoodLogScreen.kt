package com.nao.foodlog.ui.add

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nao.foodlog.R
import com.nao.foodlog.data.local.AppDatabase
import com.nao.foodlog.data.repository.FoodLogRepositoryImpl
import com.nao.foodlog.ui.add.component.CommonOutlinedTextField
import com.nao.foodlog.ui.add.component.RatingSelector
import com.nao.foodlog.ui.add.component.VisitDateField
import com.nao.foodlog.ui.component.CategoryChip
import com.nao.foodlog.ui.model.CategoryType
import com.nao.foodlog.ui.theme.FoodLogTheme
import com.nao.foodlog.ui.theme.ThemePreview
import com.nao.foodlog.ui.theme.spacing
import com.nao.foodlog.ui.util.formatDate

@Composable
fun AddFoodLogRoute(
    onSaved: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val database = remember { AppDatabase.getDatabase(context) }
    val repository = remember { FoodLogRepositoryImpl(database.foodLogDao()) }

    val viewModel: AddFoodLogViewModel = viewModel(factory = AddFoodLogViewModelFactory(repository))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val saveFailedMessage = stringResource(R.string.food_log_save_failed)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                AddFoodLogEvent.Saved -> onSaved()
                AddFoodLogEvent.SaveFailed -> {
                    snackbarHostState.showSnackbar(message = saveFailedMessage)
                }
            }
        }
    }

    AddFoodLogScreen(
        modifier = modifier,
        uiState = uiState,
        onStoreNameChanged = viewModel::updateStoreName,
        onCategorySelected = viewModel::updateCategory,
        onVisitDateChanged = viewModel::updateVisitDate,
        onRatingChanged = viewModel::updateRating,
        onMemoChanged = viewModel::updateMemo,
        onSaveClick = viewModel::saveFoodLog,
        onBackClick = onBackClick,
        snackbarHostState = snackbarHostState
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFoodLogScreen(
    uiState: AddFoodLogUiState,
    onStoreNameChanged: (String) -> Unit,
    onCategorySelected: (CategoryType?) -> Unit,
    onVisitDateChanged: (Long?) -> Unit,
    onRatingChanged: (Int) -> Unit,
    onMemoChanged: (String) -> Unit,
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val visitDate = uiState.selectedDate?.let(::formatDate).orEmpty()

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.add_food_log_title),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .padding(start = MaterialTheme.spacing.sm)
                    ) {
                        Icon(
                            modifier = Modifier.size(32.dp),
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(MaterialTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md)
        ) {
            item {
                CommonOutlinedTextField(
                    value = uiState.storeName,
                    onValueChange = onStoreNameChanged,
                    label = stringResource(R.string.store_name),
                    placeholder = stringResource(R.string.store_name_placeholder),
                    isError = uiState.storeNameError,
                    supportingText = if (uiState.storeNameError) {
                        stringResource(R.string.store_name_required)
                    } else {
                        null
                    }
                )
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = MaterialTheme.spacing.md)
                ) {
                    Text(
                        text = stringResource(R.string.category),
                        modifier = Modifier.padding(horizontal = MaterialTheme.spacing.xs),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    FlowRow(
                        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
                        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
                    ) {
                        CategoryType.entries.forEach { category ->
                            CategoryChip(
                                category = category,
                                isShowIcon = true,
                                isSelected = uiState.selectedCategory == category,
                                onClick = {
                                    onCategorySelected(
                                        if (uiState.selectedCategory == category) {
                                            null
                                        } else {
                                            category
                                        }
                                    )
                                }
                            )
                        }
                    }
                }
            }

            item {
                RatingSelector(
                    rating = uiState.rating,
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
                    value = uiState.memo,
                    onValueChange = onMemoChanged,
                    label = stringResource(R.string.memo),
                    placeholder = stringResource(R.string.memo_placeholder),
                )
            }

            item {
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onSaveClick,
                    enabled = !uiState.isSaving
                ) {
                    Text(
                        stringResource(
                            if (uiState.isSaving) {
                                R.string.saving
                            } else {
                                R.string.save
                            }
                        )
                    )
                }
            }
        }
    }
}

@ThemePreview
@Composable
private fun AddFoodLogScreenPreview() {
    FoodLogTheme {
        AddFoodLogScreen(
            uiState = AddFoodLogUiState(
                storeName = "カフェ青空",
                selectedCategory = CategoryType.CAFE,
                selectedDate = System.currentTimeMillis(),
                rating = 4,
                memo = "テラス席からの眺めが良い。フライドポテトが揚げたてでおいしかった。"
            ),
            onStoreNameChanged = {},
            onCategorySelected = {},
            onVisitDateChanged = {},
            onRatingChanged = {},
            onMemoChanged = {},
            onSaveClick = {},
            onBackClick = {},
            snackbarHostState = SnackbarHostState()
        )
    }
}

@ThemePreview
@Composable
private fun AddFoodLogScreenValidationErrorPreview() {
    FoodLogTheme {
        AddFoodLogScreen(
            uiState = AddFoodLogUiState(
                showValidationError = true
            ),
            onStoreNameChanged = {},
            onCategorySelected = {},
            onVisitDateChanged = {},
            onRatingChanged = {},
            onMemoChanged = {},
            onSaveClick = {},
            onBackClick = {},
            snackbarHostState = SnackbarHostState()
        )
    }
}

@ThemePreview
@Composable
private fun AddFoodLogScreenSavingPreview() {
    FoodLogTheme {
        AddFoodLogScreen(
            uiState = AddFoodLogUiState(
                storeName = "小麦と酵母のパン工房 麦の穂",
                selectedDate = System.currentTimeMillis(),
                rating = 3,
                memo = "惣菜系のパンが豊富。バゲットは12時焼き上がり。",
                isSaving = true
            ),
            onStoreNameChanged = {},
            onCategorySelected = {},
            onVisitDateChanged = {},
            onRatingChanged = {},
            onMemoChanged = {},
            onSaveClick = {},
            onBackClick = {},
            snackbarHostState = SnackbarHostState()
        )
    }
}
