package org.example.warehouse.core.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun AppTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    isPassword: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true,
    minLines: Int = 1,
    enabled: Boolean = true,
    placeholder: String? = null,
) {
    Column(modifier = modifier) {
        if (label.isNotEmpty()) {
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }
        var passwordVisible by remember { mutableStateOf(false) }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = singleLine,
            minLines = minLines,
            isError = error != null,
            visualTransformation = if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = keyboardOptions,
            placeholder = placeholder?.let {
                { Text(it, color = MaterialTheme.colorScheme.outline) }
            },
            shape = MaterialTheme.shapes.small,
            textStyle = MaterialTheme.typography.bodySmall,

            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = if (passwordVisible) "Скрыть пароль" else "Показать пароль",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                null
            },
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                focusedBorderColor = org.example.warehouse.core.theme.Blue500,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                errorBorderColor = org.example.warehouse.core.theme.Red500,
            ),
        )
        if (error != null) {
            Text(
                error,
                style = MaterialTheme.typography.labelSmall,
                color = org.example.warehouse.core.theme.Red500,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

data class DropdownItem(val id: Long, val label: String)

@Composable
fun AppDropdown(
    label: String,
    items: List<DropdownItem>,
    selectedId: Long?,
    onSelect: (Long) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    enabled: Boolean = true,
    placeholder: String = "— Выберите —",
) {
    Column(modifier = modifier) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        var expanded by remember { mutableStateOf(false) }
        val selected = items.firstOrNull { it.id == selectedId }

        var fieldWidth by remember { mutableStateOf(0) }
        Box(
            modifier = Modifier.onSizeChanged { fieldWidth = it.width },
        ) {
            OutlinedTextField(
                value = selected?.label ?: "",
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
                isError = error != null,
                shape = MaterialTheme.shapes.small,
                textStyle = MaterialTheme.typography.bodySmall,
                placeholder = { Text(placeholder, color = MaterialTheme.colorScheme.outline) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = org.example.warehouse.core.theme.Blue500,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    errorBorderColor = org.example.warehouse.core.theme.Red500,
                ),
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(enabled = enabled) { expanded = !expanded },
            )
            androidx.compose.material3.DropdownMenu(
                expanded = expanded && enabled,
                onDismissRequest = { expanded = false },
                modifier = Modifier.width(with(LocalDensity.current) { fieldWidth.toDp() }),
            ) {
                items.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(item.label, style = MaterialTheme.typography.bodySmall) },
                        onClick = {
                            onSelect(item.id)
                            expanded = false
                        },
                    )
                }
            }
        }
        if (error != null) {
            Text(
                error,
                style = MaterialTheme.typography.labelSmall,
                color = org.example.warehouse.core.theme.Red500,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
fun AppNumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
) {
    AppTextField(
        label = label,
        value = value,
        onValueChange = { text ->

            onValueChange(text.filter { it.isDigit() })
        },
        modifier = modifier,
        error = error,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
}

@Composable
fun RowSpacer(width: Int) {
    Box(modifier = Modifier.padding(start = width.dp))
}
