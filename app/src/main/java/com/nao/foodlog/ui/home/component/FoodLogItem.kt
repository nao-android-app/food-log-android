package com.nao.foodlog.ui.home.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nao.foodlog.R
import com.nao.foodlog.ui.common.accessibleClickable
import com.nao.foodlog.ui.component.CategoryChip
import com.nao.foodlog.ui.component.RatingIndicator
import com.nao.foodlog.ui.model.FoodLogUiModel
import com.nao.foodlog.ui.preview.previewFoodLogs
import com.nao.foodlog.ui.theme.FoodLogTheme
import com.nao.foodlog.ui.theme.ThemePreview
import com.nao.foodlog.ui.theme.spacing

@Composable
fun FoodLogItem(
    foodLog: FoodLogUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentDescription = foodLog.toContentDescription()
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .accessibleClickable(
                contentDescription = contentDescription,
                onClick = onClick
            ),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 6.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(MaterialTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(
                MaterialTheme.spacing.xs
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)
            ) {
                Column(
                    modifier = Modifier.weight(weight = 1f),
                    verticalArrangement = Arrangement.spacedBy(
                        MaterialTheme.spacing.xs
                    )
                ) {
                    Text(
                        text = foodLog.storeName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    RatingIndicator(
                        rating = foodLog.rating
                    )
                }
                foodLog.category?.let { category ->
                    CategoryChip(
                        category = category,
                        isShowIcon = false
                    )
                }
            }

            Text(
                text = foodLog.visitedDate,
                style = MaterialTheme.typography.bodyMedium
            )
            if (foodLog.memo.isNotBlank()) {
                Text(
                    text = foodLog.memo,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun FoodLogUiModel.toContentDescription(): String {
    val categoryDescription = category?.let {
        stringResource(it.labelResId)
    }

    return buildString {
        append(
            stringResource(
                R.string.food_log_item_store_name_description,
                storeName
            )
        )

        categoryDescription?.let {
            append(
                stringResource(
                    R.string.food_log_category_description,
                    it
                )
            )
        }

        append(
            stringResource(
                R.string.food_log_rating_description,
                rating
            )
        )

        append(
            stringResource(
                R.string.food_log_item_visited_date_description,
                visitedDate
            )
        )

        if (memo.isNotBlank()) {
            append(
                stringResource(
                    R.string.food_log_item_memo_description,
                    memo
                )
            )
        }
    }
}

@ThemePreview
@Composable
private fun FoodLogItemPreview() {
    FoodLogTheme {
        FoodLogItem(
            foodLog = previewFoodLogs.first(),
            onClick = {},
            modifier = Modifier.padding(MaterialTheme.spacing.lg)
        )
    }
}

@ThemePreview
@Composable
private fun FoodLogItemLongStoreNamePreview() {
    FoodLogTheme {
        FoodLogItem(
            foodLog = previewFoodLogs[1],
            onClick = {},
            modifier = Modifier.padding(MaterialTheme.spacing.lg)
        )
    }
}

@ThemePreview
@Composable
private fun FoodLogItemLongMemoPreview() {
    FoodLogTheme {
        FoodLogItem(
            foodLog = previewFoodLogs[2],
            onClick = {},
            modifier = Modifier.padding(MaterialTheme.spacing.lg)
        )
    }
}
