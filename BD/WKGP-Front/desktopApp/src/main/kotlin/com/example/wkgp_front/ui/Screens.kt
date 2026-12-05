package com.example.wkgp_front.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.Button
import androidx.compose.material.Card
import androidx.compose.material.Checkbox
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedButton
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.wkgp_front.api.GameService
import com.example.wkgp_front.dto.BoardGameResponse
import com.example.wkgp_front.dto.BorrowingResponse
import com.example.wkgp_front.dto.InstanceResponse
import com.example.wkgp_front.dto.PlayResponse
import com.example.wkgp_front.dto.PlayerResponse
import com.example.wkgp_front.dto.PlayerScoreRequest
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

// Game Catalogue Screen
@Composable
fun CatalogScreen(games: List<BoardGameResponse>, onRefresh: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Board Game Catalog", style = MaterialTheme.typography.h5)
            Button(onClick = onRefresh) { Text("Refresh") }
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn {
            items(games) { game ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), elevation = 3.dp) {
                    Column(Modifier.padding(12.dp)) {
                        Text(game.name, style = MaterialTheme.typography.h6)
                        Text("Genre: ${game.genre} | Players: ${game.minPlayers}-${game.maxPlayers} | Time: ${game.time}")
                        Text("Weight: ${game.weight} | Co-op: ${if (game.coop) "Yes" else "No"}")
                        if (game.tags.isNotEmpty()) {
                            Text(
                                "Tags: ${game.tags.joinToString(", ")}",
                                style = MaterialTheme.typography.caption
                            )
                        }
                    }
                }
            }
        }
    }
}

