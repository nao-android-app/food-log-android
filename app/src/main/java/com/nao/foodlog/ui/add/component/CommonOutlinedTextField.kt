package com.nao.foodlog.ui.add.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.nao.foodlog.ui.theme.FoodLogTheme
import com.nao.foodlog.ui.theme.spacing

@Composable
fun CommonOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    readOnly: Boolean = false,
    label: String,
    placeholder: String = "",
    trailingIcon: @Composable (() -> Unit)? = null,
    supportingText: String = "",
    isError: Boolean = false,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                if (isError && supportingText.isNotBlank()) {
                    error(supportingText)
                }
            },
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        placeholder = {
            if (placeholder.isNotBlank()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        trailingIcon = trailingIcon,
        readOnly = readOnly,
        supportingText = if (supportingText.isBlank()) {
            null
        } else {
            {
                Text(
                    text = supportingText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        isError = isError,
        minLines = minLines,
        interactionSource = interactionSource
    )
}

@Preview(showBackground = true)
@Composable
private fun CommonOutlinedTextFieldPreview() {
    FoodLogTheme {
        CommonOutlinedTextField(
            value = "",
            onValueChange = {},
            modifier = Modifier.padding(MaterialTheme.spacing.md),
            label = "店舗名",
            placeholder = "店舗名を入力"
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CommonOutlinedTextFieldInputPreview() {
    FoodLogTheme {
        CommonOutlinedTextField(
            value = "カフェ青空",
            onValueChange = {},
            modifier = Modifier.padding(MaterialTheme.spacing.md),
            label = "店舗名",
            placeholder = "店舗名を入力"
        )
    }
}
