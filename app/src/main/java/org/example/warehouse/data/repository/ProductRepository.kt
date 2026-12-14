package org.example.warehouse.data.repository

import org.example.warehouse.data.api.ProductDto
import org.example.warehouse.data.api.WarehouseApi
import org.example.warehouse.data.local.InventoryDao
import org.example.warehouse.data.local.InventoryEntity
import org.example.warehouse.data.local.ProductDao
import org.example.warehouse.data.local.ProductEntity

class ProductRepository(
    private val api: WarehouseApi,
    private val productDao: ProductDao,
    private val inventoryDao: InventoryDao,
) {
    data class PageResult(
        val items: List<ProductEntity>,
        val page: Long,
        val totalPages: Long,
        val fromCache: Boolean,
    )

    suspend fun page(page: Long, search: String, pageSize: Long = 20): PageResult = try {
        val response = api.getProducts(
            page = page,
            limit = pageSize,
            search = search.ifBlank { null },
            includeInactive = 1,
        )
        val entities = response.data.map { it.toEntity() }
        productDao.upsertAll(entities)
        PageResult(entities, response.meta?.page ?: page, response.meta?.totalPages ?: 1, false)
    } catch (e: Exception) {

        val offset = ((page - 1) * pageSize).toInt().coerceAtLeast(0)
        val cached = productDao.search(search.trim(), search.trim(), pageSize.toInt(), offset)
        PageResult(cached, page, (productDao.count() + pageSize - 1) / pageSize, true)
    }

    suspend fun findByBarcode(barcode: String): ProductEntity? = try {

        val response = api.findProductByBarcode(search = barcode)
        val matched = response.data.firstOrNull { it.barcode == barcode }
        if (matched != null) productDao.upsertAll(listOf(matched.toEntity()))
        matched?.toEntity() ?: productDao.findByBarcode(barcode)
    } catch (e: Exception) {
        productDao.findByBarcode(barcode)
    }

    suspend fun byId(id: Long): ProductEntity? {
        productDao.findById(id)?.let { return it }
        return try {
            api.getProduct(id).toEntity().also { productDao.upsertAll(listOf(it)) }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun stockFor(productId: Long): Pair<Double, Boolean> = try {
        val rows = api.getInventory(productId = productId)
        inventoryDao.upsertAll(rows.map {
            InventoryEntity(
                product_id = it.product_id,
                warehouse_id = it.warehouse_id,
                current_quantity = it.current_quantity,
                cached_at = System.currentTimeMillis(),
            )
        })
        rows.sumOf { it.current_quantity } to false
    } catch (e: Exception) {
        val cached = inventoryDao.totalFor(productId) ?: 0.0
        cached to true
    }

    private fun ProductDto.toEntity() = ProductEntity(
        product_id = product_id,
        name = name,
        description = description,
        category_id = category_id,
        unit_id = unit_id,
        category_name = category_name,
        unit_name = unit_name,
        min_threshold = min_threshold,
        price = price,
        barcode = barcode,
        manufacturer = manufacturer,
        is_active = is_active,
        cached_at = System.currentTimeMillis(),
    )
}
