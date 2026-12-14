package org.example.warehouse.features.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.example.warehouse.core.di.AppContainer
import org.example.warehouse.data.local.InventoryDao
import org.example.warehouse.data.local.ProductEntity
import org.example.warehouse.data.repository.ProductRepository

@OptIn(FlowPreview::class)
class ProductsViewModel : ViewModel() {

    private val repository: ProductRepository = AppContainer.productRepository
    private val inventoryDao: InventoryDao = AppContainer.inventoryDao

    data class State(
        val items: List<ProductEntity> = emptyList(),
        val search: String = "",
        val page: Long = 1,
        val totalPages: Long = 1,
        val loading: Boolean = false,
        val fromCache: Boolean = false,
        val selected: ProductEntity? = null,
        val selectedStock: Double? = null,
        val selectedStockOffline: Boolean = false,
        val offlineMessage: String? = null,
    )

    private val _state = MutableStateFlow(State())
    val state = _state.asStateFlow()

    private val searchFlow = MutableStateFlow("")

    init {
        searchFlow
            .debounce(400)
            .onEach { query ->
                _state.value = _state.value.copy(search = query, page = 1)
                load()
            }
            .launchIn(viewModelScope)
        load()
    }

    fun onSearchChange(value: String) {
        _state.value = _state.value.copy(search = value)
        searchFlow.value = value
    }

    fun refresh() = load()

    fun nextPage() {
        if (_state.value.page < _state.value.totalPages) {
            _state.value = _state.value.copy(page = _state.value.page + 1)
            load()
        }
    }

    fun prevPage() {
        if (_state.value.page > 1) {
            _state.value = _state.value.copy(page = _state.value.page - 1)
            load()
        }
    }

    fun openProduct(product: ProductEntity) {
        _state.value = _state.value.copy(
            selected = product,
            selectedStock = null,
            selectedStockOffline = false,
        )
        viewModelScope.launch {
            val (total, offline) = repository.stockFor(product.product_id)
            if (_state.value.selected?.product_id == product.product_id) {
                _state.value = _state.value.copy(
                    selectedStock = total,
                    selectedStockOffline = offline,
                )
            }
        }
    }

    fun closeProduct() {
        _state.value = _state.value.copy(selected = null, selectedStock = null)
    }

    fun openByBarcode(barcode: String) {
        viewModelScope.launch {
            val product = repository.findByBarcode(barcode.trim())
            if (product != null) {
                openProduct(product)
            } else {
                _state.value = _state.value.copy(
                    offlineMessage = "Товар со штрихкодом $barcode не найден",
                )
            }
        }
    }

    private fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true)
            val result = repository.page(_state.value.page, _state.value.search)
            _state.value = _state.value.copy(
                items = result.items,
                totalPages = result.totalPages,
                loading = false,
                fromCache = result.fromCache,
                offlineMessage = if (result.fromCache) {
                    "Автономный режим: показаны сохранённые данные"
                } else {
                    null
                },
            )
        }
    }
}
