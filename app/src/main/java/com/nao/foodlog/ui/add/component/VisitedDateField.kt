package com.nao.foodlog.ui.add.component

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import com.nao.foodlog.R
import com.nao.foodlog.ui.common.accessibleClickable
import com.nao.foodlog.ui.util.formatDate
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

@Composable
fun VisitDateField(
    visitDate: Long,
    onDateSelected: (Long) -> Unit
) {
    val formattedDate = formatDate(visitDate)
    var showDatePicker by remember { mutableStateOf(false) }

    CommonOutlinedTextField(
        value = formattedDate,
        onValueChange = {},
        label = stringResource(R.string.visit_date),
        modifier = Modifier
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(
                        pass = PointerEventPass.Initial
                    )
                    val upEvent = waitForUpOrCancellation(
                        pass = PointerEventPass.Initial
                    )
                    if (upEvent != null) {
                        showDatePicker = true
                    }
                }
            }
            .accessibleClickable(
                contentDescription = stringResource(
                    R.string.visit_date_field_description,
                    formattedDate
                ),
                onClickLabel = stringResource(
                    R.string.visit_date_field_select
                ),
                onClick = { showDatePicker = true }
            ),
        trailingIcon = {
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = null
            )
        },
        readOnly = true,
    )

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
                    onClick = {
                        showDatePicker = false
                    }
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
