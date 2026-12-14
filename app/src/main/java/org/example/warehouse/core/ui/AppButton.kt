package org.example.warehouse.core.ui

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.example.warehouse.core.theme.Blue600
import org.example.warehouse.core.theme.Blue700
import org.example.warehouse.core.theme.Gray200
import org.example.warehouse.core.theme.Gray300
import org.example.warehouse.core.theme.Gray600
import org.example.warehouse.core.theme.Gray800
import org.example.warehouse.core.theme.Red600
import org.example.warehouse.core.theme.Red700
import org.example.warehouse.core.theme.White

enum class ButtonVariant { PRIMARY, SECONDARY, DANGER, GHOST }

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.PRIMARY,
    enabled: Boolean = true,
) {
    val colors = when (variant) {
        ButtonVariant.PRIMARY -> ButtonDefaults.buttonColors(
            containerColor = Blue600,
            contentColor = White,
        )
        ButtonVariant.SECONDARY -> ButtonDefaults.buttonColors(
            containerColor = Gray200,
            contentColor = Gray800,
        )
        ButtonVariant.DANGER -> ButtonDefaults.buttonColors(
            containerColor = Red600,
            contentColor = White,
        )
        ButtonVariant.GHOST -> ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Gray600,
        )
    }
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 44.dp),
        enabled = enabled,
        colors = colors,
        shape = MaterialTheme.shapes.small,
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            hoveredElevation = 0.dp,
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = 16.dp, vertical = 8.dp,
        ),
    ) {
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun AppTextLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Blue600,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.padding(0.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
    ) {
        Text(text, color = color, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun secondaryDisabledContainerColor(): Color = Gray300
