package com.nao.foodlog.ui.home.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nao.foodlog.R
import com.nao.foodlog.ui.theme.FoodLogTheme
import com.nao.foodlog.ui.theme.ThemePreview
import com.nao.foodlog.ui.theme.spacing

@Composable
fun EmptyState(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 60.dp)
            .padding(horizontal = MaterialTheme.spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)
    ) {
        val emptyStateImage = if (isSystemInDarkTheme()) {
            R.drawable.ic_empty_state_dark
        } else {
            R.drawable.ic_empty_state_light
        }
        Image(
            painter = painterResource(emptyStateImage),
            contentDescription = null,
            modifier = Modifier.width(260.dp)
        )

        Text(
            text = stringResource(R.string.empty_state_title),
            modifier = Modifier.padding(
                top = MaterialTheme.spacing.lg
            ),
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = stringResource(R.string.empty_state_message),
            modifier = Modifier
                .defaultMinSize(minWidth = 260.dp)
                .background(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(
                    vertical = MaterialTheme.spacing.md,
                    horizontal = MaterialTheme.spacing.xl
                ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@ThemePreview
@Composable
private fun EmptyStatePreview() {
    FoodLogTheme {
        Surface(
            modifier = Modifier.fillMaxSize()
        ) {
            EmptyState()
        }
    }
}
