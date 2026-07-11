package com.nao.foodlog.ui.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.nao.foodlog.R
import com.nao.foodlog.ui.component.CommonOutlinedTextField
import com.nao.foodlog.ui.theme.FoodLogTheme
import com.nao.foodlog.ui.theme.spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddScreen(
    modifier: Modifier = Modifier
) {
    var storeName by remember { mutableStateOf("") }
    var visitDate by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf("") }
    var memo by remember { mutableStateOf("") }

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        stringResource(R.string.add_title)
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(MaterialTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(
                MaterialTheme.spacing.md
            )
        ) {
            CommonOutlinedTextField(
                value = storeName,
                onValueChange = { storeName = it },
                label = stringResource(R.string.store_name),
                placeholder = stringResource(R.string.store_name_placeholder)
            )

            CommonOutlinedTextField(
                value = visitDate,
                onValueChange = { visitDate = it },
                label = stringResource(R.string.visit_date),
                placeholder = stringResource(R.string.visit_date_placeholder)
            )

            CommonOutlinedTextField(
                value = rating,
                onValueChange = { rating = it },
                label = stringResource(R.string.rating),
                placeholder = stringResource(R.string.rating_placeholder)
            )

            CommonOutlinedTextField(
                value = memo,
                onValueChange = { memo = it },
                label = stringResource(R.string.memo),
                placeholder = stringResource(R.string.memo_placeholder),
                minLines = 4
            )

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {}
            ) {
                Text(
                    stringResource(R.string.save)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddScreenPreview() {
    FoodLogTheme {
        AddScreen()
    }
}
