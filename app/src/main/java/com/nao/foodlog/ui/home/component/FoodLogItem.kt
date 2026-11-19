package com.nao.foodlog.ui.home.component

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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nao.foodlog.R
import com.nao.foodlog.ui.component.CategoryChip
import com.nao.foodlog.ui.component.RatingIndicator
import com.nao.foodlog.ui.home.FoodLogUiModel
import com.nao.foodlog.ui.home.previewFoodLogs
import com.nao.foodlog.ui.theme.FoodLogTheme
import com.nao.foodlog.ui.theme.ThemePreview
import com.nao.foodlog.ui.theme.spacing

@Composable
fun FoodLogItem(
    foodLog: FoodLogUiModel,
    modifier: Modifier = Modifier
) {
    val contentDescription = foodLog.toContentDescription()
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                this.contentDescription = contentDescription
            },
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
                    R.string.food_log_item_category_description,
                    it
                )
            )
        }

        append(
            stringResource(
                R.string.food_log_item_rating_description,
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
            modifier = Modifier.padding(MaterialTheme.spacing.lg),
        )
    }
}

@ThemePreview
@Composable
private fun FoodLogItemLongStoreNamePreview() {
    FoodLogTheme {
        FoodLogItem(
            foodLog = previewFoodLogs.first().copy(
                storeName = "九州産直地鶏と朝獲れ鮮魚 厳選本格焼酎＆日本酒処 " +
                        "炭火焼鳥と創作和食の店 魚鶏屋渋谷マークシティ前店",
                memo = ""
            ),
            modifier = Modifier.padding(MaterialTheme.spacing.lg),
        )
    }
}

@ThemePreview
@Composable
private fun FoodLogItemLongMemoPreview() {
    FoodLogTheme {
        FoodLogItem(
            foodLog = previewFoodLogs.first().copy(
                memo = "友人と訪問。食券機は現金のみ支払い可能。" +
                        "30分ほど並んだので開店前が狙い目。"
            ),
            modifier = Modifier.padding(MaterialTheme.spacing.lg)
        )
    }
}
