package org.example.warehouse.data.repository

import org.example.warehouse.data.api.WarehouseApi
import org.example.warehouse.data.local.MovementTypeEntity
import org.example.warehouse.data.local.ReferenceDao
import org.example.warehouse.data.local.WarehouseEntity

class ReferenceRepository(
    private val api: WarehouseApi,
    private val referenceDao: ReferenceDao,
) {
    suspend fun movementTypes(): List<MovementTypeEntity> = try {
        val types = api.getMovementTypes().map {
            MovementTypeEntity(it.movement_type_id, it.code, it.name)
        }
        referenceDao.insertTypes(types)
        types
    } catch (e: Exception) {
        referenceDao.movementTypes()
    }

    suspend fun warehouses(): List<WarehouseEntity> = try {
        val list = api.getWarehouses().map {
            WarehouseEntity(it.warehouse_id, it.name)
        }
        referenceDao.insertWarehouses(list)
        list
    } catch (e: Exception) {
        referenceDao.warehouses()
    }
}
