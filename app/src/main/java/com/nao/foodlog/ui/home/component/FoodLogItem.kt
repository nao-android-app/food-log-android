package com.nao.foodlog.ui.home.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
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
                overflow = TextOverflow.Ellipsis,
                maxLines = 2,
                style = MaterialTheme.typography.titleMedium
            )
            RatingIndicator(
                rating = foodLog.rating
            )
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

@ThemePreview
@Composable
private fun FoodLogItemPreview() {
    FoodLogTheme {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.padding(MaterialTheme.spacing.lg)
        ) {
            FoodLogItem(
                foodLog = previewFoodLogs.first()
            )
        }
    }
}

@ThemePreview
@Composable
private fun FoodLogItemLongStoreNamePreview() {
    FoodLogTheme {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.padding(MaterialTheme.spacing.lg)
        ) {
            FoodLogItem(
                foodLog = previewFoodLogs.first().copy(
                    storeName = "九州産直地鶏と朝獲れ鮮魚 厳選本格焼酎＆日本酒処 " +
                            "炭火焼鳥と創作和食の店 魚鶏屋渋谷マークシティ前店",
                    memo = ""
                )
            )
        }
    }
}

@ThemePreview
@Composable
private fun FoodLogItemLongMemoPreview() {
    FoodLogTheme {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.padding(MaterialTheme.spacing.lg)
        ) {
            FoodLogItem(
                foodLog = previewFoodLogs.first().copy(
                    memo = "友人と訪問。食券機は現金のみ支払い可能。" +
                            "30分ほど並んだので回転前が狙い目。"
                )
            )
        }
    }
}
