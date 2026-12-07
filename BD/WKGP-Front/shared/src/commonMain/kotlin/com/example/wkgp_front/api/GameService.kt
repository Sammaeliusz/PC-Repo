package com.example.wkgp_front.api

import com.example.wkgp_front.dto.AddGameToCollectionRequest
import com.example.wkgp_front.dto.AuthResponse
import com.example.wkgp_front.dto.BoardGameResponse
import com.example.wkgp_front.dto.BorrowingResponse
import com.example.wkgp_front.dto.CreateBorrowingRequest
import com.example.wkgp_front.dto.CreatePlayRequest
import com.example.wkgp_front.dto.GameStatisticsReport
import com.example.wkgp_front.dto.InstanceResponse
import com.example.wkgp_front.dto.LoginRequest
import com.example.wkgp_front.dto.PlayResponse
import com.example.wkgp_front.dto.PlayStatisticsReport
import com.example.wkgp_front.dto.PlayerResponse
import com.example.wkgp_front.dto.PlayerScoreRequest
import com.example.wkgp_front.dto.RegisterRequest
import com.example.wkgp_front.dto.TagPreferenceDto
import com.example.wkgp_front.dto.UpdateAccountPreferencesRequest
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

class GameService {
    suspend fun login(email: String, pin: Int): String? {
        return try {
            val response = ApiClient.client.post("auth/login") {
                contentType(ContentType.Application.Json)
                setBody(LoginRequest(email, pin))
            }

            if (!response.status.isSuccess()) {
                println("Login failed with status: ${response.status}")
                return null
            }

            val authResponse = response.body<AuthResponse>()

            ApiClient.jwtToken = authResponse.token

            println("Successfully logged in! Token saved: ${authResponse.token}")
            authResponse.token
        } catch (e: Exception) {
            println("Login exception caught: ${e.message}")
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

    suspend fun getFilteredPublicGames() : List<BoardGameResponse>{
        return try {
            val response = ApiClient.client.get("games")
            if (!response.status.isSuccess()) return emptyList()
            response.body()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
    suspend fun getPublicGames(): List<BoardGameResponse> {
        return try {
            val response = ApiClient.client.get("games/all")
            if (!response.status.isSuccess()) return emptyList()
            response.body()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getPlayers(): List<PlayerResponse> {
        return try {
            val response = ApiClient.client.get("players")
            if (!response.status.isSuccess()) return emptyList()
            response.body()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getMe(): PlayerResponse? {
        return try {
            val response = ApiClient.client.get("players/me")
            if (!response.status.isSuccess()) return null
            response.body<PlayerResponse>()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun getMyFriends(): List<PlayerResponse> {
        return try {
            ApiClient.client.get("players/me/friends").body<List<PlayerResponse>>()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun addFriend(playerId: Int): Boolean {
        return try {
            ApiClient.client.post("players/me/friends/$playerId").status.isSuccess()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun changePreferences(
        maxWeight: Double? = null,
        prefTime: LocalTime? = null,
        tagPreferences: List<TagPreferenceDto>
    ): Boolean {
        return try {
            ApiClient.client.patch("players/me/preferences") {
                contentType(ContentType.Application.Json)
                setBody(UpdateAccountPreferencesRequest(maxWeight, prefTime, tagPreferences))
            }.status.isSuccess()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun getCollection(available: Boolean?): List<InstanceResponse> {
        return try {
            ApiClient.client.get("collection").body<List<InstanceResponse>>()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
    suspend fun getAllCollections(): List<InstanceResponse>{
        return try {
            ApiClient.client.get("collection/all").body<List<InstanceResponse>>()
        }catch (e: Exception){
            e.printStackTrace()
            emptyList()
        }
    }
    suspend fun addToCollection(
        name: String,
        weight: Double,
        minPlayers: Int,
        maxPlayers: Int,
        time: LocalTime,
        genre: String,
        coop: Boolean,
        rating: Int? = null,
        tags: List<String> = emptyList()
    ): Boolean {
        return try {
            val response = ApiClient.client.post("collection") {
                contentType(ContentType.Application.Json)
                setBody(
                    AddGameToCollectionRequest(
                        name,
                        weight,
                        minPlayers,
                        maxPlayers,
                        time,
                        genre,
                        coop,
                        rating,
                        tags
                    )
                )
            }
            response.status.isSuccess()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun rateInstance(instanceId: Int, rating: Int): InstanceResponse? {
        return try {
            ApiClient.client.patch("collection/$instanceId/rating") {
                parameter("rating", rating)
            }.body()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun getInstance(playerId: Int, instanceId: Int): InstanceResponse? {
        return try {
            ApiClient.client.get("collection/$playerId/$instanceId").body()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun getPlays(gameId: Int?, playerId: Int?): List<PlayResponse> {
        return try {
            var query = "plays"
            query += if(gameId != null && playerId != null) {
                "?gameId=$gameId&playerId=$playerId"
            }else if(playerId != null && gameId == null) {
                "?playerId=$playerId"
            }else if(playerId == null && gameId != null){
                "?gameId=$gameId"
            } else {
                ""
            }
            ApiClient.client.get(query)
                .body<List<PlayResponse>>()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun addPlay(
        gameId: Int?,
        playtime: LocalTime,
        dateOfPlay: LocalDate,
        scores: List<PlayerScoreRequest>
    ): PlayResponse? {
        return try {
            val response = ApiClient.client.post("plays") {
                contentType(ContentType.Application.Json)
                setBody(CreatePlayRequest(gameId!!, playtime, dateOfPlay, scores))
            }
            response.body<PlayResponse>()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun findGames(
        name: String?,
        ownerNames: List<String>?,
        playerId: Int?,
        coop: Boolean?,
        genre: String?,
        excludeGenre: String?,
        minPlayers: Int?,
        maxPlayers: Int?,
        maxWeight: Double?,
        maxTime: LocalTime?,
        tags: List<String>?,
        excludeTags: List<String>?
    ): List<BoardGameResponse> {
        return try {
            val response = ApiClient.client.get("games") {
                name?.takeIf { it.isNotBlank() }?.let { parameter("name", it.trim()) }
                if (!ownerNames.isNullOrEmpty()) {
                    parameter("ownerNames", ownerNames.joinToString(","))
                }
                playerId?.let { parameter("playerId", it) }
                coop?.let { parameter("coop", it) }
                genre?.takeIf { it.isNotBlank() }?.let { parameter("genre", it.trim()) }
                excludeGenre?.takeIf { it.isNotBlank() }?.let { parameter("excludeGenre", it.trim()) }
                minPlayers?.let { parameter("minPlayers", it) }
                maxPlayers?.let { parameter("maxPlayers", it) }
                maxWeight?.let { parameter("maxWeight", it) }
                maxTime?.let { parameter("maxTime", it.toString()) }
                if (!tags.isNullOrEmpty()) {
                    parameter("tags", tags.joinToString(","))
                }
                if (!excludeTags.isNullOrEmpty()) {
                    parameter("excludeTags", excludeTags.joinToString(","))
                }
            }

            if (!response.status.isSuccess()) {
                val errorBody = response.bodyAsText()
                println("API Error [${response.status}]: $errorBody")
                emptyList()
            } else {
                response.body()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun findGameByName(name: String): BoardGameResponse? {
        return try {
            ApiClient.client.get("games/$name").body()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun createBorrowing(
        instanceId: Int,
        borrowerId: Int,
        borrowDate: LocalDate,
        returnDate: LocalDate?
    ): BoardGameResponse? {
        return try {
            val result = ApiClient.client.post("borrowings") {
                contentType(ContentType.Application.Json)
                setBody(CreateBorrowingRequest(instanceId, borrowerId, borrowDate, returnDate))
            }
            result.body<BoardGameResponse>()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun getActiveBorrowing(playerId: Int, date: LocalDate): List<BorrowingResponse> {
        return try {
            ApiClient.client.get("borrowings/active?playerId=$playerId&date=$date")
                .body<List<BorrowingResponse>>()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getBorrowingsFrom(ownerId: Int): List<BorrowingResponse> {
        return try {
            ApiClient.client.get("borrowings/from/$ownerId").body<List<BorrowingResponse>>()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getBorrowingsTo(borrowerId: Int): List<BorrowingResponse> {
        return try {
            ApiClient.client.get("borrowings/to/$borrowerId")
                .body<List<BorrowingResponse>>()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun returnBorrowing(borrowingId: Int, date: LocalDate?): BoardGameResponse? {
        return try {
            ApiClient.client.patch("borrowings/$borrowingId/return") {
                contentType(ContentType.Application.Json)
                setBody(date)
            }.body<BoardGameResponse>()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun getGameStatistics(
        playerId: Int,
        gameId: Int?,
        from: LocalDate?,
        to: LocalDate?
    ): GameStatisticsReport? {
        return try {
            ApiClient.client.get("statistics/games?playerId=$playerId&gameId=$gameId&from=$from&to=$to")
                .body<GameStatisticsReport>()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun getPlayStatistics(
        gameId: Int?,
        from: LocalDate,
        to: LocalDate
    ): PlayStatisticsReport? {
        return try {
            ApiClient.client.get("statistics/plays?gameId=$gameId&from=$from&to=$to")
                .body<PlayStatisticsReport>()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}