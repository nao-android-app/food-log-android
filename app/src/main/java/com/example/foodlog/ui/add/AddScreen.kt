package com.example.foodlog.ui.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.foodlog.R
import com.example.foodlog.ui.theme.FoodLogTheme
import com.example.foodlog.ui.theme.spacing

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
            OutlinedTextField(
                value = storeName,
                onValueChange = { storeName = it },
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(stringResource(R.string.store_name))
                },
                placeholder = {
                    Text(stringResource(R.string.store_name_placeholder))
                }
            )

            OutlinedTextField(
                value = visitDate,
                onValueChange = { visitDate = it },
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(stringResource(R.string.visit_date))
                },
                placeholder = {
                    Text(stringResource(R.string.visit_date_placeholder))
                }
            )

            OutlinedTextField(
                value = rating,
                onValueChange = { rating = it },
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(stringResource(R.string.rating))
                }
            )

            OutlinedTextField(
                value = memo,
                onValueChange = { memo = it },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                label = {
                    Text(stringResource(R.string.memo))
                },
                placeholder = {
                    Text(stringResource(R.string.memo_placeholder))
                }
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
