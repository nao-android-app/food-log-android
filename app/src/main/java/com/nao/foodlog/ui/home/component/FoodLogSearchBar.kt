package com.nao.foodlog.ui.home.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import com.nao.foodlog.R
import com.nao.foodlog.ui.theme.FoodLogTheme
import com.nao.foodlog.ui.theme.spacing

@Composable
fun FoodLogSearchBar(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = stringResource(
                    R.string.search_content_description
                )
            )
        },
        trailingIcon = {
            if (value.text.isNotEmpty()) {
                IconButton(
                    onClick = { onValueChange(TextFieldValue()) }
                ) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = stringResource(
                            R.string.search_clear_content_description
                        )
                    )
                }
            }
        },
        placeholder = {
            Text(
                text = stringResource(
                    R.string.search_hint
                )
            )
        },
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Search
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun FoodLogSearchBarPreview() {
    FoodLogTheme {
        FoodLogSearchBar(
            value = TextFieldValue(""),
            onValueChange = {},
            modifier = Modifier.padding(MaterialTheme.spacing.md)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FoodLogSearchBarInputPreview() {
    FoodLogTheme {
        FoodLogSearchBar(
            value = TextFieldValue("青空"),
            onValueChange = {},
            modifier = Modifier.padding(MaterialTheme.spacing.md)
        )
    }
}
