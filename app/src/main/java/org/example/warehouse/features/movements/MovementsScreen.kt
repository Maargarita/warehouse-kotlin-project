package org.example.warehouse.features.movements

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.example.warehouse.core.theme.Blue500
import org.example.warehouse.core.theme.Blue600
import org.example.warehouse.core.theme.Gray200
import org.example.warehouse.core.theme.Gray400
import org.example.warehouse.core.theme.Gray600
import org.example.warehouse.core.theme.White
import org.example.warehouse.core.theme.Yellow700
import org.example.warehouse.core.ui.AppBadge
import org.example.warehouse.core.ui.AppButton
import org.example.warehouse.core.ui.EmptyState
import org.example.warehouse.core.ui.formatDateTime
import org.example.warehouse.core.ui.FilterChipRow
import org.example.warehouse.core.ui.LoadingIndicator
import org.example.warehouse.core.ui.SyncStatusBadge
import org.example.warehouse.core.ui.movementBadgeColors
import org.example.warehouse.core.ui.movementTypeLabel
import org.example.warehouse.data.local.MovementEntity
import org.example.warehouse.data.sync.SyncStatus
import org.example.warehouse.features.products.formatQty

@Composable
fun MovementsScreen(
    user: org.example.warehouse.data.session.UserSession?,
    isOnline: Boolean,
    scannedBarcode: String,
    onScanHandled: () -> Unit,
    onScan: () -> Unit,
    onLogout: () -> Unit,
    openNewOperation: Boolean,
    newOperationBarcode: String = "",
    onOpenHandled: () -> Unit,
    viewModel: MovementsViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(scannedBarcode) {
        if (scannedBarcode.isNotBlank()) {
            viewModel.onScannedBarcode(scannedBarcode)
            onScanHandled()
        }
    }

    LaunchedEffect(openNewOperation) {
        if (openNewOperation) {
            if (newOperationBarcode.isNotBlank()) {
                viewModel.openFormWithBarcode(newOperationBarcode)
            } else {
                viewModel.openForm()
            }
            onOpenHandled()
        }
    }

    var selectedMovement by remember { mutableStateOf<MovementEntity?>(null) }

    Box(Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {

        AppButton(
            "+ Новая операция",
            viewModel::openForm,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = state.search,
            onValueChange = viewModel::onSearchChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Поиск по товару…", color = Gray400) },
            singleLine = true,
            shape = RoundedCornerShape(6.dp),
            textStyle = MaterialTheme.typography.bodySmall,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Blue500,
                unfocusedBorderColor = Gray200,
            ),
        )

        FilterChipRow(
            chips = state.types.map { it.code to it.name },
            selected = state.typeCode,
            onSelect = viewModel::onTypeFilter,
        )

        if (state.fromCache) {
            Text(
                "Автономный режим: показаны сохранённые данные",
                style = MaterialTheme.typography.labelSmall,
                color = Yellow700,
            )
        }

        if (state.loading) {
            LoadingIndicator()
        } else if (state.items.isEmpty()) {
            EmptyState("Операции не найдены")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                items(state.items, key = { it.movement_id }) { movement ->
                    MovementRow(movement, onClick = { selectedMovement = movement })
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppButton("Назад", viewModel::prevPage, enabled = state.page > 1,
                    variant = org.example.warehouse.core.ui.ButtonVariant.SECONDARY)
                Text(
                    "Стр. ${state.page} из ${state.totalPages}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Gray600,
                )
                AppButton("Далее", viewModel::nextPage, enabled = state.page < state.totalPages,
                    variant = org.example.warehouse.core.ui.ButtonVariant.SECONDARY)
            }
        }
    }

    if (state.showForm) {
        val formViewModel: MovementFormViewModel = viewModel()
        MovementFormModal(
            viewModel = formViewModel,
            initialBarcode = state.pendingBarcode,
            presetTypeCode = state.pendingTypeCode,
            onScan = onScan,
            onClose = {
                formViewModel.reset()
                viewModel.closeForm()
            },
            onSaved = {
                formViewModel.reset()
                viewModel.onSaved()
            },
        )
    }

    selectedMovement?.let { movement ->
        MovementDetailsModal(
            movement,
            onClose = { selectedMovement = null },
            onProductClick = viewModel::openProduct,
        )
    }

    state.productError?.let {
        org.example.warehouse.core.ui.AppModal(title = "Информация о товаре", onClose = viewModel::closeProduct) {
            Text(it, style = MaterialTheme.typography.bodySmall, color = Gray600)
        }
    }
    state.selectedProduct?.let { product ->
        org.example.warehouse.features.products.ProductInfoModal(
            product = product,
            stock = state.selectedStock,
            stockOffline = state.selectedStockOffline,
            onClose = viewModel::closeProduct,
            onScan = onScan,
            onNewOperation = {
                viewModel.closeProduct()
                viewModel.openForm()
            },
        )
    }
    }
}

