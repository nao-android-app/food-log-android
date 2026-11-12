
package com.nao.foodlog.ui.add.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nao.foodlog.R
import com.nao.foodlog.ui.theme.FoodLogTheme
import com.nao.foodlog.ui.theme.RatingColor
import com.nao.foodlog.ui.theme.spacing

@Composable
fun RatingSelector(
    rating: Int,
    onRatingChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.rating),
            modifier = Modifier.padding(
                horizontal = MaterialTheme.spacing.xs
            ),
            style = MaterialTheme.typography.bodyMedium
        )

        repeat(5) { index ->
            val star = index + 1
            val isSelected = rating == star
            val starDescription = stringResource(
                R.string.rating_star,
                star
            )
            IconButton(
                onClick = {
                    onRatingChanged(star)
                },
                modifier = Modifier.semantics {
                    contentDescription = starDescription
                    selected = isSelected
                }
            ) {
                Icon(
                    modifier = Modifier.size(36.dp),
                    imageVector = if (star <= rating) {
                        Icons.Filled.Star
                    } else {
                        Icons.Outlined.Star
                    },
                    contentDescription = null,
                    tint = if (star <= rating) {
                        RatingColor
                    } else {
                        MaterialTheme.colorScheme.outline
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RatingSelectorPreview() {
    FoodLogTheme {
        RatingSelector(
            rating = 3,
            onRatingChanged = {}
        )
    }
}
