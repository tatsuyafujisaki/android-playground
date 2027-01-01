package com.github.tatsuyafujisaki.androidplayground.ui.compose

import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> DropdownMenuExample(
    options: List<T>,
    selectedValue: String,
    onClick: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val textFieldState = rememberTextFieldState(initialText = selectedValue)

    LaunchedEffect(selectedValue) {
        if (textFieldState.text.toString() != selectedValue) {
            textFieldState.setTextAndPlaceCursorAtEnd(selectedValue)
        }
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier,
    ) {
        TextField(
            state = textFieldState,
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            readOnly = true,
            lineLimits = TextFieldLineLimits.SingleLine,
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded,
                )
            },
            colors = ExposedDropdownMenuDefaults.textFieldColors(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                // Close the menu when you click outside the menu.
                expanded = false
            },
        ) {
            for (option in options) {
                DropdownMenuItem(
                    text = { Text(option.toString()) },
                    onClick = {
                        onClick(option)
                        // Close the menu when you click the menu item.
                        expanded = false
                    },
                )
            }
        }
    }
}

@Preview
@Composable
private fun DropdownMenuExamplePreview() {
    DropdownMenuExample(
        options = listOf("Bacon", "Lettuce", "Tomato"),
        selectedValue = "Bacon",
        onClick = {},
    )
}