// Collection and add a new game screen
@Composable
fun CollectionScreen(
    instances: List<InstanceResponse>,
    gameService: GameService,
    onRefresh: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var showForm by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    val nameState = rememberTextFieldState()
    val weightState = rememberTextFieldState()
    val minPState = rememberTextFieldState()
    val maxPState = rememberTextFieldState()
    val timeState = rememberTextFieldState()
    val genreState = rememberTextFieldState()
    val ratingState = rememberTextFieldState()
    val tagsState = rememberTextFieldState()
    var isCoop by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Game Collection (${instances.size})", style = MaterialTheme.typography.h5)
            Row {
                Button(onClick = { showForm = !showForm }) {
                    Text(if (showForm) "Close Form" else "+ Add Game")
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = onRefresh) { Text("Refresh") }
            }
        }
        Spacer(Modifier.height(12.dp))

        if (showForm) {
            Card(Modifier.fillMaxWidth().padding(bottom = 12.dp), elevation = 4.dp) {
                Column(Modifier.padding(16.dp)) {
                    Text("Add Game to Collection", style = MaterialTheme.typography.h6)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            state = nameState,
                            label = { Text("Name") },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        OutlinedTextField(
                            state = genreState,
                            label = { Text("Genre") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            state = weightState,
                            label = { Text("Weight (e.g. 2.5)") },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        OutlinedTextField(
                            state = minPState,
                            label = { Text("Min Players") },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        OutlinedTextField(
                            state = maxPState,
                            label = { Text("Max Players") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            state = timeState,
                            label = { Text("Time (HH:mm)") },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        OutlinedTextField(
                            state = ratingState,
                            label = { Text("Rating 1-10 (opt)") },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Checkbox(checked = isCoop, onCheckedChange = { isCoop = it })
                        Text("Co-op")
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        state = tagsState,
                        label = { Text("Tags (comma separated)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))

                    statusMsg?.let { Text(it, color = MaterialTheme.colors.primary) }

                    Button(onClick = {
                        val weight = weightState.text.toString().toDoubleOrNull()
                        val minP = minPState.text.toString().toIntOrNull()
                        val maxP = maxPState.text.toString().toIntOrNull()
                        val time = try {
                            LocalTime.parse(timeState.text.toString().trim())
                        } catch (e: Exception) {
                            null
                        }

                        if (nameState.text.isBlank() || weight == null || minP == null || maxP == null || time == null) {
                            statusMsg = "Fill Name, Weight, Players, and Time (HH:mm) properly."
                            return@Button
                        }

                        val tags = tagsState.text.toString().split(",").map { it.trim() }
                            .filter { it.isNotEmpty() }

                        scope.launch {
                            if (gameService.addToCollection(
                                    name = nameState.text.toString().trim(),
                                    weight = weight,
                                    minPlayers = minP,
                                    maxPlayers = maxP,
                                    time = time,
                                    genre = genreState.text.toString().trim().ifEmpty { "General" },
                                    coop = isCoop,
                                    rating = ratingState.text.toString().toIntOrNull(),
                                    tags = tags
                                )
                            ) {
                                statusMsg = "Added!"
                                nameState.clearText()
                                showForm = false
                                onRefresh()
                            } else {
                                statusMsg = "Failed to add game."
                            }
                        }
                    }) {
                        Text("Save to Collection")
                    }
                }
            }
        }

        LazyColumn {
            items(instances) { item ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), elevation = 3.dp) {
                    Row(
                        Modifier.padding(12.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                "${item.gameName} (Copy #${item.id})",
                                style = MaterialTheme.typography.h6
                            )
                            Text("Owner ID: ${item.ownerId} | Rating: ${item.rating ?: "N/A"}")
                            if (item.tags.isNotEmpty()) Text("Tags: ${item.tags.joinToString(", ")}")
                        }
                        Text(
                            text = if (item.available) "Available" else "Borrowed",
                            color = if (item.available) MaterialTheme.colors.primary else MaterialTheme.colors.error
                        )
                    }
                }
            }
        }
    }
}

// Play sessions history and new
@Composable
fun PlaysScreen(
    plays: List<PlayResponse>,
    games: List<BoardGameResponse>,
    players: List<PlayerResponse>,
    gameService: GameService,
    onRefresh: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        var showFormP by remember { mutableStateOf(false) }
        var playerNumberInput by remember { mutableStateOf("") }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Plays list (${plays.size})", style = MaterialTheme.typography.h5)
            Row {
                OutlinedTextField(
                    value = playerNumberInput,
                    onValueChange = { playerNumberInput = it },
                    label = { Text("Players") },
                    modifier = Modifier.width(100.dp)
                )
                Spacer(Modifier.width(8.dp))
                Button(onClick = { showFormP = !showFormP }) {
                    Text(if (showFormP) "Close Form" else "+ Add Play")
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = onRefresh) { Text("Refresh") }
            }
        }
        print(showFormP)
        if (showFormP) {
            var nameInput by remember { mutableStateOf("") }
            var playtimeInput by remember { mutableStateOf("") }
            var dateOfPlayInput by remember { mutableStateOf("") }
            val numPlayer = playerNumberInput.toIntOrNull() ?: 0

            val playerStates = remember(numPlayer) { List(numPlayer) { mutableStateOf("") } }
            val scoreStates = remember(numPlayer) { List(numPlayer) { mutableStateOf("") } }
            val placeStates = remember(numPlayer) { List(numPlayer) { mutableStateOf("") } }
            var statusMsg by remember { mutableStateOf<String?>(null) }
            val scope = rememberCoroutineScope()

            Card(Modifier.fillMaxWidth().padding(bottom = 12.dp), elevation = 4.dp) {
                Column(Modifier.padding(16.dp)) {
                    Text("Add Play", style = MaterialTheme.typography.h6)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = playtimeInput,
                            onValueChange = { playtimeInput = it },
                            label = { Text("Playtime (e.g. 01:02)") },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        OutlinedTextField(
                            value = dateOfPlayInput,
                            onValueChange = { dateOfPlayInput = it },
                            label = { Text("Date (e.g. 01.01.1970)") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))

                    if (numPlayer <= 0) {
                        Text(
                            "Please enter a valid player number above.",
                            color = MaterialTheme.colors.error
                        )
                    } else {
                        scoreStates.forEachIndexed { index, scoreState ->
                            Text("Player ${index + 1}")
                            Row(Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = playerStates[index].value,
                                    onValueChange = { playerStates[index].value = it },
                                    label = { Text("name") },
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                OutlinedTextField(
                                    value = scoreState.value,
                                    onValueChange = { scoreState.value = it },
                                    label = { Text("score") },
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                OutlinedTextField(
                                    value = placeStates[index].value,
                                    onValueChange = { placeStates[index].value = it },
                                    label = { Text("place") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                        }
                    }

                    statusMsg?.let { Text(it, color = MaterialTheme.colors.primary) }

                    Button(
                        enabled = numPlayer > 0,
                        onClick = {
                            var exit = false
                            if (nameInput.isBlank() || playtimeInput.isBlank() || dateOfPlayInput.isBlank()) {
                                statusMsg = "Fill game name, playtime and date of play properly."
                                return@Button
                            }
                            scope.launch {
                                val gameId: Int? = gameService.findGameByName(nameInput)?.id
                                val playtime = LocalTime.parse(playtimeInput)
                                val dateOfPlay = LocalDate.parse(dateOfPlayInput)
                                val scores: MutableList<PlayerScoreRequest> = mutableListOf()

                                scoreStates.forEachIndexed { index, scoreState ->
                                    if (playerStates[index].value.isBlank() || scoreState.value.isBlank() || placeStates[index].value.isBlank()) {
                                        statusMsg = "Fill scores properly."
                                        exit = true
                                        return@forEachIndexed
                                    }
                                    scores.add(
                                        PlayerScoreRequest(
                                            playerStates[index].value.toInt(),
                                            placeStates[index].value.toInt(),
                                            scoreState.value.toInt()
                                        )
                                    )
                                }
                                if (exit) {
                                    return@launch
                                }
                                if (gameService.addPlay(
                                        gameId,
                                        playtime,
                                        dateOfPlay,
                                        scores
                                    ) != null
                                ) {
                                    statusMsg = "Added!"
                                    nameInput = ""
                                    showFormP = false
                                    onRefresh()
                                } else {
                                    statusMsg = "Failed to add play."
                                }
                            }
                        }
                    ) {
                        Text("Save to Collection")
                    }

                }
            }
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn {
            items(plays) { play ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), elevation = 3.dp) {
                    Column(Modifier.padding(12.dp)) {
                        Text(play.gameName, style = MaterialTheme.typography.h6)
                        Text("Play was on: ${play.dateOfPlay} and last: ${play.playtime}")
                        for (score in play.scores) {
                            Text("Player: ${score.playerName} got ${score.points} points and get ${score.place} place")
                        }
                    }
                }
            }
        }
    }
}

// Screen for handling borrowings
@Composable
fun BorrowingsScreen(
    borrowings: List<BorrowingResponse>,
    instances: List<InstanceResponse>,
    players: List<PlayerResponse>,
    gameService: GameService,
    onRefresh: () -> Unit
) {
}

// Preferences of player screen
@Composable
fun PreferencesScreen(currentPlayer: PlayerResponse?, gameService: GameService) {
}

// Statistics screen
@Composable
fun StatisticsScreen(currentPlayer: PlayerResponse?, gameService: GameService) {
}
