package com.nao.foodlog.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.nao.foodlog.R
import com.nao.foodlog.data.local.entity.FoodLogUiModel
import com.nao.foodlog.ui.theme.spacing

@Composable
fun FoodLogItem(
    foodLog: FoodLogUiModel,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "${foodLog.storeName}の記録"
            }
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
                text = stringResource(
                    R.string.food_log_rating,
                    foodLog.rating
                ),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
