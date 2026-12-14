package org.example.warehouse.data.repository

import kotlinx.coroutines.flow.first
import org.example.warehouse.data.api.LoginRequest
import org.example.warehouse.data.api.UserDto
import org.example.warehouse.data.api.WarehouseApi
import org.example.warehouse.data.session.SessionManager
import org.example.warehouse.data.session.UserSession
import java.io.IOException

sealed class LoginResult {
    data class Success(val user: UserSession) : LoginResult()
    data class Error(val message: String) : LoginResult()
    data class OfflineAvailable(val user: UserSession) : LoginResult()
}

class AuthRepository(
    private val api: WarehouseApi,
    private val session: SessionManager,
) {
    suspend fun restoreSession(): UserSession? = session.load()

    val currentUser = session.currentUser

    suspend fun login(username: String, password: String): LoginResult = try {
        val response = api.login(LoginRequest(username, password))
        val user = response.user.toSession()
        session.save(response.token, user)
        LoginResult.Success(user)
    } catch (e: IOException) {
        val saved = session.currentUser.first()
        if (saved != null && saved.username == username) {
            LoginResult.OfflineAvailable(saved)
        } else {
            LoginResult.Error("Нет подключения к серверу. Проверьте сеть и попробуйте снова.")
        }
    } catch (e: retrofit2.HttpException) {
        LoginResult.Error(parseError(e))
    } catch (e: Exception) {
        LoginResult.Error("Ошибка сервера")
    }

    suspend fun logout() = session.clear()

    suspend fun token(): String? = session.token

    private fun UserDto.toSession() = UserSession(
        userId = user_id,
        name = name,
        surname = surname,
        username = username,
        role = role,
        roleLabel = role_label,
        warehouseId = warehouse_id,
    )
}

fun parseError(e: retrofit2.HttpException): String = try {
    val body = e.response()?.errorBody()?.string()
    if (body != null) {
        val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }
        json.decodeFromString<org.example.warehouse.data.api.ApiError>(body).error
            ?: body.takeIf { it.isNotBlank() && it.length < 120 }
            ?: "Ошибка сервера (${e.code()})"
    } else {
        "Ошибка сервера (${e.code()})"
    }
} catch (_: Exception) {
    "Ошибка сервера (${e.code()})"
}
