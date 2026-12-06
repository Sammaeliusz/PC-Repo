package com.example.wkgp_front.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.wkgp_front.api.GameService
import com.example.wkgp_front.dto.BoardGameResponse
import com.example.wkgp_front.dto.InstanceResponse
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.datetime.LocalTime
import kotlinx.serialization.json.Json
import org.junit.Rule
import org.junit.Test

class DesktopUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun catalogShowsHeaderGamesAndRefreshes() {
        var refreshCount = 0
        val game = BoardGameResponse(
            id = 1,
            name = "Brass",
            weight = 3.9,
            minPlayers = 2,
            maxPlayers = 4,
            time = LocalTime.parse("02:00"),
            genre = "Economics",
            coop = false,
            tags = listOf("Strategy")
        )

        composeRule.setContent {
            CatalogScreen(listOf(game)) { refreshCount++ }
        }

        composeRule.onNodeWithText("Board Game Catalog").assertIsDisplayed()
        composeRule.onNodeWithText("Brass").assertIsDisplayed()
        composeRule.onNodeWithText("Tags: Strategy").assertIsDisplayed()
        composeRule.onNodeWithText("Refresh").performClick()

        assert(refreshCount == 1)
    }

    @Test
    fun collectionShowsCountAndCanOpenAddForm() {
        val instance = InstanceResponse(
            id = 5,
            ownerId = 2,
            gameId = 1,
            gameName = "Azul",
            available = true,
            rating = 8,
            tags = listOf("Abstract")
        )

        composeRule.setContent {
            CollectionScreen(
                instances = listOf(instance),
                gameService = GameService(),
                onRefresh = {}
            )
        }

        composeRule.onNodeWithText("Game Collection (1)").assertIsDisplayed()
        composeRule.onNodeWithText("Azul (Copy #5)").assertIsDisplayed()
        composeRule.onNodeWithText("+ Add Game").performClick()
        composeRule.onNodeWithText("Add Game to Collection").assertIsDisplayed()
        composeRule.onNodeWithText("Save to Collection").assertIsDisplayed()
    }

    @Test
    fun collectionFormShowsValidationMessageForIncompleteInput() {
        composeRule.setContent {
            CollectionScreen(
                instances = emptyList(),
                gameService = GameService(),
                onRefresh = {}
            )
        }

        composeRule.onNodeWithText("+ Add Game").performClick()
        composeRule.onNodeWithText("Save to Collection").performClick()
        composeRule.onNodeWithText("Fill Name, Weight, Players, and Time (HH:mm) properly.")
            .assertIsDisplayed()
    }

    @Test
    fun collectionSaveActionCallsBackendAndShowsSuccess() {
        var collectionRequestReceived = false
        var refreshCount = 0
        val engine = MockEngine { request ->
            if (request.url.encodedPath == "/collection") {
                collectionRequestReceived = true
            }
            respond(
                content = "{}",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val httpClient = HttpClient(engine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }
        val gameService = GameService(httpClient)

        composeRule.setContent {
            CollectionScreen(
                instances = emptyList(),
                gameService = gameService,
                onRefresh = { refreshCount++ }
            )
        }

        composeRule.onNodeWithText("+ Add Game").performClick()
        composeRule.onNodeWithText("Name").performTextInput("Azul")
        composeRule.onNodeWithText("Genre").performTextInput("Abstract")
        composeRule.onNodeWithText("Weight (e.g. 2.5)").performTextInput("1.8")
        composeRule.onNodeWithText("Min Players").performTextInput("2")
        composeRule.onNodeWithText("Max Players").performTextInput("4")
        composeRule.onNodeWithText("Time (HH:mm)").performTextInput("00:45")
        composeRule.onNodeWithText("Save to Collection").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            collectionRequestReceived
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            refreshCount == 1
        }
        assert(refreshCount == 1)
    }
}
