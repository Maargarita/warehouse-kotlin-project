package org.example.warehouse.data.api

import okhttp3.Interceptor
import okhttp3.Response
import org.example.warehouse.data.session.SessionManager

class AuthInterceptor(private val session: SessionManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder().apply {
            session.token?.let { addHeader("Authorization", "Bearer $it") }
        }.build()
        val response = chain.proceed(request)
        if (response.code == 401 && session.token != null) {
            session.markUnauthorized()
        }
        return response
    }
}
