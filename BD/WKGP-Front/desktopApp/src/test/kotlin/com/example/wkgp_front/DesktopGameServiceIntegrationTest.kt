package com.example.wkgp_front

import com.example.wkgp_front.api.GameService
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.serialization.json.Json
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.Test

class DesktopGameServiceIntegrationTest {

    private fun createClient(
        handler: (method: String, path: String) -> Pair<HttpStatusCode, String>
    ): HttpClient {
        val engine = MockEngine { request ->
            val (status, body) = handler(request.method.value, request.url.encodedPath)
            respond(
                content = body,
                status = status,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }

        return HttpClient(engine) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                })
            }
        }
    }

    @Test
    fun loginSucceedsWithBackendToken(): Unit = runBlocking {
        val service = GameService(createClient { method, path ->
            assertEquals("POST", method)
            assertEquals("/auth/login", path)
            HttpStatusCode.OK to """
                {"token":"test-token","player":{"id":7,"email":"anna@example.com","name":"Anna","maxWeight":3.5,"prefTime":"18:30"}}
            """.trimIndent()
        })

        val token = service.login("anna@example.com", 1234)

        assertEquals("test-token", token)
    }

    @Test
    fun registrationAndLoginFlowSucceeds(): Unit = runBlocking {
        val service = GameService(createClient { method, path ->
            when (path) {
                "/auth/register" -> {
                    assertEquals("POST", method)
                    HttpStatusCode.OK to "{}"
                }
                "/auth/login" -> {
                    assertEquals("POST", method)
                    HttpStatusCode.OK to """
                        {"token":"registered-token","player":{"id":8,"email":"new@example.com","name":"Nowy","maxWeight":null,"prefTime":null}}
                    """.trimIndent()
                }
                else -> HttpStatusCode.NotFound to "{}"
            }
        })

        assertTrue(service.register("new@example.com", "Nowy", 4321))
        assertEquals("registered-token", service.login("new@example.com", 4321))
    }

    @Test
    fun catalogBackendDataIsMappedToBoardGames(): Unit = runBlocking {
        val service = GameService(createClient { method, path ->
            assertEquals("GET", method)
            assertEquals("/games", path)
            HttpStatusCode.OK to """
                [{"id":1,"name":"Brass","weight":3.9,"minPlayers":2,"maxPlayers":4,"time":"02:00","genre":"Economics","coop":false,"tags":["Strategy"]}]
            """.trimIndent()
        })

        val games = service.getPublicGames()

        assertEquals(1, games.size)
        assertEquals("Brass", games.single().name)
        assertEquals(LocalTime.parse("02:00"), games.single().time)
    }

    @Test
    fun addToCollectionCallsBackendAndReturnsSuccess(): Unit = runBlocking {
        val service = GameService(createClient { method, path ->
            assertEquals("POST", method)
            assertEquals("/collection", path)
            HttpStatusCode.Created to "{}"
        })

        val added = service.addToCollection(
            name = "Azul",
            weight = 1.8,
            minPlayers = 2,
            maxPlayers = 4,
            time = LocalTime.parse("00:45"),
            genre = "Abstract",
            coop = false,
            rating = 8,
            tags = listOf("Family")
        )

        assertTrue(added)
    }

    @Test
    fun collectionBackendDataIsReturned(): Unit = runBlocking {
        val service = GameService(createClient { method, path ->
            assertEquals("GET", method)
            assertEquals("/collection", path)
            HttpStatusCode.OK to """
                [{"id":5,"ownerId":7,"gameId":1,"gameName":"Azul","available":true,"rating":8,"tags":["Family"]}]
            """.trimIndent()
        })

        val instances = service.getCollection(available = false)

        assertEquals(1, instances.size)
        assertEquals("Azul", instances.single().gameName)
        assertTrue(instances.single().available)
    }

    @Test
    fun playAndBorrowingOperationsReturnBackendData(): Unit = runBlocking {
        val service = GameService(createClient { method, path ->
            when (path) {
                "/plays" -> HttpStatusCode.OK to """
                    {"id":12,"gameId":1,"gameName":"Azul","playtime":"00:45","dateOfPlay":"2026-12-06","scores":[]}
                """.trimIndent()
                "/borrowings" -> HttpStatusCode.OK to """
                    {"id":1,"name":"Azul","weight":1.8,"minPlayers":2,"maxPlayers":4,"time":"00:45","genre":"Abstract","coop":false,"tags":[]}
                """.trimIndent()
                else -> HttpStatusCode.NotFound to "{}"
            }
        })

        val play = service.addPlay(
            gameId = 1,
            playtime = LocalTime.parse("00:45"),
            dateOfPlay = LocalDate.parse("2026-12-06"),
            scores = emptyList()
        )
        val borrowing = service.createBorrowing(
            instanceId = 5,
            borrowerId = 9,
            borrowDate = LocalDate.parse("2026-12-06"),
            returnDate = null
        )

        assertNotNull(play)
        assertEquals("Azul", play.gameName)
        assertTrue(borrowing != null)
    }
}
