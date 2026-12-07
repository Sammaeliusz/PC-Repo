package com.example.wkgp_front

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedButton
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.wkgp_front.api.ApiClient
import com.example.wkgp_front.api.GameService
import com.example.wkgp_front.dto.BoardGameResponse
import com.example.wkgp_front.dto.BorrowingResponse
import com.example.wkgp_front.dto.InstanceResponse
import com.example.wkgp_front.dto.PlayResponse
import com.example.wkgp_front.dto.PlayerResponse
import com.example.wkgp_front.ui.BorrowingsScreen
import com.example.wkgp_front.ui.CatalogScreen
import com.example.wkgp_front.ui.CollectionScreen
import com.example.wkgp_front.ui.FriendsAndPreferencesScreen
import com.example.wkgp_front.ui.PlaysScreen
import com.example.wkgp_front.ui.StatisticsScreen
import jdk.internal.joptsimple.internal.Messages.message
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalTime
import kotlin.compareTo

enum class AppTab(val title: String) {
    CATALOG("Games Catalog"),
    COLLECTION("Collection"),
    PLAYS("Play Sessions"),
    BORROWINGS("Borrowings"),
    PREFERENCES("Preferences"),
    STATISTICS("Statistics")
}

@Composable
@androidx.compose.ui.tooling.preview.Preview
fun App() {
    var isLoggedIn by remember { mutableStateOf(false) }
    var isRegisterMode by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf(AppTab.CATALOG) }

    // App-wide backend data
    var currentPlayer by remember { mutableStateOf<PlayerResponse?>(null) }
    var allPlayers by remember { mutableStateOf<List<PlayerResponse>>(emptyList()) }
    var games by remember { mutableStateOf<List<BoardGameResponse>>(emptyList()) }
    var instances by remember { mutableStateOf<List<InstanceResponse>>(emptyList()) }
    var plays by remember { mutableStateOf<List<PlayResponse>>(emptyList()) }
    var borrowings by remember { mutableStateOf<List<BorrowingResponse>>(emptyList()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val emailState = rememberTextFieldState()
    val pinState = rememberTextFieldState()
    val nameState = rememberTextFieldState()
    val maxWeightState = rememberTextFieldState()
    val prefTimeState = rememberTextFieldState()

    val coroutineScope = rememberCoroutineScope()
    val gameService = remember { GameService() }

    fun refreshAllData() {
        coroutineScope.launch {
            currentPlayer = gameService.getMe()
            allPlayers = gameService.getPlayers()
            games = gameService.getPublicGames()
            instances = gameService.getCollection(available = null)
            plays = gameService.getPlays(null, null)

            currentPlayer?.let {
                val fromBorrowings = gameService.getBorrowingsFrom(it.id)
                val toBorrowings = gameService.getBorrowingsTo(it.id)
                borrowings = (fromBorrowings + toBorrowings).distinctBy { b -> b.id }
            }
        }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            if (!isLoggedIn) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Card(modifier = Modifier.width(380.dp).padding(16.dp), elevation = 8.dp) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (isRegisterMode) "Create Account" else "WKGP Board Games",
                                style = MaterialTheme.typography.h5
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            if (isRegisterMode) {
                                OutlinedTextField(
                                    state = nameState,
                                    label = { Text("Name") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            OutlinedTextField(
                                state = emailState,
                                label = { Text("Email") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                state = pinState,
                                label = { Text("PIN (numbers)") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (isRegisterMode) {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    state = maxWeightState,
                                    label = { Text("Max Weight (opt)") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    state = prefTimeState,
                                    label = { Text("Pref Time HH:mm (opt)") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            errorMessage?.let {
                                Text(it, color = MaterialTheme.colors.error)
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            Button(
                                onClick = {
                                    val email = emailState.text.toString().trim()
                                    val pin = pinState.text.toString().trim().toIntOrNull()
                                    if (email.isBlank() || pin == null) {
                                        errorMessage = "Enter valid email and numeric PIN."
                                        return@Button
                                    }

                                    if (isRegisterMode) {
                                        val name = nameState.text.toString().trim()
                                        if (name.isBlank()) {
                                            errorMessage = "Name is required."
                                            return@Button
                                        }
                                        val maxW = maxWeightState.text.toString().trim()
                                            .let { if (it.isEmpty()) null else it.toDoubleOrNull() }
                                        if(maxW != null){
                                            if(maxW > 5.0) {
                                                errorMessage = "Maximum weight is 5"
                                                return@Button
                                            }
                                            if(maxW<0.0){
                                                errorMessage = "Minimum weight is 0"
                                                return@Button
                                            }
                                        }

                                        val pTime = prefTimeState.text.toString().trim().let {
                                            if (it.isEmpty()) null else try {
                                                LocalTime.parse(it)
                                            } catch (_: Exception) {
                                                null
                                            }
                                        }

                                        isLoading = true
                                        coroutineScope.launch {
                                            if (gameService.register(
                                                    email,
                                                    name,
                                                    pin,
                                                    maxW,
                                                    pTime
                                                )
                                            ) {
                                                val token = gameService.login(email, pin)
                                                if (token != null) {
                                                    isLoggedIn = true
                                                    refreshAllData()
                                                } else {
                                                    isRegisterMode = false
                                                    errorMessage = "Registered! Please log in."
                                                }
                                            } else {
                                                errorMessage = "Registration failed."
                                            }
                                            isLoading = false
                                        }
                                    } else {
                                        isLoading = true
                                        coroutineScope.launch {
                                            val token = gameService.login(email, pin)
                                            if (token != null) {
                                                isLoggedIn = true
                                                refreshAllData()
                                            } else {
                                                errorMessage = "Login failed. Check credentials."
                                            }
                                            isLoading = false
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !isLoading
                            ) {
                                Text(if (isRegisterMode) "Register" else "Log In")
                            }

                            TextButton(onClick = {
                                isRegisterMode = !isRegisterMode; errorMessage = null
                            }) {
                                Text(if (isRegisterMode) "Already have an account? Log In" else "No account yet? Register")
                            }
                        }
                    }
                }
            } else {
                Row(modifier = Modifier.fillMaxSize()) {
                    Surface(modifier = Modifier.width(210.dp).fillMaxHeight(), elevation = 4.dp) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("WKGP Manager", style = MaterialTheme.typography.h6)
                            currentPlayer?.let {
                                Text("Hi, ${it.name}", style = MaterialTheme.typography.caption)
                            }
                            Divider(modifier = Modifier.padding(vertical = 12.dp))

                            AppTab.entries.forEach { tab ->
                                TextButton(
                                    onClick = { activeTab = tab },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.textButtonColors(
                                        contentColor = if (activeTab == tab) MaterialTheme.colors.primary else MaterialTheme.colors.onSurface
                                    )
                                ) {
                                    Text(tab.title, modifier = Modifier.fillMaxWidth())
                                }
                            }

                            Spacer(modifier = Modifier.weight(1f))
                            OutlinedButton(
                                onClick = {
                                    isLoggedIn = false
                                    ApiClient.jwtToken = null
                                    emailState.clearText()
                                    pinState.clearText()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Logout")
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight().padding(20.dp)) {
                        when (activeTab) {
                            AppTab.CATALOG -> CatalogScreen(gameService = gameService) { refreshAllData() }
                            AppTab.COLLECTION -> CollectionScreen(
                                instances = instances,
                                players = allPlayers,
                                gameService = gameService
                            ) { refreshAllData() }

                            AppTab.PLAYS -> PlaysScreen(
                                plays = plays,
                                games = games,
                                players = allPlayers,
                                currentPlayer = currentPlayer,
                                gameService = gameService
                            ) { refreshAllData() }

                            AppTab.BORROWINGS -> BorrowingsScreen(
                                instances = instances,
                                players = allPlayers,
                                currentPlayer = currentPlayer,
                                gameService = gameService
                            ) { refreshAllData() }

                            AppTab.PREFERENCES -> FriendsAndPreferencesScreen(
                                currentPlayer = currentPlayer,
                                gameService = gameService
                            ) { refreshAllData() }

                            AppTab.STATISTICS -> StatisticsScreen(
                                currentPlayer = currentPlayer,
                                gameService = gameService
                            ) { refreshAllData() }
                        }
                    }
                }
            }
        }
    }
}

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "WKGP Board Game Manager") {
        App()
    }
}