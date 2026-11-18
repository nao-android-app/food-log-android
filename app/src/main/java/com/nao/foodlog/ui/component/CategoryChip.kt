package com.nao.foodlog.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nao.foodlog.ui.model.CategoryType
import com.nao.foodlog.ui.theme.FoodLogTheme
import com.nao.foodlog.ui.theme.ThemePreview
import com.nao.foodlog.ui.theme.spacing

@Composable
fun SelectableCategoryChip(
    category: CategoryType,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isShowIcon: Boolean = true
) {
    CategoryChip(
        modifier = modifier.selectable(
            selected = isSelected,
            role = Role.RadioButton,
            onClick = onClick
        ),
        category = category,
        isShowIcon = isShowIcon,
        isSelected = isSelected
    )
}

@Composable
fun CategoryChip(
    modifier: Modifier = Modifier,
    category: CategoryType,
    isShowIcon: Boolean,
    isSelected: Boolean = true
) {
    val labelPadding = if (isShowIcon) 8.dp else 6.dp
    val shape = RoundedCornerShape(if (isShowIcon) 8.dp else 6.dp)
    val (backgroundColor, contentColor) = if (isSelected) {
        category.backgroundColor to category.contentColor
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.3f) to
                MaterialTheme.colorScheme.onBackground
    }
    Row(
        modifier = modifier
            .background(
                color = backgroundColor,
                shape = shape
            )
            .padding(labelPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)
    ) {
        if (isShowIcon) {
            Icon(
                imageVector = category.icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
        }

        Text(
            text = stringResource(category.labelResId),
            color = contentColor,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@ThemePreview
@Composable
private fun CategoryChipPreviewWithIcon() {
    FoodLogTheme {
        Surface {
            Row(
                modifier = Modifier.padding(MaterialTheme.spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)
            ) {
                CategoryType.entries.forEach { category ->
                    CategoryChip(
                        category = category,
                        isShowIcon = true,
                        isSelected = category == CategoryType.OTHER
                    )
                }
            }
        }
    }
}

@ThemePreview
@Composable
private fun CategoryChipPreviewWithoutIcon() {
    FoodLogTheme {
        Surface {
            CategoryChip(
                modifier = Modifier.padding(MaterialTheme.spacing.sm),
                category = CategoryType.CAFE,
                isShowIcon = false
            )
        }
    }
}
