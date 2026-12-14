package org.example.warehouse.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.warehouse.core.theme.Overlay
import org.example.warehouse.core.theme.Red500
import org.example.warehouse.core.theme.White

@Composable
fun AppModal(
    title: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,

    fullScreen: Boolean = false,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Box(
        modifier = if (fullScreen) {
            Modifier.fillMaxSize()
        } else {
            Modifier
                .fillMaxSize()
                .background(Overlay)
                .padding(16.dp)
        },
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = if (fullScreen) {
                modifier.fillMaxSize()
            } else {
                modifier.widthIn(max = 420.dp)
            },
            shape = if (fullScreen) RoundedCornerShape(0.dp) else RoundedCornerShape(8.dp),
            color = White,
        ) {
            if (fullScreen) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ModalHeader(title, onClose)
                    content()
                }
            } else {
                Column(Modifier.padding(24.dp)) {
                    ModalHeader(title, onClose)
                    content()
                }
            }
        }
    }
}

@Composable
private fun ModalHeader(title: String, onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        IconButton(onClick = onClose) {
            Icon(
                Icons.Filled.Close,
                contentDescription = "Закрыть",
                tint = org.example.warehouse.core.theme.Gray400,
            )
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    danger: Boolean = true,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Overlay)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 360.dp),
            shape = RoundedCornerShape(8.dp),
            color = White,
        ) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = Red500)
                    Text(title, style = MaterialTheme.typography.titleMedium)
                }
                Text(message, style = MaterialTheme.typography.bodySmall, color = org.example.warehouse.core.theme.Gray600)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppButton("Отмена", onDismiss, variant = ButtonVariant.SECONDARY)
                    AppButton(confirmText, onConfirm, modifier = Modifier.padding(start = 8.dp),
                        variant = if (danger) ButtonVariant.DANGER else ButtonVariant.PRIMARY)
                }
            }
        }
    }
}
