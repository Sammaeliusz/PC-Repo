package com.example.wkgp_front.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.wkgp_front.api.ApiClient
import com.example.wkgp_front.api.GameService
import com.example.wkgp_front.dto.*
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import java.time.temporal.TemporalQueries.localDate
import java.util.Calendar
import kotlin.math.abs
import kotlin.time.Clock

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
                        OutlinedTextField(state = nameState, label = { Text("Name") }, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(8.dp))
                        OutlinedTextField(state = genreState, label = { Text("Genre") }, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth()) {
                        OutlinedTextField(state = weightState, label = { Text("Weight (e.g. 2.5)") }, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(8.dp))
                        OutlinedTextField(state = minPState, label = { Text("Min Players") }, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(8.dp))
                        OutlinedTextField(state = maxPState, label = { Text("Max Players") }, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(state = timeState, label = { Text("Time (HH:mm)") }, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(8.dp))
                        OutlinedTextField(state = ratingState, label = { Text("Rating 1-10 (opt)") }, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(8.dp))
                        Checkbox(checked = isCoop, onCheckedChange = { isCoop = it })
                        Text("Co-op")
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(state = tagsState, label = { Text("Tags (comma separated)") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))

                    statusMsg?.let { Text(it, color = MaterialTheme.colors.primary) }

                    Button(onClick = {
                        val weight = weightState.text.toString().toDoubleOrNull()
                        val minP = minPState.text.toString().toIntOrNull()
                        val maxP = maxPState.text.toString().toIntOrNull()
                        val time = try { LocalTime.parse(timeState.text.toString().trim()) } catch (e: Exception) { null }

                        if (nameState.text.isBlank() || weight == null || minP == null || maxP == null || time == null) {
                            statusMsg = "Fill Name, Weight, Players, and Time (HH:mm) properly."
                            return@Button
                        }

                        val tags = tagsState.text.toString().split(",").map { it.trim() }.filter { it.isNotEmpty() }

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
                                )) {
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
                    Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("${item.gameName} (Copy #${item.id})", style = MaterialTheme.typography.h6)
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
        val playerNumber = rememberTextFieldState()
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Plays list (${plays.size})", style = MaterialTheme.typography.h5)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Player number:", style = MaterialTheme.typography.h6)
                OutlinedTextField(playerNumber, Modifier.width(70.dp),)
                Spacer(Modifier.width(8.dp))
                Button(onClick = {
                    if (playerNumber.text.toString().toIntOrNull() != null) {
                        showFormP = !showFormP
                    }
                }) {
                    Text(if (showFormP) "Close Form" else "+ Add Play")
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = onRefresh) { Text("Refresh") }
            }
        }
        print(showFormP)
        if (showFormP) {
            val nameState = rememberTextFieldState()
            val playtimeState = rememberTextFieldState()
            val dateOfPlayState = rememberTextFieldState()
            val numPlayer : Int? = playerNumber.text.toString().toIntOrNull()
            val playerStates = mutableListOf(rememberTextFieldState())
            val scoreStates = mutableListOf(rememberTextFieldState())
            val placeStates = mutableListOf(rememberTextFieldState())
            var statusMsg by remember { mutableStateOf<String?>(null) }
            val scope = rememberCoroutineScope()
            if(numPlayer==null||numPlayer<0){
                return
            }
            var i = 1
            while (i<numPlayer) {
                playerStates.add(rememberTextFieldState())
                scoreStates.add(rememberTextFieldState())
                placeStates.add(rememberTextFieldState())
                i++
            }
            Card(Modifier.fillMaxWidth().padding(bottom = 12.dp), elevation = 4.dp) {
                Column(Modifier.padding(16.dp)) {
                    Text("Add Play", style = MaterialTheme.typography.h6)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(state = nameState, label = { Text("Name") }, modifier = Modifier.height(60.dp))
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth()) {
                        OutlinedTextField(state = playtimeState, label = { Text("Playtime (e.g. 01:02)") }, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(8.dp))
                        OutlinedTextField(state = dateOfPlayState, label = { Text("Date of play (e.g. 01.01.1970)") }, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    for (i in 1..numPlayer) {
                        Text("Player $i ")
                        Row(Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                state = playerStates[i - 1],
                                label = { Text("name") },
                                modifier = Modifier.weight(3f)
                            )
                            Spacer(Modifier.width(8.dp))
                            OutlinedTextField(state = scoreStates[i-1], label = { Text("score") }, modifier = Modifier.weight(2f))
                            Spacer(Modifier.width(8.dp))
                            OutlinedTextField(
                                state = placeStates[i - 1],
                                label = { Text("place") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }


                    statusMsg?.let { Text(it, color = MaterialTheme.colors.primary) }

                    Button(onClick = {
                        var exit: Boolean = false
                        if (nameState.text.isBlank() || playtimeState.text.isBlank() || dateOfPlayState.text.isBlank()) {
                            statusMsg = "Fill game name, playtime and date of play properly."
                            return@Button
                        }
                        scope.launch {
                            val gameId:Int? = gameService.findGameByName(nameState.text.toString())?.id
                            val playtime = LocalTime.parse(playtimeState.text.toString().trim())
                            val dateOfPlay = LocalDate.parse(dateOfPlayState.text.toString().trim())
                            val scores: MutableList<PlayerScoreRequest> = mutableListOf()
                            scoreStates.forEach {
                                if(playerStates[i-1].text.isBlank() || it.text.isBlank()||placeStates[i-1].text.isBlank()) {
                                    statusMsg = "Fill scores properly."
                                    exit = true
                                    return@forEach
                                }
                                scores.add(PlayerScoreRequest(playerStates[i-1].text.toString().toInt(), placeStates[i-1].text.toString().toInt(), it.text.toString().toInt()))
                            }
                            if (exit) {
                                return@launch
                            }
                            if (gameService.addPlay(gameId, playtime, dateOfPlay, scores)!= null) {
                                statusMsg = "Added!"
                                nameState.clearText()
                                showFormP = false
                                onRefresh()
                            } else {
                                statusMsg = "Failed to add play."
                            }
                        }
                        if (exit) {
                            return@Button
                        }
                    }) {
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
                        for(score in play.scores) {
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
fun PreferencesScreen(currentPlayer: PlayerResponse?, gameService: GameService,onRefresh: () -> Unit) {

}

// Statistics screen
@Composable
fun StatisticsScreen(currentPlayer: PlayerResponse?, gameService: GameService,onRefresh: () -> Unit) {
    val scope = rememberCoroutineScope()
    var statType by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    val gameName = rememberTextFieldState()
    val fromDate = rememberTextFieldState()
    val toDate = rememberTextFieldState(initialText = Calendar.getInstance().time.toString())
    var playStatistics: PlayStatisticsReport? = null
    var gameStatistics : GameStatisticsReport? = null
    Column(modifier = Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().height(100.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("${if (statType) "Games" else "Plays"} Statistics", style = MaterialTheme.typography.h5)

        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Button(onClick = { statType = !statType }) {
                Text("Change statistics type")
            }
            Spacer(Modifier.width(8.dp))
            OutlinedTextField(gameName, label = { Text("Game name") }, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            OutlinedTextField(fromDate, label = { Text("From:") }, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            OutlinedTextField(toDate, label = { Text("To:") }, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            OutlinedButton(onClick = {
                scope.launch {
                    val gameId = if (gameName.text.isNotBlank()) {
                        gameService.findGameByName(gameName.text.toString())?.id ?: return@launch
                    } else {
                        null
                    }
                    if(toDate.text.isBlank()||fromDate.text.isBlank()) {
                        return@launch
                    }
                    playStatistics = gameService.getPlayStatistics(
                        gameId,
                        LocalDate.parse(fromDate.text.toString().trim()),
                        LocalDate.parse(toDate.text.toString().trim())
                    )
                    gameStatistics = gameService.getGameStatistics(
                        currentPlayer!!.id,
                        gameId,
                        LocalDate.parse(fromDate.text.toString().trim()),
                        LocalDate.parse(toDate.text.toString().trim())
                    )
                }
            }) { Text("Refresh") }
        }
        if (statType && gameStatistics != null) {
            Spacer(Modifier.height(12.dp))
            LazyColumn {
                items(gameStatistics!!.items) { item ->
                    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), elevation = 3.dp) {
                        Column(Modifier.padding(12.dp)) {
                            Text(item.gameName, style = MaterialTheme.typography.h6)
                            Text("Copies owned: ${item.copiesOwned} with average rating: ${item.averageRating}.")
                            Text("Game was played ${item.totalPlays} times, and borrowed ${item.totalBorrowings} times.")
                        }
                    }
                }

            }
        } else {
            if (playStatistics != null) {
                Spacer(Modifier.height(12.dp))
                Text("Between ${playStatistics!!.from} and ${playStatistics!!.to} players played ${playStatistics!!.totalPlays} times for ${playStatistics!!.averagePlaytimeMinutes} minutes.")
                LazyColumn {
                    items(playStatistics!!.playerBreakdown) { play ->
                        Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), elevation = 3.dp) {
                            Column(Modifier.padding(12.dp)) {
                                Text("Player ${play.playerName} played ${play.gamesPlayed} games, wined ${play.wins} games ang get avarage of ${play.averagePoints} points.")
                            }
                        }
                    }
                }
            }
        }
    }
}
