package com.nao.foodlog.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nao.foodlog.R
import com.nao.foodlog.data.local.AppDatabase
import com.nao.foodlog.data.repository.FoodLogRepository
import com.nao.foodlog.ui.theme.FoodLogTheme
import com.nao.foodlog.ui.theme.spacing

@Composable
fun HomeRoute(
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val database = remember {
        AppDatabase.getDatabase(context)
    }

    val repository = remember {
        FoodLogRepository(database.foodLogDao())
    }

    val viewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(repository)
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onAddClick = onAddClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.home_title)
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
        var query by remember {
            mutableStateOf("")
        }
        val filteredFoodLogs = remember(
            uiState.foodLogs,
            query
        ) {
            filterFoodLogs(
                foodLogs = uiState.foodLogs,
                query = query
            )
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
            if (uiState.foodLogs.isNotEmpty()) {
                item {
                    FoodLogSearchBar(
                        query = query,
                        onQueryChange = {
                            query = it
                        }
                    )
                }
            }

            foodLogContent(
                uiState = uiState,
                filteredFoodLogs = filteredFoodLogs
            )
        }
    }
}

private fun LazyListScope.foodLogContent(
    uiState: HomeUiState,
    filteredFoodLogs: List<FoodLogUiModel>
) {
    when {
        uiState.foodLogs.isEmpty() -> {
            item {
                EmptyState(
                    modifier = Modifier.fillParentMaxSize()
                )
            }
        }

        filteredFoodLogs.isEmpty() -> {
            item {
                Text(
                    text = stringResource(R.string.no_search_result),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        else -> {
            items(
                items = filteredFoodLogs,
                key = { it.id }
            ) {
                FoodLogItem(it)
            }
        }
    }
}

private fun filterFoodLogs(
    foodLogs: List<FoodLogUiModel>,
    query: String
): List<FoodLogUiModel> {
    if (query.isBlank()) {
        return foodLogs
    }

    return foodLogs.filter {
        it.storeName.contains(
            query,
            ignoreCase = true
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    FoodLogTheme {
        HomeScreen(
            uiState = HomeUiState(
                foodLogs = previewFoodLogs
            ),
            onAddClick = {}
        )
    }
}

@Preview
@Composable
private fun HomeScreenEmptyPreview() {
    FoodLogTheme {
        HomeScreen(
            uiState = HomeUiState(
                foodLogs = emptyList()
            ),
            onAddClick = {}
        )
    }
}
