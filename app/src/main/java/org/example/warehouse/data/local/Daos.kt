package org.example.warehouse.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query(
        """
        SELECT * FROM products
        WHERE (:search = '' OR name LIKE '%' || :search || '%' OR barcode = :searchExact)
        ORDER BY product_id
        LIMIT :limit OFFSET :offset
        """,
    )
    suspend fun search(search: String, searchExact: String, limit: Int, offset: Int): List<ProductEntity>

    @Query("SELECT * FROM products WHERE barcode = :barcode AND is_active = 1 LIMIT 1")
    suspend fun findByBarcode(barcode: String): ProductEntity?

    @Query("SELECT * FROM products WHERE product_id = :id LIMIT 1")
    suspend fun findById(id: Long): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ProductEntity>)

    @Query("SELECT COUNT(*) FROM products")
    suspend fun count(): Int
}

@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory WHERE product_id = :productId")
    suspend fun byProduct(productId: Long): List<InventoryEntity>

    @Query("SELECT SUM(current_quantity) FROM inventory WHERE product_id = :productId")
    suspend fun totalFor(productId: Long): Double?

    @Query("DELETE FROM inventory")
    suspend fun clear()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<InventoryEntity>)
}

@Dao
interface MovementDao {

    @Query(
        """
        SELECT * FROM movements
        WHERE (:search = '' OR product_name LIKE '%' || :search || '%')
          AND (:typeCode IS NULL OR movement_code = :typeCode)
        ORDER BY sync_status = 'SYNCED', pending_created_at DESC, movement_id DESC
        LIMIT :limit OFFSET :offset
        """,
    )
    suspend fun page(search: String, typeCode: String?, limit: Int, offset: Int): List<MovementEntity>

    @Query("SELECT * FROM movements WHERE sync_status = 'PENDING' ORDER BY pending_created_at ASC")
    suspend fun pending(): List<MovementEntity>

    @Query("SELECT * FROM movements WHERE sync_status = 'ERROR' ORDER BY pending_created_at ASC")
    suspend fun error(): List<MovementEntity>

    @Query("SELECT * FROM movements WHERE movement_id = :id LIMIT 1")
    suspend fun byId(id: Long): MovementEntity?

    @Query("SELECT * FROM movements WHERE sync_status != 'SYNCED'")
    fun unsynced(): Flow<List<MovementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<MovementEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: MovementEntity)

    @Query("DELETE FROM movements WHERE local_id = :localId")
    suspend fun deleteLocal(localId: Long)

    @Query("DELETE FROM movements WHERE sync_status = 'SYNCED'")
    suspend fun clearSynced()
}

@Dao
interface ReferenceDao {
    @Query("SELECT * FROM movement_types ORDER BY movement_type_id")
    suspend fun movementTypes(): List<MovementTypeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTypes(items: List<MovementTypeEntity>)

    @Query("SELECT * FROM warehouses ORDER BY warehouse_id")
    suspend fun warehouses(): List<WarehouseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWarehouses(items: List<WarehouseEntity>)
}
