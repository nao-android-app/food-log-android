package com.nao.foodlog.ui.add

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nao.foodlog.R
import com.nao.foodlog.ui.theme.FoodLogTheme
import com.nao.foodlog.ui.theme.spacing

@Composable
fun RatingField(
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
            modifier = Modifier.padding(horizontal = MaterialTheme.spacing.xs),
            style = MaterialTheme.typography.bodyMedium
        )

        repeat(5) { index ->
            val star = index + 1

            IconButton(
                onClick = {
                    onRatingChanged(star)
                }
            ) {
                Icon(
                    modifier = Modifier.size(36.dp),
                    imageVector = if (star <= rating) {
                        Icons.Filled.Star
                    } else {
                        Icons.Outlined.Star
                    },
                    contentDescription = stringResource(R.string.rating_star, star),
                    tint = if (star <= rating) {
                        MaterialTheme.colorScheme.secondary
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
private fun RatingFieldPreview() {
    FoodLogTheme {
        RatingField(
            rating = 3,
            onRatingChanged = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.spacing.lg),
        )
    }
}
