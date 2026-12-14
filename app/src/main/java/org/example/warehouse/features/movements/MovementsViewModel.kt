package org.example.warehouse.features.movements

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
import org.example.warehouse.data.local.MovementEntity
import org.example.warehouse.data.local.MovementTypeEntity
import org.example.warehouse.data.local.ProductEntity
import org.example.warehouse.data.local.WarehouseEntity
import org.example.warehouse.data.repository.MovementRepository
import org.example.warehouse.data.repository.ProductRepository
import org.example.warehouse.data.repository.ReferenceRepository

@OptIn(FlowPreview::class)
class MovementsViewModel : ViewModel() {

    private val repository: MovementRepository = AppContainer.movementRepository
    private val referenceRepository: ReferenceRepository = AppContainer.referenceRepository
    private val productRepository: ProductRepository = AppContainer.productRepository

    data class State(
        val items: List<MovementEntity> = emptyList(),
        val search: String = "",
        val typeCode: String? = null,
        val page: Long = 1,
        val totalPages: Long = 1,
        val loading: Boolean = false,
        val fromCache: Boolean = false,
        val showForm: Boolean = false,
        val pendingBarcode: String = "",
        val pendingTypeCode: String? = null,
        val types: List<MovementTypeEntity> = emptyList(),
        val warehouses: List<WarehouseEntity> = emptyList(),
        val selectedProductId: Long? = null,
        val selectedProduct: ProductEntity? = null,
        val selectedStock: Double? = null,
        val selectedStockOffline: Boolean = false,
        val productError: String? = null,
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

        viewModelScope.launch {
            _state.value = _state.value.copy(types = referenceRepository.movementTypes())
        }
    }

    fun onSearchChange(value: String) {
        _state.value = _state.value.copy(search = value)
        searchFlow.value = value
    }

    fun onTypeFilter(code: String?) {
        _state.value = _state.value.copy(typeCode = code, page = 1)
        load()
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

    fun openForm() {
        openFormInternal(null)
    }

    fun openFormWithType(code: String) {
        openFormInternal(code)
    }

    fun openFormWithBarcode(barcode: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                showForm = true,
                pendingBarcode = barcode,
                types = referenceRepository.movementTypes(),
                warehouses = referenceRepository.warehouses(),
            )
        }
    }

    private fun openFormInternal(presetTypeCode: String?) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                showForm = true,
                pendingTypeCode = presetTypeCode,
                types = referenceRepository.movementTypes(),
                warehouses = referenceRepository.warehouses(),
            )
        }
    }

    fun closeForm() {
        _state.value = _state.value.copy(showForm = false, pendingTypeCode = null)
    }

    fun onSaved() {
        _state.value = _state.value.copy(showForm = false, page = 1, pendingTypeCode = null)
        load()
    }

    fun onScannedBarcode(barcode: String) {
        _state.value = _state.value.copy(showForm = true, pendingBarcode = barcode)
    }

    fun openProduct(productId: Long) {
        _state.value = _state.value.copy(
            selectedProductId = productId,
            selectedProduct = null,
            selectedStock = null,
            selectedStockOffline = false,
            productError = null,
        )
        viewModelScope.launch {
            val product = productRepository.byId(productId)

            if (_state.value.selectedProductId != productId) return@launch
            if (product == null) {
                _state.value = _state.value.copy(productError = "Информация о товаре недоступна")
                return@launch
            }
            _state.value = _state.value.copy(selectedProduct = product)
            val (total, offline) = productRepository.stockFor(productId)
            if (_state.value.selectedProductId == productId) {
                _state.value = _state.value.copy(selectedStock = total, selectedStockOffline = offline)
            }
        }
    }

    fun closeProduct() {
        _state.value = _state.value.copy(
            selectedProductId = null,
            selectedProduct = null,
            selectedStock = null,
            productError = null,
        )
    }

    private fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true)
            val result = repository.page(_state.value.page, _state.value.search, _state.value.typeCode)
            _state.value = _state.value.copy(
                items = result.items,
                totalPages = result.totalPages,
                loading = false,
                fromCache = result.fromCache,
            )
        }
    }
}
