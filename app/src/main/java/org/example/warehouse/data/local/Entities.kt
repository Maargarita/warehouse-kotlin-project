package org.example.warehouse.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val product_id: Long,
    val name: String,
    val description: String?,
    val category_id: Long,
    val unit_id: Long,
    val category_name: String,
    val unit_name: String,
    val min_threshold: Long,
    val price: Double,
    val barcode: String?,
    val manufacturer: String?,
    val is_active: Boolean,
    val cached_at: Long,
)

@Entity(tableName = "inventory")
data class InventoryEntity(
    @PrimaryKey(autoGenerate = true) val row_id: Long = 0,
    val product_id: Long,
    val warehouse_id: Long,
    val current_quantity: Double,
    val cached_at: Long,
)

@Entity(
    tableName = "movements",
    indices = [Index("sync_status"), Index("local_id")],
)
data class MovementEntity(
    @PrimaryKey val movement_id: Long,
    val local_id: Long? = null,
    val product_id: Long,
    val warehouse_id: Long,
    val movement_code: String,
    val quantity: Double,
    val new_quantity: Double?,
    val notes: String?,
    val product_name: String?,
    val warehouse_name: String?,
    val username: String?,
    val created_at: String?,
    val sync_status: String,
    val pending_created_at: Long? = null,
)

@Entity(tableName = "movement_types")
data class MovementTypeEntity(
    @PrimaryKey val movement_type_id: Long,
    val code: String,
    val name: String,
)

@Entity(tableName = "warehouses")
data class WarehouseEntity(
    @PrimaryKey val warehouse_id: Long,
    val name: String,
)
