package org.example.warehouse.data.repository

import kotlinx.coroutines.flow.first
import org.example.warehouse.data.api.CreateMovementRequest
import org.example.warehouse.data.api.WarehouseApi
import org.example.warehouse.data.local.MovementDao
import org.example.warehouse.data.local.MovementEntity
import org.example.warehouse.data.sync.NetworkMonitor
import org.example.warehouse.data.sync.SyncManager
import org.example.warehouse.data.sync.SyncStatus

class MovementRepository(
    private val api: WarehouseApi,
    private val movementDao: MovementDao,
    private val syncManager: SyncManager,
    private val networkMonitor: NetworkMonitor,
) {
    data class PageResult(
        val items: List<MovementEntity>,
        val page: Long,
        val totalPages: Long,
        val fromCache: Boolean,
    )

    data class CreateResult(
        val synced: Boolean,
        val message: String,
    )

    suspend fun page(page: Long, search: String, typeCode: String?, pageSize: Long = 20): PageResult = try {
        val response = api.getMovements(
            page = page,
            limit = pageSize,
            search = search.ifBlank { null },
            movementCode = typeCode,
        )
        val entities = response.data.map { it.toEntity() }
        movementDao.upsertAll(entities)

        val local = movementDao.pending() + movementDao.error()
        val merged = (local.map { it.copy(created_at = it.created_at ?: it.pending_created_at?.toString()) } + entities)
            .distinctBy { it.movement_id }
        PageResult(merged, response.meta?.page ?: page, response.meta?.totalPages ?: 1, false)
    } catch (e: Exception) {
        val offset = ((page - 1) * pageSize).toInt().coerceAtLeast(0)
        val cached = movementDao.page(search.trim(), typeCode, pageSize.toInt(), offset)
        PageResult(cached, page, 1, true)
    }

    suspend fun create(
        productId: Long,
        productName: String?,
        warehouseId: Long,
        warehouseName: String?,
        movementCode: String,
        quantity: Double,
        notes: String?,
    ): CreateResult {
        if (networkMonitor.isConnectedNow()) {
            try {
                api.createMovement(
                    CreateMovementRequest(
                        product_id = productId,
                        warehouse_id = warehouseId,
                        movement_code = movementCode,
                        quantity = quantity,
                        notes = notes,
                    ),
                )

                return CreateResult(true, "Операция проведена")
            } catch (e: Exception) {

            }
        }
        val queued = syncManager.enqueue(
            MovementEntity(
                movement_id = 0,
                product_id = productId,
                warehouse_id = warehouseId,
                movement_code = movementCode,
                quantity = quantity,
                new_quantity = null,
                notes = notes,
                product_name = productName,
                warehouse_name = warehouseName,
                username = null,
                created_at = null,
                sync_status = SyncStatus.PENDING.name,
            ),
        )

        movementDao.insert(queued)
        return CreateResult(false, "Сохранено локально, будет отправлено при появлении сети")
    }

    suspend fun syncNow() = syncManager.syncPending()

    suspend fun unsyncedCount(): Int = syncManager.unsyncedCount().first()

    private fun org.example.warehouse.data.api.MovementDto.toEntity() = MovementEntity(
        movement_id = movement_id,
        product_id = product_id,
        warehouse_id = warehouse_id,
        movement_code = movement_code ?: "",
        quantity = quantity,
        new_quantity = new_quantity,
        notes = notes,
        product_name = product_name,
        warehouse_name = warehouse_name,
        username = username,
        created_at = created_at,
        sync_status = SyncStatus.SYNCED.name,
    )
}
