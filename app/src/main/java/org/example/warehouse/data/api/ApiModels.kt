package org.example.warehouse.data.api

import kotlinx.serialization.Serializable

@Serializable
data class PageMeta(
    val total: Long,
    val page: Long,
    val limit: Long,
    val totalPages: Long,
)

@Serializable
data class Paged<T>(val data: List<T>, val meta: PageMeta? = null)

@Serializable
data class LoginRequest(val username: String, val password: String)

@Serializable
data class UserDto(
    val user_id: Long,
    val name: String,
    val surname: String,
    val username: String,
    val role: String,
    val role_label: String,
    val warehouse_id: Long?,
)

@Serializable
data class LoginResponse(val token: String, val user: UserDto)

@Serializable
data class ProductDto(
    val product_id: Long,
    val name: String,
    val description: String? = null,
    val category_id: Long,
    val unit_id: Long,
    val category_name: String,
    val unit_name: String,
    val min_threshold: Long,
    val price: Double,
    val barcode: String? = null,
    val manufacturer: String? = null,
    val is_active: Boolean,
    val created_at: String? = null,
    val updated_at: String? = null,
)

@Serializable
data class MovementDto(
    val movement_id: Long,
    val product_id: Long,
    val warehouse_id: Long,
    val movement_type_id: Long,
    val quantity: Double,
    val new_quantity: Double? = null,
    val notes: String? = null,
    val user_id: Long? = null,
    val created_at: String? = null,

    val product_name: String? = null,
    val warehouse_name: String? = null,
    val movement_code: String? = null,
    val movement_name: String? = null,
    val username: String? = null,
)

@Serializable
data class CreateMovementRequest(
    val product_id: Long,
    val warehouse_id: Long,
    val movement_code: String,
    val quantity: Double,
    val new_quantity: Double? = null,
    val notes: String? = null,
)

@Serializable
data class MovementTypeDto(
    val movement_type_id: Long,
    val code: String,
    val name: String,
)

@Serializable
data class WarehouseDto(val warehouse_id: Long, val name: String, val address: String? = null)

@Serializable
data class InventoryDto(
    val product_id: Long,
    val warehouse_id: Long,
    val current_quantity: Double,
    val updated_at: String? = null,
    val product_name: String? = null,
    val min_threshold: Long? = null,
    val category_name: String? = null,
    val unit_name: String? = null,
    val warehouse_name: String? = null,
)

@Serializable
data class ApiError(val error: String? = null, val message: String? = null)
