package com.nao.foodlog.ui.add.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.nao.foodlog.R
import com.nao.foodlog.ui.theme.FoodLogTheme
import com.nao.foodlog.ui.theme.ThemePreview
import com.nao.foodlog.ui.theme.spacing
import com.nao.foodlog.ui.util.formatDate
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

@Composable
fun VisitDateField(
    visitDate: Long,
    onDateSelected: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val formattedDate = formatDate(visitDate)
    var showDatePicker by remember { mutableStateOf(false) }

    val density = LocalDensity.current
    val labelOffset = with(density) {
        (MaterialTheme.typography.bodyLarge.fontSize / 2).toDp()
    }

    val interactionSource = remember {
        MutableInteractionSource()
    }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val focusRequester = remember { FocusRequester() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .focusable(interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClickLabel = stringResource(
                    R.string.visit_date_field_select
                ),
                role = Role.Button
            ) {
                focusRequester.requestFocus()
                showDatePicker = true
            }
            .padding(top = labelOffset)
    ) {
        val (borderWidth, borderColor) = if (isFocused) {
            2.dp to MaterialTheme.colorScheme.primary
        } else {
            1.dp to MaterialTheme.colorScheme.outline
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = borderWidth,
                    color = borderColor,
                    shape = RoundedCornerShape(4.dp)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formattedDate,
                    modifier = Modifier.padding(
                        horizontal = MaterialTheme.spacing.lg
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyLarge
                )

                Icon(
                    contentDescription = null,
                    imageVector = Icons.Default.DateRange,
                    modifier = Modifier.padding(
                        end = MaterialTheme.spacing.md
                    ),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text(
            text = stringResource(R.string.visit_date),
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 12.dp, y = -labelOffset)
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 4.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = if (isFocused) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = toDatePickerMillis(visitDate)
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            onDateSelected(it)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePicker = false }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

/**
 * アプリ内の日付（システムタイムゾーンの0時）を、
 * DatePickerが扱うUTC基準のミリ秒に変換する。
 */
private fun toDatePickerMillis(visitDate: Long) =
    Instant.ofEpochMilli(visitDate)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()

@ThemePreview
@Composable
private fun VisitDateFieldPreview() {
    FoodLogTheme {
        Surface {
            VisitDateField(
                visitDate = System.currentTimeMillis(),
                onDateSelected = {},
                modifier = Modifier.padding(MaterialTheme.spacing.lg)
            )
        }
    }
}
