package org.example.warehouse.features.movements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.example.warehouse.core.theme.Blue600
import org.example.warehouse.core.theme.Gray600
import org.example.warehouse.core.theme.Green700
import org.example.warehouse.core.theme.Yellow100
import org.example.warehouse.core.theme.Yellow700
import org.example.warehouse.core.ui.AppButton
import org.example.warehouse.core.ui.AppDropdown
import org.example.warehouse.core.ui.AppModal
import org.example.warehouse.core.ui.AppNumberField
import org.example.warehouse.core.ui.AppTextField
import org.example.warehouse.core.ui.ButtonVariant
import org.example.warehouse.core.ui.FormError

@Composable
fun MovementFormModal(
    viewModel: MovementFormViewModel,
    initialBarcode: String,
    presetTypeCode: String? = null,
    onScan: () -> Unit,
    onClose: () -> Unit,
    onSaved: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(initialBarcode) {
        if (initialBarcode.isNotBlank()) viewModel.prefillBarcode(initialBarcode)
    }

    androidx.compose.runtime.LaunchedEffect(state.types, presetTypeCode) {
        if (presetTypeCode != null && state.typeCode == null) {
            state.types.firstOrNull { it.code == presetTypeCode }?.let {
                viewModel.setType(it.movement_type_id)
            }
        }
    }

    AppModal(title = "Новая операция", onClose = onClose, fullScreen = true) {
        if (state.savedMessage != null) {

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (state.savedOffline) state.savedMessage!! else "✓ " + state.savedMessage!!,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (state.savedOffline) Yellow700 else Green700,
                )
                AppButton("Готово", onSaved, modifier = Modifier.fillMaxWidth())
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                AppDropdown(
                    label = "Тип операции",
                    items = state.types.map {
                        org.example.warehouse.core.ui.DropdownItem(it.movement_type_id, it.name)
                    },
                    selectedId = state.typeCode,
                    onSelect = viewModel::setType,
                    error = state.typeError,
                )

                Text("Штрихкод", style = MaterialTheme.typography.bodySmall, color = Gray600)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AppTextField(
                        label = "",
                        value = state.barcode,
                        onValueChange = viewModel::onBarcodeChange,
                        error = null,
                        modifier = Modifier.weight(1f),
                        placeholder = "Например, 1232345678901",
                    )
                    IconButton(onClick = onScan) {
                        Icon(
                            Icons.Filled.QrCodeScanner,
                            contentDescription = "Сканировать штрихкод",
                            tint = Blue600,
                        )
                    }
                }
                if (state.barcodeError != null) {
                    FormError(state.barcodeError!!)
                }
                AppButton(
                    "Найти",
                    viewModel::findProduct,
                    variant = ButtonVariant.SECONDARY,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (state.productNotFoundError != null) {
                    FormError(state.productNotFoundError!!)
                }

                AppDropdown(
                    label = "Товар",
                    items = state.product?.let { product ->
                        listOf(org.example.warehouse.core.ui.DropdownItem(product.product_id, product.name))
                    } ?: emptyList(),
                    selectedId = state.product?.product_id,
                    onSelect = {},
                    error = state.productNotFoundError,
                )

                AppDropdown(
                    label = "Склад",
                    items = state.warehouses.map {
                        org.example.warehouse.core.ui.DropdownItem(it.warehouse_id, it.name)
                    },
                    selectedId = state.warehouseId,
                    onSelect = viewModel::onWarehouseChange,
                    error = state.warehouseError,
                )

                AppNumberField(
                    label = "Количество",
                    value = state.quantity,
                    onValueChange = viewModel::onQuantityChange,
                    error = state.quantityError,
                )

                AppTextField(
                    label = "Примечание",
                    value = state.notes,
                    onValueChange = viewModel::onNotesChange,
                    singleLine = false,
                    minLines = 2,
                    placeholder = "Необязательно",
                )

                if (state.formError != null) {
                    FormError(state.formError!!)
                }

                AppButton(
                    "Провести операцию",
                    viewModel::submit,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.saving,
                )
            }
        }
    }
}
