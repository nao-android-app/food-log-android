package com.nao.foodlog.ui.common

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role

fun Modifier.accessibleClickable(
    contentDescription: String,
    onClickLabel: String? = null,
    onClick: () -> Unit
): Modifier = clearAndSetSemantics {
    this.contentDescription = contentDescription
    role = Role.Button
    onClick(label = onClickLabel) {
        onClick()
        true
    }
}
