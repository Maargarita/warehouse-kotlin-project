package org.example.warehouse.data.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.POST
import retrofit2.http.Query

interface WarehouseApi {

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @GET("products")
    suspend fun getProducts(
        @Query("page") page: Long? = null,
        @Query("limit") limit: Long = 20,
        @Query("search") search: String? = null,
        @Query("include_inactive") includeInactive: Int? = null,
    ): Paged<ProductDto>

    @GET("products/{id}")
    suspend fun getProduct(@Path("id") id: Long): ProductDto

    @GET("products")
    suspend fun findProductByBarcode(
        @Query("search") search: String,
        @Query("include_inactive") includeInactive: Int = 1,
        @Query("limit") limit: Long = 50,
    ): Paged<ProductDto>

    @GET("movements")
    suspend fun getMovements(
        @Query("page") page: Long? = null,
        @Query("limit") limit: Long = 20,
        @Query("search") search: String? = null,
        @Query("movement_code") movementCode: String? = null,
        @Query("warehouse_id") warehouseId: Long? = null,
        @Query("product_id") productId: Long? = null,
    ): Paged<MovementDto>

    @POST("movements")
    suspend fun createMovement(@Body body: CreateMovementRequest): MovementDto

    @GET("movement-types")
    suspend fun getMovementTypes(): List<MovementTypeDto>

    @GET("warehouses")
    suspend fun getWarehouses(): List<WarehouseDto>

    @GET("inventory")
    suspend fun getInventory(
        @Query("product_id") productId: Long? = null,
        @Query("warehouse_id") warehouseId: Long? = null,
    ): List<InventoryDto>
}