@Composable
private fun MovementDetailsModal(
    movement: MovementEntity,
    onClose: () -> Unit,
    onProductClick: (Long) -> Unit,
) {
    val (container, content) = movementBadgeColors(movement.movement_code)
    org.example.warehouse.core.ui.AppModal(title = "Детали операции", onClose = onClose, fullScreen = true) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppBadge(movementTypeLabel(movement.movement_code), container, content)
                Text(
                    formatDateTime(movement.created_at),
                    style = MaterialTheme.typography.labelSmall,
                    color = Gray400,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Товар",
                    style = MaterialTheme.typography.bodySmall,
                    color = Gray600,
                    modifier = Modifier.width(DetailLabelWidth),
                )
                Text(
                    movement.product_name ?: "Товар #${movement.product_id}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Blue600,
                    modifier = Modifier.clickable { onProductClick(movement.product_id) },
                )
            }
            DetailRow("Склад", movement.warehouse_name ?: "Склад #${movement.warehouse_id}")
            DetailRow("Количество", formatQty(movement.quantity, null))
            movement.username?.let { DetailRow("Пользователь", it) }
            movement.notes?.let { DetailRow("Примечание", it) }
            if (movement.sync_status != SyncStatus.SYNCED.name) {
                SyncStatusBadge(
                    if (movement.sync_status == SyncStatus.PENDING.name) {
                        SyncStatus.PENDING
                    } else {
                        SyncStatus.ERROR
                    },
                )
            }
        }
    }
}

private val DetailLabelWidth = 160.dp

@Composable
private fun DetailRow(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = Gray600,
            modifier = Modifier.width(DetailLabelWidth),
        )
        Text(value, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun MovementRow(movement: MovementEntity, onClick: () -> Unit) {
    val (container, content) = movementBadgeColors(movement.movement_code)
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Gray200),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppBadge(movementTypeLabel(movement.movement_code), container, content)
                Text(
                    formatDateTime(movement.created_at),
                    style = MaterialTheme.typography.labelSmall,
                    color = Gray400,
                )
            }
            Text(
                movement.product_name ?: "Товар #${movement.product_id}",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                "Склад: ${movement.warehouse_name ?: movement.warehouse_id} · " +
                    "${formatQty(movement.quantity, null)}" +
                    (movement.username?.let { " · $it" } ?: ""),
                style = MaterialTheme.typography.labelSmall,
                color = Gray600,
            )
            movement.notes?.let {
                Text(it, style = MaterialTheme.typography.labelSmall, color = Gray400)
            }

            if (movement.sync_status != SyncStatus.SYNCED.name) {
                SyncStatusBadge(
                    if (movement.sync_status == SyncStatus.PENDING.name) {
                        SyncStatus.PENDING
                    } else {
                        SyncStatus.ERROR
                    },
                )
            }
        }
    }
}
