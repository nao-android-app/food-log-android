package com.example.foodlog.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.foodlog.model.FoodLogUiModel
import com.example.foodlog.ui.theme.spacing

@Composable
fun FoodLogItem(
    foodLog: FoodLogUiModel,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(MaterialTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(
                MaterialTheme.spacing.xs
            )
        ) {
            Text(
                text = foodLog.storeName,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = foodLog.visitedDate,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = buildRatingText(foodLog.rating),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

private fun buildRatingText(
    rating: Int
): String {
    return buildString {
        repeat(rating) {
            append("★")
        }
        repeat(5 - rating) {
            append("☆")
        }
    }
}