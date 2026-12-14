package org.example.warehouse.features.movements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.example.warehouse.core.di.AppContainer
import org.example.warehouse.data.local.MovementTypeEntity
import org.example.warehouse.data.local.ProductEntity
import org.example.warehouse.data.local.WarehouseEntity
import org.example.warehouse.data.repository.MovementRepository
import org.example.warehouse.data.repository.ProductRepository
import org.example.warehouse.data.repository.ReferenceRepository

class MovementFormViewModel : ViewModel() {

    private val movementRepository: MovementRepository = AppContainer.movementRepository
    private val productRepository: ProductRepository = AppContainer.productRepository
    private val referenceRepository: ReferenceRepository = AppContainer.referenceRepository

    data class State(
        val types: List<MovementTypeEntity> = emptyList(),
        val warehouses: List<WarehouseEntity> = emptyList(),
        val typeCode: Long? = null,
        val barcode: String = "",
        val barcodeError: String? = null,
        val product: ProductEntity? = null,
        val warehouseId: Long? = null,
        val warehouseError: String? = null,
        val quantity: String = "",
        val quantityError: String? = null,
        val notes: String = "",
        val typeError: String? = null,
        val formError: String? = null,
        val saving: Boolean = false,
        val savedMessage: String? = null,
        val savedOffline: Boolean = false,
        val productNotFoundError: String? = null,
    )

    private val _state = MutableStateFlow(State())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val user = AppContainer.session.currentUser.first()
            val types = referenceRepository.movementTypes()
            val warehouses = referenceRepository.warehouses()

            val defaultWarehouse = user?.warehouseId?.takeIf { id -> warehouses.any { it.warehouse_id == id } }
                ?: warehouses.firstOrNull()?.warehouse_id
            _state.value = _state.value.copy(
                types = types,
                warehouses = warehouses,
                warehouseId = defaultWarehouse,
            )
        }
    }

    fun setType(id: Long?) {
        _state.value = _state.value.copy(typeCode = id, typeError = null)
    }

    fun onBarcodeChange(value: String) {
        _state.value = _state.value.copy(
            barcode = value,
            barcodeError = null,
            productNotFoundError = null,
        )
    }

    fun prefillBarcode(barcode: String) {
        if (_state.value.barcode.isNotBlank()) return
        onBarcodeChange(barcode)
        findProduct()
    }

    fun onWarehouseChange(id: Long) {
        _state.value = _state.value.copy(warehouseId = id, warehouseError = null)
    }

    fun onQuantityChange(value: String) {
        _state.value = _state.value.copy(quantity = value, quantityError = null)
    }

    fun onNotesChange(value: String) {
        _state.value = _state.value.copy(notes = value)
    }

    fun findProduct() {
        val s = _state.value
        if (s.barcode.isBlank()) {
            _state.value = s.copy(barcodeError = "Введите штрихкод")
            return
        }
        viewModelScope.launch {
            val product = productRepository.findByBarcode(s.barcode.trim())
            if (product == null) {
                _state.value = _state.value.copy(
                    product = null,
                    productNotFoundError = "Товар с таким штрихкодом не найден",
                )
            } else {
                _state.value = _state.value.copy(product = product, productNotFoundError = null)
            }
        }
    }

    fun submit() {
        val s = _state.value
        val typeCode = s.types.firstOrNull { it.movement_type_id == s.typeCode }?.code
        val typeError = if (typeCode == null) "Выберите тип операции" else null
        val productError = if (s.product == null) "Найдите товар по штрихкоду" else null
        val warehouseError = if (s.warehouseId == null) "Выберите склад" else null
        val quantityError = if (s.quantity.isBlank() || s.quantity.toLongOrNull() == null || s.quantity.toLong() <= 0) {
            "Введите количество больше 0"
        } else {
            null
        }
        if (typeError != null || productError != null || warehouseError != null || quantityError != null) {
            _state.value = s.copy(
                typeError = typeError,
                barcodeError = productError,
                warehouseError = warehouseError,
                quantityError = quantityError,
            )
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(saving = true, formError = null)
            try {
                val result = movementRepository.create(
                    productId = s.product!!.product_id,
                    productName = s.product!!.name,
                    warehouseId = s.warehouseId!!,
                    warehouseName = s.warehouses.firstOrNull { it.warehouse_id == s.warehouseId }?.name,
                    movementCode = typeCode!!,
                    quantity = s.quantity.toLong().toDouble(),
                    notes = s.notes.ifBlank { null },
                )
                _state.value = _state.value.copy(
                    saving = false,
                    savedMessage = result.message,
                    savedOffline = !result.synced,
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    saving = false,
                    formError = "Ошибка сервера",
                )
            }
        }
    }

    fun dismissResult() {
        _state.value = _state.value.copy(savedMessage = null)
    }

    fun reset() {
        _state.value = State(types = _state.value.types, warehouses = _state.value.warehouses)
    }
}
