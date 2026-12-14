package org.example.warehouse.data.sync

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.example.warehouse.data.api.CreateMovementRequest
import org.example.warehouse.data.api.WarehouseApi
import org.example.warehouse.data.local.MovementDao
import org.example.warehouse.data.local.MovementEntity
import java.util.concurrent.atomic.AtomicLong

class SyncManager(
    private val api: WarehouseApi,
    private val movementDao: MovementDao,
    private val networkMonitor: NetworkMonitor,
) {

    private val nextLocalId = AtomicLong(-1)

    fun unsyncedCount(): Flow<Int> = movementDao.unsynced().map { it.size }

    fun start(scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)) {
        networkMonitor.isOnline
            .onEach { online -> if (online) syncPending() }
            .launchIn(scope)
    }

    suspend fun enqueue(entity: MovementEntity): MovementEntity {
        val localId = nextLocalId.decrementAndGet()
        val queued = entity.copy(
            movement_id = localId,
            local_id = localId,
            sync_status = SyncStatus.PENDING.name,
            pending_created_at = System.currentTimeMillis(),
        )
        movementDao.insert(queued)
        return queued
    }

    suspend fun syncPending() {
        val queue = movementDao.pending()
        for (item in queue) {
            try {
                val created = api.createMovement(
                    CreateMovementRequest(
                        product_id = item.product_id,
                        warehouse_id = item.warehouse_id,
                        movement_code = item.movement_code,
                        quantity = item.quantity,
                        new_quantity = item.new_quantity,
                        notes = item.notes,
                    ),
                )

                movementDao.deleteLocal(item.local_id ?: item.movement_id)
                movementDao.insert(
                    item.copy(
                        movement_id = created.movement_id,
                        local_id = null,
                        sync_status = SyncStatus.SYNCED.name,
                    ),
                )
            } catch (e: Exception) {
                Log.w(TAG, "sync failed for local movement ${item.movement_id}", e)
                movementDao.insert(item.copy(sync_status = SyncStatus.ERROR.name))
            }
        }
    }

    suspend fun retry(localId: Long) {
        val item = movementDao.byId(localId) ?: return
        movementDao.insert(item.copy(sync_status = SyncStatus.PENDING.name))
        syncPending()
    }

    private companion object {
        const val TAG = "SyncManager"
    }
}
