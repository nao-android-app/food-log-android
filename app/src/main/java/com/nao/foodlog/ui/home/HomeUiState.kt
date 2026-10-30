package com.nao.foodlog.ui.home

data class HomeUiState(
    val query: String = "",
    val contentState: HomeContentState = HomeContentState.Loading,
    val totalCount: Int = 0,
    val resultCount: Int = 0
) {
    val isNoResult: Boolean
        get() = contentState == HomeContentState.NoResult

    val isContent: Boolean
        get() = contentState is HomeContentState.Content
}
