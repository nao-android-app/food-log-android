package com.nao.foodlog.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nao.foodlog.R
import com.nao.foodlog.data.local.AppDatabase
import com.nao.foodlog.data.repository.FoodLogRepositoryImpl
import com.nao.foodlog.ui.component.CategoryChip
import com.nao.foodlog.ui.component.LoadingContent
import com.nao.foodlog.ui.component.MessageContent
import com.nao.foodlog.ui.component.RatingIndicator
import com.nao.foodlog.ui.model.FoodLogUiModel
import com.nao.foodlog.ui.preview.previewFoodLogs
import com.nao.foodlog.ui.theme.FoodLogTheme
import com.nao.foodlog.ui.theme.ThemePreview
import com.nao.foodlog.ui.theme.spacing

@Composable
fun FoodLogDetailRoute(
    foodLogId: Long,
    onDeleted: () -> Unit,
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

    val viewModel: FoodLogDetailViewModel = viewModel(
        key = "FoodLogDetailViewModel_$foodLogId",
        factory = FoodLogDetailViewModelFactory(
            repository = repository,
            foodLogId = foodLogId
        )
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val deleteFailedMessage = stringResource(R.string.food_log_delete_failed)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                FoodLogDetailEvent.Deleted -> {
                    onDeleted()
                }

                FoodLogDetailEvent.DeleteFailed -> {
                    snackbarHostState.showSnackbar(
                        message = deleteFailedMessage
                    )
                }
            }
        }
    }

    FoodLogDetailScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onEditClick = {
            // TODO: 編集機能は後続のコミットで実装
        },
        onDeleteClick = viewModel::deleteFoodLog,
        snackbarHostState = snackbarHostState,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodLogDetailScreen(
    uiState: FoodLogDetailUiState,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    var showDeleteDialog by remember {
        mutableStateOf(false)
    }
    val foodLog =
        (uiState.contentState as? FoodLogDetailContentState.Content)?.foodLog

    Scaffold(
        modifier = modifier,
        snackbarHost = {
            SnackbarHost(
                modifier = Modifier.semantics {
                    liveRegion = LiveRegionMode.Polite
                },
                hostState = snackbarHostState
            )
        },
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier.padding(horizontal = MaterialTheme.spacing.sm),
                title = {
                    Text(
                        text = stringResource(R.string.food_log_detail_title),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                },
                navigationIcon = {
                    val backDescription = stringResource(R.string.back)
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.semantics {
                            contentDescription = backDescription
                        }
                    ) {
                        Icon(
                            modifier = Modifier.size(32.dp),
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null
                        )
                    }
                },
                actions = {
                    foodLog?.let {
                        val editDescription = stringResource(R.string.food_log_edit)
                        IconButton(
                            onClick = onEditClick,
                            modifier = Modifier.semantics {
                                contentDescription = editDescription
                            }
                        ) {
                            Icon(
                                modifier = Modifier.size(28.dp),
                                imageVector = Icons.Default.Edit,
                                contentDescription = null
                            )
                        }
                    }
                }
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        when (val state = uiState.contentState) {
            FoodLogDetailContentState.Loading -> {
                LoadingContent(
                    modifier = Modifier.padding(innerPadding)
                )
            }

            FoodLogDetailContentState.NotFound -> {
                MessageContent(
                    message = stringResource(
                        R.string.food_log_detail_not_found
                    ),
                    modifier = Modifier.padding(innerPadding)
                )
            }

            FoodLogDetailContentState.Error -> {
                MessageContent(
                    message = stringResource(
                        R.string.food_log_detail_load_failed
                    ),
                    modifier = Modifier.padding(innerPadding)
                )
            }

            is FoodLogDetailContentState.Content -> {
                FoodLogDetailContent(
                    foodLog = state.foodLog,
                    isDeleting = uiState.isDeleting,
                    onDeleteClick = {
                        showDeleteDialog = true
                    },
                    modifier = Modifier.padding(innerPadding)
                )

                if (showDeleteDialog) {
                    DeleteFoodLogDialog(
                        onDismiss = {
                            showDeleteDialog = false
                        },
                        onConfirm = {
                            showDeleteDialog = false
                            onDeleteClick()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FoodLogDetailContent(
    foodLog: FoodLogUiModel,
    isDeleting: Boolean,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(top = MaterialTheme.spacing.md)
            .padding(bottom = MaterialTheme.spacing.xl)
            .padding(horizontal = MaterialTheme.spacing.xl),
        verticalArrangement = Arrangement.spacedBy(
            MaterialTheme.spacing.lg
        )
    ) {
        FoodLogDetailCard(
            foodLog = foodLog
        )

        DeleteFoodLogButton(
            isDeleting = isDeleting,
            onClick = onDeleteClick
        )
    }
}

@Composable
private fun FoodLogDetailCard(foodLog: FoodLogUiModel) {
    Card(
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 6.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(MaterialTheme.spacing.xl),
            verticalArrangement = Arrangement.spacedBy(
                MaterialTheme.spacing.md
            )
        ) {
            foodLog.category?.let { category ->
                val categoryDescription = stringResource(
                    R.string.food_log_category_description,
                    stringResource(category.labelResId)
                )
                CategoryChip(
                    modifier = Modifier.clearAndSetSemantics {
                        contentDescription = categoryDescription
                    },
                    category = category,
                    isShowIcon = true
                )
            }
            val storeNameDescription = stringResource(
                R.string.food_log_store_name_description,
                foodLog.storeName
            )
            Text(
                text = foodLog.storeName,
                modifier = Modifier.semantics {
                    contentDescription = storeNameDescription
                },
                style = MaterialTheme.typography.titleLarge
            )
            RatingIndicator(
                rating = foodLog.rating,
                iconSize = 30.dp
            )

            HorizontalDivider()

            FlowRow(
                modifier = Modifier.semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(
                    MaterialTheme.spacing.sm
                ),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.visit_date),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = foodLog.visitedDate,
                    modifier = Modifier.offset(y = 0.5.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            if (foodLog.memo.isNotBlank()) {
                HorizontalDivider()
                Column(
                    modifier = Modifier.semantics(mergeDescendants = true) {}
                ) {
                    Text(
                        text = stringResource(R.string.memo),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = foodLog.memo,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun DeleteFoodLogButton(
    isDeleting: Boolean,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        enabled = !isDeleting,
        colors = ButtonDefaults.outlinedButtonColors().copy(
            contentColor = MaterialTheme.colorScheme.primary
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.primary
        )
    ) {
        Text(
            stringResource(
                if (isDeleting) {
                    R.string.deleting
                } else {
                    R.string.food_log_delete
                }
            )
        )
    }
}

@Composable
private fun DeleteFoodLogDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(
                    R.string.food_log_delete_confirm_title
                ),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = stringResource(
                    R.string.food_log_delete_confirm_message
                ),
                style = MaterialTheme.typography.bodyMedium
            )
        },
        shape = RoundedCornerShape(16.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        dismissButton = {
            DialogActionButton(
                text = stringResource(R.string.cancel),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = onDismiss
            )
        },
        confirmButton = {
            DialogActionButton(
                text = stringResource(R.string.food_log_delete_confirm),
                color = MaterialTheme.colorScheme.error,
                onClick = onConfirm
            )
        }
    )
}

@Composable
private fun DialogActionButton(
    text: String,
    color: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .sizeIn(
                minWidth = 48.dp,
                minHeight = 48.dp
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .padding(MaterialTheme.spacing.xs),
        contentAlignment = Alignment.BottomCenter
    ) {
        Text(
            text = text,
            color = color
        )
    }
}

@ThemePreview
@Composable
private fun FoodLogDetailScreenPreview() {
    FoodLogTheme {
        FoodLogDetailScreen(
            uiState = FoodLogDetailUiState(
                contentState = FoodLogDetailContentState.Content(
                    foodLog = previewFoodLogs.first()
                )
            ),
            onBackClick = {},
            onEditClick = {},
            onDeleteClick = {},
            snackbarHostState = SnackbarHostState()
        )
    }
}

@ThemePreview
@Composable
private fun FoodLogDetailScreenPreviewWithLongData() {
    FoodLogTheme {
        FoodLogDetailScreen(
            uiState = FoodLogDetailUiState(
                contentState = FoodLogDetailContentState.Content(
                    foodLog = previewFoodLogs[1]
                )
            ),
            onBackClick = {},
            onEditClick = {},
            onDeleteClick = {},
            snackbarHostState = SnackbarHostState()
        )
    }
}

@ThemePreview
@Composable
private fun FoodLogDetailScreenPreviewWithLongMemo() {
    FoodLogTheme {
        FoodLogDetailScreen(
            uiState = FoodLogDetailUiState(
                contentState = FoodLogDetailContentState.Content(
                    foodLog = previewFoodLogs[2]
                )
            ),
            onBackClick = {},
            onEditClick = {},
            onDeleteClick = {},
            snackbarHostState = SnackbarHostState()
        )
    }
}

@ThemePreview
@Composable
private fun FoodLogDetailScreenNotFoundPreview() {
    FoodLogTheme {
        FoodLogDetailScreen(
            uiState = FoodLogDetailUiState(
                contentState = FoodLogDetailContentState.NotFound
            ),
            onBackClick = {},
            onEditClick = {},
            onDeleteClick = {},
            snackbarHostState = SnackbarHostState()
        )
    }
}

@ThemePreview
@Composable
private fun DeleteFoodLogDialogPreview() {
    FoodLogTheme {
        Surface(
            modifier = Modifier.fillMaxSize()
        ) {
            DeleteFoodLogDialog(
                onDismiss = {},
                onConfirm = {}
            )
        }
    }
}
