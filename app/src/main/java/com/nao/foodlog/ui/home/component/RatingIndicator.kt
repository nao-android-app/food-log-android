package com.nao.foodlog.ui.home.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nao.foodlog.R
import com.nao.foodlog.ui.theme.FoodLogTheme
import com.nao.foodlog.ui.theme.RatingColor

@Composable
fun RatingIndicator(
    rating: Int,
    modifier: Modifier = Modifier
) {
    val description = stringResource(
        R.string.food_log_item_rating_description,
        rating
    )
    Row(
        modifier = modifier.semantics {
            contentDescription = description
        }
    ) {
        repeat(5) { index ->
            Icon(
                imageVector = if (index < rating) {
                    Icons.Filled.Star
                } else {
                    Icons.Outlined.Star
                },
                contentDescription = null,
                tint = if (index < rating) {
                    RatingColor
                } else {
                    MaterialTheme.colorScheme.outline
                },
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RatingIndicatorPreview() {
    FoodLogTheme {
        RatingIndicator(
            rating = 3
        )
    }
}
