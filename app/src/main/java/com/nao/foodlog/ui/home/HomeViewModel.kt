package com.nao.foodlog.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nao.foodlog.data.local.entity.FoodLog
import com.nao.foodlog.data.repository.FoodLogRepository
import com.nao.foodlog.data.search.normalizeSearchQuery
import com.nao.foodlog.ui.mapper.toUiModel
import com.nao.foodlog.ui.model.FoodLogUiModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlin.time.Duration.Companion.milliseconds

class HomeViewModel(
    private val repository: FoodLogRepository
) : ViewModel() {

    private val query = MutableStateFlow("")

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    val uiState = combine(
        repository.getAll(),
        query
            .debounce(300L.milliseconds)
            .flatMapLatest { query ->
                repository.search(
                    // 表記揺れを吸収した検索条件でデータベースから検索する
                    normalizeSearchQuery(query)
                ).map { foodLogs ->
                    // UIには入力した文字列をそのまま表示するため、正規化前のqueryを保持する
                    query to foodLogs
                }
            }
    ) { allFoodLogs, (query, searchResult) ->
        HomeUiState(
            query = query,
            contentState = resolveContentState(
                query = query,
                allFoodLogs = allFoodLogs,
                foodLogs = searchResult.map { it.toUiModel() }
            ),
            totalCount = allFoodLogs.size,
            resultCount = searchResult.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    fun updateQuery(value: String) {
        query.update { value }
    }

    private fun resolveContentState(
        query: String,
        allFoodLogs: List<FoodLog>,
        foodLogs: List<FoodLogUiModel>
    ): HomeContentState {
        return when {
            allFoodLogs.isEmpty() && query.isBlank() -> {
                HomeContentState.Empty
            }

            foodLogs.isEmpty() -> {
                HomeContentState.NoResult
            }

            else -> {
                HomeContentState.Content(foodLogs)
            }
        }
    }
}
