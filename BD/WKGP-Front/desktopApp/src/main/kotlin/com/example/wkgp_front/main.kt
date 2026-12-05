package com.example.wkgp_front

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.wkgp_front.api.ApiClient
import com.example.wkgp_front.api.GameService
import com.example.wkgp_front.dto.BoardGameResponse
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalTime

@Composable
@androidx.compose.ui.tooling.preview.Preview
fun App() {
    var isLoggedIn by remember { mutableStateOf(false) }
    var isRegisterMode by remember { mutableStateOf(false) }
    var games by remember { mutableStateOf<List<BoardGameResponse>>(emptyList()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val emailState = rememberTextFieldState()
    val pinState = rememberTextFieldState()

    val nameState = rememberTextFieldState()
    val maxWeightState = rememberTextFieldState()
    val prefTimeState = rememberTextFieldState() // Format: HH:mm (01:30)

    val coroutineScope = rememberCoroutineScope()
    val gameService = remember { GameService() }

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
                                    label = { Text("Max Game Weight (optional, e.g. 3.5)") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    state = prefTimeState,
                                    label = { Text("Preferred Playtime (optional, HH:mm)") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            if (errorMessage != null) {
                                Text(errorMessage!!, color = MaterialTheme.colors.error)
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            Button(
                                onClick = {
                                    val email = emailState.text.toString().trim()
                                    val pin = pinState.text.toString().trim().toIntOrNull()

                                    if (email.isBlank() || pin == null) {
                                        errorMessage = "Enter a valid email and numeric PIN."
                                        return@Button
                                    }

                                    if (isRegisterMode) {
                                        val name = nameState.text.toString().trim()
                                        if (name.isBlank()) {
                                            errorMessage = "Name is required for registration."
                                            return@Button
                                        }

                                        val maxWeightRaw = maxWeightState.text.toString().trim()
                                        val maxWeight =
                                            if (maxWeightRaw.isEmpty()) null else maxWeightRaw.toDoubleOrNull()
                                        if (maxWeightRaw.isNotEmpty() && maxWeight == null) {
                                            errorMessage = "Max weight must be a number (e.g. 3.5)."
                                            return@Button
                                        }

                                        val prefTimeRaw = prefTimeState.text.toString().trim()
                                        val prefTime = if (prefTimeRaw.isEmpty()) null else try {
                                            LocalTime.parse(prefTimeRaw)
                                        } catch (e: Exception) {
                                            errorMessage =
                                                "Preferred time must be HH:mm (e.g. 01:30)."
                                            return@Button
                                        }

                                        isLoading = true
                                        errorMessage = null
                                        coroutineScope.launch {
                                            val registered = gameService.register(
                                                email,
                                                name,
                                                pin,
                                                maxWeight,
                                                prefTime
                                            )
                                            if (registered) {
                                                val token = gameService.login(email, pin)
                                                if (token != null) {
                                                    isLoggedIn = true
                                                    games = gameService.getPublicGames()
                                                } else {
                                                    isRegisterMode = false
                                                    errorMessage = "Registered! Please log in."
                                                }
                                            } else {
                                                errorMessage =
                                                    "Registration failed. Email may already be in use."
                                            }
                                            isLoading = false
                                        }
                                    } else {
                                        isLoading = true
                                        errorMessage = null
                                        coroutineScope.launch {
                                            val token = gameService.login(email, pin)
                                            if (token != null) {
                                                isLoggedIn = true
                                                games = gameService.getPublicGames()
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
                                if (isLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                                } else {
                                    Text(if (isRegisterMode) "Register" else "Log In")
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            TextButton(
                                onClick = {
                                    isRegisterMode = !isRegisterMode
                                    errorMessage = null
                                },
                                enabled = !isLoading
                            ) {
                                Text(
                                    if (isRegisterMode) "Already have an account? Log In"
                                    else "No account yet? Register"
                                )
                            }
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Board Game Catalog", style = MaterialTheme.typography.h4)
                        Button(onClick = {
                            isLoggedIn = false
                            ApiClient.jwtToken = null
                            emailState.clearText()
                            pinState.clearText()
                            nameState.clearText()
                            maxWeightState.clearText()
                            prefTimeState.clearText()
                        }) {
                            Text("Logout")
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(games) { game ->
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                elevation = 4.dp
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(text = game.name, style = MaterialTheme.typography.h6)
                                    Text(text = "Genre: ${game.genre} | Players: ${game.minPlayers}-${game.maxPlayers}")
                                    Text(text = "Co-op: ${game.coop} | Weight: ${game.weight}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "WKGP Desktop Client") {
        App()
    }
}