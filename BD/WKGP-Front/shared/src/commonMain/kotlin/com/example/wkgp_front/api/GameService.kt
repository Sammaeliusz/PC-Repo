package com.example.wkgp_front.api

import com.example.wkgp_front.dto.BoardGameResponse
import com.example.wkgp_front.dto.LoginRequest
import com.example.wkgp_front.dto.RegisterRequest
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.datetime.LocalTime

class GameService {
    suspend fun login(email: String, pin: Int): String? {
        return try {
            val response = ApiClient.client.post("auth/login") {
                contentType(ContentType.Application.Json)
                setBody(LoginRequest(email, pin))
            }
            if (!response.status.isSuccess()) return null
            val token = response.body<String>()
            ApiClient.jwtToken = token
            token
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun register(
        email: String,
        name: String,
        pin: Int,
        maxWeight: Double? = null,
        prefTime: LocalTime? = null
    ): Boolean {
        return try {
            val response = ApiClient.client.post("auth/register") {
                contentType(ContentType.Application.Json)
                setBody(RegisterRequest(email, name, pin, maxWeight, prefTime))
            }
            response.status.isSuccess()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun getPublicGames(): List<BoardGameResponse> {
        return try {
            ApiClient.client.get("games").body()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}