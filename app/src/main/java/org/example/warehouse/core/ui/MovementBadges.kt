package org.example.warehouse.core.ui

import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable
import org.example.warehouse.core.theme.Blue100
import org.example.warehouse.core.theme.Blue700
import org.example.warehouse.core.theme.Gray100
import org.example.warehouse.core.theme.Gray600
import org.example.warehouse.core.theme.Green100
import org.example.warehouse.core.theme.Green700
import org.example.warehouse.core.theme.Red100
import org.example.warehouse.core.theme.Red500
import org.example.warehouse.core.theme.Red700
import org.example.warehouse.core.theme.Yellow100
import org.example.warehouse.core.theme.Yellow700

fun movementBadgeColors(code: String?): Pair<androidx.compose.ui.graphics.Color, androidx.compose.ui.graphics.Color> =
    when (code) {
        "incoming" -> Green100 to Green700
        "outgoing" -> Blue100 to Blue700
        "write-off" -> Red100 to Red700
        "inventory_adjustment" -> Gray100 to Gray600
        else -> Gray100 to Gray600
    }

fun movementTypeLabel(code: String?): String = when (code) {
    "incoming" -> "Приход"
    "outgoing" -> "Расход"
    "write-off" -> "Списание"
    "inventory_adjustment" -> "Корректировка"
    else -> code ?: "—"
}

@Composable
fun SyncStatusBadge(status: org.example.warehouse.data.sync.SyncStatus, modifier: Modifier = Modifier) {
    when (status) {
        org.example.warehouse.data.sync.SyncStatus.PENDING -> AppBadge("Ожидает синхронизации", Yellow100, Yellow700, modifier)
        org.example.warehouse.data.sync.SyncStatus.ERROR -> AppBadge("Ошибка отправки", Red100, Red700, modifier)
        org.example.warehouse.data.sync.SyncStatus.SYNCED -> Unit
    }
}
