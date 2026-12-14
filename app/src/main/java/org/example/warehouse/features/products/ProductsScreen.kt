package org.example.warehouse.features.products

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.example.warehouse.core.theme.Blue600
import org.example.warehouse.core.theme.Blue500
import org.example.warehouse.core.theme.Gray400
import org.example.warehouse.core.theme.Gray600
import org.example.warehouse.core.theme.Gray200
import org.example.warehouse.core.theme.White
import org.example.warehouse.core.ui.AppButton
import org.example.warehouse.core.ui.AppModal
import org.example.warehouse.core.ui.EmptyState
import org.example.warehouse.core.ui.LoadingIndicator
import org.example.warehouse.data.local.ProductEntity
import java.util.Locale

@Composable
fun ProductsScreen(
    user: org.example.warehouse.data.session.UserSession?,
    isOnline: Boolean,
    scannedBarcode: String,
    onScanHandled: () -> Unit,
    onScan: () -> Unit,
    onLogout: () -> Unit,
    onNewOperation: (String?) -> Unit = {},
    viewModel: ProductsViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(scannedBarcode) {
        if (scannedBarcode.isNotBlank()) {
            viewModel.openByBarcode(scannedBarcode)
            onScanHandled()
        }
    }

    Box(Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {

        AppButton(
            "Сканировать",
            onClick = onScan,
            modifier = Modifier.fillMaxWidth(),
            variant = org.example.warehouse.core.ui.ButtonVariant.PRIMARY,
        )

        OutlinedTextField(
            value = state.search,
            onValueChange = viewModel::onSearchChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Поиск по названию…", color = Gray400) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Gray400) },
            singleLine = true,
            shape = RoundedCornerShape(6.dp),
            textStyle = MaterialTheme.typography.bodySmall,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Blue500,
                unfocusedBorderColor = Gray200,
            ),
        )

        if (state.offlineMessage != null) {
            Text(
                state.offlineMessage!!,
                style = MaterialTheme.typography.labelSmall,
                color = org.example.warehouse.core.theme.Yellow700,
            )
        }

        if (state.loading) {
            LoadingIndicator()
        } else if (state.items.isEmpty()) {
            EmptyState("Товары не найдены")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                items(state.items, key = { it.product_id }) { product ->
                    ProductRow(product) { viewModel.openProduct(product) }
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

    state.selected?.let { product ->
        ProductInfoModal(
            product = product,
            stock = state.selectedStock,
            stockOffline = state.selectedStockOffline,
            onClose = viewModel::closeProduct,
            onScan = onScan,

            onNewOperation = {
                viewModel.closeProduct()
                onNewOperation(product.barcode)
            },
        )
    }
    }
}

@Composable
private fun ProductRow(product: ProductEntity, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Gray200),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                product.name,
                style = MaterialTheme.typography.bodyMedium,
                color = Blue600,
                textDecoration = if (product.is_active) null else TextDecoration.LineThrough,
            )
            Text(
                "${product.category_name} · ${product.manufacturer ?: "—"}",
                style = MaterialTheme.typography.labelSmall,
                color = Gray600,
            )
        }
    }
}

@Composable
fun ProductInfoModal(
    product: ProductEntity,
    stock: Double?,
    stockOffline: Boolean,
    onClose: () -> Unit,
    onScan: () -> Unit,
    onNewOperation: () -> Unit = onClose,
) {

    AppModal(title = "Информация о товаре", onClose = onClose, fullScreen = true) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            InfoRow("Название", product.name)
            InfoRow("Штрихкод", product.barcode ?: "—")
            InfoRow("Категория", product.category_name)
            InfoRow("Ед. изм.", product.unit_name)
            InfoRow(
                "Цена",
                formatPrice(product.price),
            )
            InfoRow(
                "Остаток на складе",
                if (stock == null) "…" else formatQty(stock, product.unit_name) + if (stockOffline) " (из кэша)" else "",
            )
            if (!product.is_active) {
                Text(
                    "Товар неактивен (удалён)",
                    style = MaterialTheme.typography.labelSmall,
                    color = org.example.warehouse.core.theme.Red500,
                    textDecoration = TextDecoration.LineThrough,
                )
            }
            Spacer(Modifier.height(4.dp))
            AppButton("Новая операция", onNewOperation, variant = org.example.warehouse.core.ui.ButtonVariant.SECONDARY)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = Gray600,
            modifier = Modifier.width(160.dp),
        )
        Text(
            value,
            style = MaterialTheme.typography.bodySmall,
            color = org.example.warehouse.core.theme.Gray800,
            modifier = Modifier.weight(1f),
        )
    }
}

fun formatPrice(price: Double): String =
    String.format(Locale("ru"), "%,.2f ₽", price)

fun formatQty(qty: Double, unit: String?): String {
    val formatted = if (qty == qty.toLong().toDouble()) {
        qty.toLong().toString()
    } else {
        String.format(Locale("ru"), "%,.1f", qty)
    }
    return "$formatted ${unit ?: ""}".trim()
}
