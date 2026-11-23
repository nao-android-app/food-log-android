package com.nao.foodlog.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nao.foodlog.R
import com.nao.foodlog.data.local.AppDatabase
import com.nao.foodlog.data.repository.FoodLogRepositoryImpl
import com.nao.foodlog.navigation.HomeSnackbarEvent
import com.nao.foodlog.ui.home.component.EmptyState
import com.nao.foodlog.ui.home.component.FoodLogItem
import com.nao.foodlog.ui.home.component.FoodLogSearchBar
import com.nao.foodlog.ui.preview.previewFoodLogs
import com.nao.foodlog.ui.theme.FoodLogTheme
import com.nao.foodlog.ui.theme.ThemePreview
import com.nao.foodlog.ui.theme.spacing

@Composable
fun HomeRoute(
    onFoodLogClick: (Long) -> Unit,
    onAddClick: () -> Unit,
    snackbarEvent: HomeSnackbarEvent?,
    onSnackbarShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val database = remember {
        AppDatabase.getDatabase(context)
    }

    val repository = remember {
        FoodLogRepositoryImpl(database.foodLogDao())
    }

    val viewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(repository)
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onFoodLogClick = onFoodLogClick,
        onAddClick = onAddClick,
        onQueryChange = viewModel::updateQuery,
        snackbarEvent = snackbarEvent,
        onSnackbarShown = onSnackbarShown,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onFoodLogClick: (Long) -> Unit,
    onAddClick: () -> Unit,
    onQueryChange: (String) -> Unit,
    snackbarEvent: HomeSnackbarEvent?,
    onSnackbarShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarMessage = when (snackbarEvent) {
        HomeSnackbarEvent.Saved -> stringResource(R.string.food_log_saved)
        HomeSnackbarEvent.Deleted -> stringResource(R.string.food_log_deleted)
        null -> null
    }

    LaunchedEffect(snackbarEvent) {
        snackbarMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            onSnackbarShown()
        }
    }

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
                title = {
                    Text(
                        text = stringResource(R.string.home_title),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(
                        R.string.add_food_log
                    )
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        var searchValue by rememberSaveable(
            stateSaver = TextFieldValue.Saver
        ) {
            mutableStateOf(TextFieldValue())
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = MaterialTheme.spacing.lg,
                top = MaterialTheme.spacing.lg,
                end = MaterialTheme.spacing.lg,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(
                MaterialTheme.spacing.md
            )
        ) {
            if (uiState.isNoResult || uiState.isContent) {
                item {
                    FoodLogSearchBar(
                        value = searchValue,
                        onValueChange = { value ->
                            searchValue = value
                            onQueryChange(value.text)
                        }
                    )
                }

                item {
                    Text(
                        modifier = Modifier
                            .padding(horizontal = MaterialTheme.spacing.sm),
                        text = if (uiState.query.isBlank()) {
                            stringResource(
                                R.string.food_log_count,
                                uiState.totalCount
                            )
                        } else {
                            stringResource(
                                R.string.food_log_search_result_count,
                                uiState.resultCount,
                                uiState.totalCount
                            )
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            foodLogContent(
                contentState = uiState.contentState,
                onFoodLogClick = onFoodLogClick
            )
        }
    }
}

private fun LazyListScope.foodLogContent(
    contentState: HomeContentState,
    onFoodLogClick: (Long) -> Unit
) {
    when (contentState) {
        HomeContentState.Loading -> {
            item {
                Box(
                    modifier = Modifier.fillParentMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        HomeContentState.Empty -> {
            item {
                EmptyState()
            }
        }

        HomeContentState.NoResult -> {
            item {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = MaterialTheme.spacing.lg)
                        .padding(horizontal = MaterialTheme.spacing.sm),
                    text = stringResource(R.string.no_search_result),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
            }
        }

        is HomeContentState.Content -> {
            items(
                items = contentState.foodLogs,
                key = { it.id }
            ) { foodLog ->
                FoodLogItem(
                    foodLog = foodLog,
                    onClick = {
                        onFoodLogClick(foodLog.id)
                    }
                )
            }
        }
    }
}

@ThemePreview
@Composable
private fun HomeScreenPreview() {
    FoodLogTheme {
        HomeScreen(
            uiState = HomeUiState(
                contentState = HomeContentState.Content(
                    foodLogs = previewFoodLogs
                ),
                totalCount = previewFoodLogs.size,
                resultCount = previewFoodLogs.size
            ),
            onFoodLogClick = {},
            onAddClick = {},
            onQueryChange = {},
            snackbarEvent = null,
            onSnackbarShown = {}
        )
    }
}

@ThemePreview
@Composable
private fun HomeScreenEmptyPreview() {
    FoodLogTheme {
        HomeScreen(
            uiState = HomeUiState(
                contentState = HomeContentState.Empty
            ),
            onFoodLogClick = {},
            onAddClick = {},
            onQueryChange = {},
            snackbarEvent = null,
            onSnackbarShown = {}
        )
    }
}

@ThemePreview
@Composable
private fun HomeScreenSearchNoResultPreview() {
    FoodLogTheme {
        HomeScreen(
            uiState = HomeUiState(
                query = "ラーメン",
                contentState = HomeContentState.NoResult,
                totalCount = previewFoodLogs.size,
                resultCount = 0
            ),
            onFoodLogClick = {},
            onAddClick = {},
            onQueryChange = {},
            snackbarEvent = null,
            onSnackbarShown = {}
        )
    }
}

@ThemePreview
@Composable
private fun HomeScreenLoadingPreview() {
    FoodLogTheme {
        HomeScreen(
            uiState = HomeUiState(),
            onFoodLogClick = {},
            onAddClick = {},
            onQueryChange = {},
            snackbarEvent = null,
            onSnackbarShown = {}
        )
    }
}
