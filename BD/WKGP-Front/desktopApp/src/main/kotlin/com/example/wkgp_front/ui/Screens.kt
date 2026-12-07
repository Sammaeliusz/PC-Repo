package com.example.wkgp_front.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Divider
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedButton
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import java.lang.Math.abs


@Composable
fun CatalogScreen(gameService: GameService, onRefresh: () -> Unit) {
    var games by remember { mutableStateOf<List<BoardGameResponse>>(emptyList()) }
    var nameInput by remember { mutableStateOf("") }
    var ownerNamesInput by remember { mutableStateOf("") }
    var playerIdInput by remember { mutableStateOf("") }
    var genreInput by remember { mutableStateOf("") }
    var excludeGenreInput by remember { mutableStateOf("") }
    var minPlayersInput by remember { mutableStateOf("") }
    var maxPlayersInput by remember { mutableStateOf("") }
    var maxWeightInput by remember { mutableStateOf("") }
    var maxTimeInput by remember { mutableStateOf("") }
    var tagsInput by remember { mutableStateOf("") }
    var excludeTagsInput by remember { mutableStateOf("") }
    var coopOnly by remember { mutableStateOf<Boolean?>(null) } // null = Any, true = Yes, false = No
    var showFilters by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val loadGames = {
        scope.launch {
            val name = nameInput.ifBlank { null }
            val ownerNames = ownerNamesInput.split(",").map { it.trim() }.filter { it.isNotBlank() }
                .ifEmpty { null }
            val playerId = playerIdInput.toIntOrNull()
            val genre = genreInput.ifBlank { null }
            val excludeGenre = excludeGenreInput.ifBlank { null }
            val minPlayers = minPlayersInput.toIntOrNull()
            val maxPlayers = maxPlayersInput.toIntOrNull()
            val maxWeight = maxWeightInput.toDoubleOrNull()
            val maxTime = if (maxTimeInput.isBlank()) null else try {
                LocalTime.parse(maxTimeInput.trim())
            } catch (e: Exception) {
                null
            }
            val tags =
                tagsInput.split(",").map { it.trim() }.filter { it.isNotBlank() }.ifEmpty { null }
            val excludeTags =
                excludeTagsInput.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    .ifEmpty { null }

            val hasFilters =
                name != null || ownerNames != null || playerId != null || coopOnly != null ||
                        !genre.isNullOrBlank() || !excludeGenre.isNullOrBlank() ||
                        minPlayers != null || maxPlayers != null || maxWeight != null ||
                        maxTime != null || tags != null || excludeTags != null

            games = if (!hasFilters) {
                gameService.getPublicGames()
            } else {
                gameService.findGames(
                    name = name,
                    ownerNames = ownerNames,
                    playerId = playerId,
                    coop = coopOnly,
                    genre = genre,
                    excludeGenre = excludeGenre,
                    minPlayers = minPlayers,
                    maxPlayers = maxPlayers,
                    maxWeight = maxWeight,
                    maxTime = maxTime,
                    tags = tags,
                    excludeTags = excludeTags
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        games = gameService.getPublicGames()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Board Game Catalog (${games.size})", style = MaterialTheme.typography.h5)
            Row {
                Button(onClick = { showFilters = !showFilters }) {
                    Text(if (showFilters) "Hide Filters" else "Filter Catalog")
                }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { loadGames(); onRefresh() }) {
                    Text("Refresh")
                }
            }
        }
        Spacer(Modifier.height(8.dp))

        if (showFilters) {
            Card(Modifier.fillMaxWidth().padding(bottom = 12.dp), elevation = 2.dp) {
                Column(Modifier.padding(12.dp)) {
                    Text("Filter Parameters", style = MaterialTheme.typography.subtitle1)
                    Spacer(Modifier.height(8.dp))

                    // Row 1: Game Name & Owner Names
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("Game Name") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = ownerNamesInput,
                            onValueChange = { ownerNamesInput = it },
                            label = { Text("Owner Names (comma sep)") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))

                    // Row 2: Genre & Exclude Genre (NOT)
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = genreInput,
                            onValueChange = { genreInput = it },
                            label = { Text("Genre") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = excludeGenreInput,
                            onValueChange = { excludeGenreInput = it },
                            label = { Text("Exclude Genre (NOT)") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))

                    // Row 3: Include Tags & Exclude Tags (NOT)
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = tagsInput,
                            onValueChange = { tagsInput = it },
                            label = { Text("Include Tags (comma sep)") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = excludeTagsInput,
                            onValueChange = { excludeTagsInput = it },
                            label = { Text("Exclude Tags (NOT, comma sep)") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))

                    // Row 4: Min Players & Max Players
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = minPlayersInput,
                            onValueChange = { minPlayersInput = it },
                            label = { Text("Min Players") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = maxPlayersInput,
                            onValueChange = { maxPlayersInput = it },
                            label = { Text("Max Players") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))

                    // Row 5: Max Weight & Max Time
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = maxWeightInput,
                            onValueChange = { maxWeightInput = it },
                            label = { Text("Max Weight") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = maxTimeInput,
                            onValueChange = { maxTimeInput = it },
                            label = { Text("Max Time (HH:mm)") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))

                    // Row 6: Player ID & Co-op Toggle
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = playerIdInput,
                            onValueChange = { playerIdInput = it },
                            label = { Text("Player ID (Preferences)") },
                            modifier = Modifier.weight(1f)
                        )

                        val coopLabel = when (coopOnly) {
                            true -> "Co-op: Yes"
                            false -> "Co-op: No"
                            null -> "Co-op: Any"
                        }
                        Button(
                            onClick = {
                                coopOnly = when (coopOnly) {
                                    null -> true
                                    true -> false
                                    false -> null
                                }
                            },
                            modifier = Modifier.weight(1f).align(Alignment.CenterVertically)
                        ) {
                            Text(coopLabel)
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { loadGames() }) {
                            Text("Apply Filters")
                        }
                        OutlinedButton(onClick = {
                            nameInput = ""
                            ownerNamesInput = ""
                            playerIdInput = ""
                            genreInput = ""
                            excludeGenreInput = ""
                            minPlayersInput = ""
                            maxPlayersInput = ""
                            maxWeightInput = ""
                            maxTimeInput = ""
                            tagsInput = ""
                            excludeTagsInput = ""
                            coopOnly = null
                            scope.launch { games = gameService.getPublicGames() }
                        }) {
                            Text("Reset Filters")
                        }
                    }
                }
            }
        }

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(games) { game ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), elevation = 3.dp) {
                    Column(Modifier.padding(12.dp)) {
                        Text(game.name, style = MaterialTheme.typography.h6)
                        Text("Genre: ${game.genre} | Players: ${game.minPlayers}-${game.maxPlayers} | Time: ${game.time}")
                        Text("Weight: ${game.weight} | Co-op: ${if (game.coop) "Yes" else "No"}")
                        if (game.owners.isNotEmpty()) {
                            Text(
                                "Owners: ${game.owners.joinToString(", ")}",
                                style = MaterialTheme.typography.subtitle2
                            )
                        }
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

@Composable
fun CollectionScreen(
    instances: List<InstanceResponse>,
    players: List<PlayerResponse>,
    gameService: GameService,
    onRefresh: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var showForm by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var availableOnly by remember { mutableStateOf(false) }

    val nameState = rememberTextFieldState()
    val weightState = rememberTextFieldState()
    val minPState = rememberTextFieldState()
    val maxPState = rememberTextFieldState()
    val timeState = rememberTextFieldState()
    val genreState = rememberTextFieldState()
    val ratingState = rememberTextFieldState()
    val tagsState = rememberTextFieldState()
    val isCoopState = remember { mutableStateOf(false) }

    val playerMap = remember(players) { players.associateBy({ it.id }, { it.name }) }

    val indexedInstances = remember(instances) {
        val counts = mutableMapOf<Int, Int>()
        instances.map { inst ->
            val count = counts.getOrDefault(inst.gameId, 0) + 1
            counts[inst.gameId] = count
            inst to count
        }
    }

    val filteredInstances = remember(indexedInstances, searchQuery, availableOnly) {
        indexedInstances.filter { [inst, _] ->
            val matchesSearch = inst.gameName.contains(searchQuery, ignoreCase = true)
            val matchesAvailability = !availableOnly || inst.available
            matchesSearch && matchesAvailability
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Game Collection (${filteredInstances.size}/${instances.size})",
                style = MaterialTheme.typography.h5
            )
            Row {
                Button(onClick = { showForm = !showForm }) {
                    Text(if (showForm) "Close Form" else "+ Add Game")
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = onRefresh) { Text("Refresh") }
            }
        }
        Spacer(Modifier.height(8.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Filter collection by name") },
                modifier = Modifier.weight(2f)
            )
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Checkbox(checked = availableOnly, onCheckedChange = { availableOnly = it })
                Text("Available Only")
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
                        Checkbox(
                            checked = isCoopState.value,
                            onCheckedChange = { isCoopState.value = it })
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
                        if(kotlin.math.abs(minP) > kotlin.math.abs(maxP)){
                            statusMsg = "Min player must be lower or equal max player number"
                            return@Button
                        }
                        if(ratingState.text.toString().toIntOrNull() != null){
                            if(ratingState.text.toString().toInt()>10){
                                statusMsg = "Rating can't be greater than 10"
                            }
                            if(ratingState.text.toString().toInt()<1){
                                statusMsg = "Rating can't be lower than 1"
                            }
                        }
                        val tags = tagsState.text.toString().split(",").map { it.trim() }
                            .filter { it.isNotEmpty() }

                        scope.launch {
                            if (gameService.addToCollection(
                                    name = nameState.text.toString().trim(),
                                    weight = kotlin.math.abs(weight),
                                    minPlayers = kotlin.math.abs(minP),
                                    maxPlayers = kotlin.math.abs(maxP),
                                    time = time,
                                    genre = genreState.text.toString().trim().ifEmpty { "General" },
                                    coop = isCoopState.value,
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

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(filteredInstances) { [item, instanceNum] ->
                val ownerName = playerMap[item.ownerId] ?: "Unknown Owner"
                val ratingUpdateState = rememberTextFieldState(item.rating.toString())
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), elevation = 3.dp) {
                    Row(
                        Modifier.padding(12.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                "${item.gameName} — $instanceNum. instance",
                                style = MaterialTheme.typography.h6
                            )
                            Text("Game ID: ${item.gameId} | Owner: $ownerName ")
                            //Text("Current rating: ${item.rating}")
                            Row {
                                OutlinedTextField(
                                    state = ratingUpdateState,
                                    label = { Text("Rating 1-10 (opt)") },
                                    modifier = Modifier.width(100.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Button(onClick = {
                                    val intRating = ratingUpdateState.text.toString().toIntOrNull()
                                    if(intRating != null) {
                                        scope.launch {
                                            gameService.rateInstance(item.gameId,intRating)
                                        }
                                        onRefresh()
                                    }
                                }) { Text("Update") }
                            }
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

@Composable
fun PlaysScreen(
    plays: List<PlayResponse>,
    games: List<BoardGameResponse>,
    players: List<PlayerResponse>,
    currentPlayer: PlayerResponse?,
    gameService: GameService,
    onRefresh: () -> Unit
) {
    var showFormP by remember { mutableStateOf(false) }
    var playerNumberInput by remember { mutableStateOf("2") }
    var searchQuery by remember { mutableStateOf("") }

    val filteredPlays = remember(plays, searchQuery) {
        plays.filter { play ->
            play.gameName.contains(searchQuery, ignoreCase = true) ||
                    play.scores.any { it.playerName.contains(searchQuery, ignoreCase = true) }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Plays list (${filteredPlays.size}/${plays.size})",
                style = MaterialTheme.typography.h5
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = playerNumberInput,
                    onValueChange = { playerNumberInput = it },
                    label = { Text("Players") },
                    modifier = Modifier.width(90.dp)
                )
                Spacer(Modifier.width(8.dp))
                Button(onClick = {
                    if (playerNumberInput.toIntOrNull() != null) showFormP = !showFormP
                }) {
                    Text(if (showFormP) "Close Form" else "+ Add Play")
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = onRefresh) { Text("Refresh") }
            }
        }
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Filter plays by game or player name") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        if (showFormP) {
            var nameInput by remember { mutableStateOf("") }
            var playtimeInput by remember { mutableStateOf("") }
            var dateOfPlayInput by remember { mutableStateOf("") }
            val numPlayer = kotlin.math.abs(playerNumberInput.toIntOrNull() ?: 2)

            val playerStates = remember(numPlayer, currentPlayer) {
                List(numPlayer) { index ->
                    mutableStateOf(if (index == 0 && currentPlayer != null) currentPlayer.id.toString() else "")
                }
            }
            val scoreStates = remember(numPlayer) { List(numPlayer) { mutableStateOf("") } }
            val placeStates = remember(numPlayer) { List(numPlayer) { mutableStateOf("") } }
            var statusMsg by remember { mutableStateOf<String?>(null) }
            val scope = rememberCoroutineScope()
            val playerMap = remember(players) { players.associateBy({ it.id }, { it.name }) }

            Card(Modifier.fillMaxWidth().padding(bottom = 12.dp), elevation = 4.dp) {
                Column(Modifier.padding(16.dp)) {
                    Text("Add Play Session", style = MaterialTheme.typography.h6)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Game Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = playtimeInput,
                            onValueChange = { playtimeInput = it },
                            label = { Text("Playtime (HH:MM)") },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        OutlinedTextField(
                            value = dateOfPlayInput,
                            onValueChange = { dateOfPlayInput = it },
                            label = { Text("Date (YYYY-MM-DD)") },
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
                            if (index == 0 && currentPlayer != null) {
                                playerStates[0].value = currentPlayer.id.toString()
                            }

                            val currentIdInt = playerStates[index].value.toIntOrNull()
                            val resolvedName =
                                if (currentIdInt != null) playerMap[currentIdInt] ?: "" else ""

                            Text("Player ${index + 1} ${if (resolvedName.isNotBlank()) "($resolvedName)" else ""}")

                            Row(Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = playerStates[index].value,
                                    onValueChange = {
                                        if (index != 0 || currentPlayer == null) {
                                            playerStates[index].value = it
                                        }
                                    },
                                    label = { Text("Player ID") },
                                    enabled = index != 0 || currentPlayer == null,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                OutlinedTextField(
                                    value = scoreState.value,
                                    onValueChange = { scoreState.value = it },
                                    label = { Text("Score") },
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                OutlinedTextField(
                                    value = placeStates[index].value,
                                    onValueChange = { placeStates[index].value = it },
                                    label = { Text("Place") },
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
                            if (nameInput.isBlank() || playtimeInput.isBlank() || dateOfPlayInput.isBlank()) {
                                statusMsg = "Fill game name, playtime and date of play properly."
                                return@Button
                            }
                            scope.launch {
                                val gameId: Int? = gameService.findGameByName(nameInput)?.id
                                if (gameId == null) {
                                    statusMsg = "Game not found"
                                    return@launch
                                }
                                val timeToParse =
                                    if (playtimeInput.length == 5) "$playtimeInput:00" else playtimeInput
                                val playtime = try {
                                    LocalTime.parse(timeToParse)
                                } catch (e: Exception) {
                                    statusMsg = "Invalid playtime format. Use HH:MM"
                                    return@launch
                                }
                                val dateOfPlay = try {
                                    LocalDate.parse(dateOfPlayInput)
                                } catch (e: Exception) {
                                    statusMsg = "Invalid date format. Use YYYY-MM-DD"
                                    return@launch
                                }

                                val scores: MutableList<PlayerScoreRequest> = mutableListOf()
                                for (i in 0 until numPlayer) {
                                    val pId = playerStates[i].value.toIntOrNull()
                                    val sc = scoreStates[i].value.toIntOrNull()
                                    val pl = placeStates[i].value.toIntOrNull()
                                    if (pId == null || sc == null || pl == null) {
                                        statusMsg =
                                            "Fill all player IDs, scores, and places correctly."
                                        return@launch
                                    }
                                    if(kotlin.math.abs(pl) > numPlayer){
                                        statusMsg =
                                            "Place number is greater than number of players"
                                        return@launch
                                    }
                                    scores.add(PlayerScoreRequest(pId, pl, kotlin.math.abs(sc)))
                                }

                                if (gameService.addPlay(
                                        gameId,
                                        playtime,
                                        dateOfPlay,
                                        scores
                                    ) != null
                                ) {
                                    statusMsg = "Added!"
                                    showFormP = false
                                    onRefresh()
                                } else {
                                    statusMsg = "Failed to add play session."
                                }
                            }
                        }
                    ) {
                        Text("Save Play")
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(filteredPlays) { play ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), elevation = 3.dp) {
                    Column(Modifier.padding(12.dp)) {
                        Text(play.gameName, style = MaterialTheme.typography.h6)
                        Text("Played on: ${play.dateOfPlay} | Duration: ${play.playtime}")
                        for ((playerId, playerName, place, points) in play.scores) {
                            Text("• Player: $playerName | Points: $points | Place: $place")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BorrowingsScreen(
    instances: List<InstanceResponse>,
    players: List<PlayerResponse>,
    currentPlayer: PlayerResponse?,
    gameService: GameService,
    onRefresh: () -> Unit
) {
    var lentBorrowings by remember { mutableStateOf<List<BorrowingResponse>>(emptyList()) }
    var receivedBorrowings by remember { mutableStateOf<List<BorrowingResponse>>(emptyList()) }
    var instanceIdInput by remember { mutableStateOf("") }
    var borrowerIdInput by remember { mutableStateOf("") }
    var borrowDateInput by remember { mutableStateOf("") }
    var returnDateInput by remember { mutableStateOf("") }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val loadBorrowings = {
        if (currentPlayer != null) {
            scope.launch {
                try {
                    lentBorrowings = gameService.getBorrowingsFrom(currentPlayer.id)
                    receivedBorrowings = gameService.getBorrowingsTo(currentPlayer.id)
                } catch (e: Exception) {
                    statusMsg = "Failed to load borrowings: ${e.localizedMessage}"
                }
            }
        }
    }

    LaunchedEffect(currentPlayer?.id) {
        loadBorrowings()
    }

    val allBorrowingsSorted = remember(lentBorrowings, receivedBorrowings) {
        val combined = (lentBorrowings + receivedBorrowings).distinctBy { it.id }
        combined.sortedWith(compareBy(nullsLast()) { it.returnDate })
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Borrowings Management", style = MaterialTheme.typography.h5)

            OutlinedButton(onClick = {
                loadBorrowings()
                onRefresh()
            }) {
                Text("Refresh")
            }
        }
        Spacer(Modifier.height(12.dp))

        Card(Modifier.fillMaxWidth(), elevation = 2.dp) {
            Column(Modifier.padding(12.dp)) {
                Text("Lend a Game Instance", style = MaterialTheme.typography.h6)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = instanceIdInput,
                        onValueChange = { instanceIdInput = it },
                        label = { Text("Instance ID") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = borrowerIdInput,
                        onValueChange = { borrowerIdInput = it },
                        label = { Text("Borrower ID") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = borrowDateInput,
                        onValueChange = { borrowDateInput = it },
                        label = { Text("Borrow Date (YYYY-MM-DD)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = returnDateInput,
                        onValueChange = { returnDateInput = it },
                        label = { Text("Return Date (opt YYYY-MM-DD)") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    val instanceId = instanceIdInput.toIntOrNull()
                    val borrowerId = borrowerIdInput.toIntOrNull()
                    val bDate = try { LocalDate.parse(borrowDateInput.trim()) } catch (e: Exception) { null }
                    val rDate = if (returnDateInput.isBlank()) null else try { LocalDate.parse(returnDateInput.trim()) } catch (e: Exception) { null }

                    if (instanceId != null && borrowerId != null && bDate != null) {
                        if (currentPlayer != null && borrowerId == currentPlayer.id) {
                            statusMsg = "You cannot borrow a game to yourself!"
                            return@Button
                        }

                        scope.launch {
                            try {
                                val res = gameService.createBorrowing(instanceId, borrowerId, bDate, rDate)
                                if (res != null) {
                                    statusMsg = "Borrowing recorded successfully!"
                                    instanceIdInput = ""
                                    borrowerIdInput = ""
                                    borrowDateInput = ""
                                    returnDateInput = ""
                                    loadBorrowings()
                                    onRefresh()
                                } else {
                                    statusMsg = "Failed to record borrowing. Check ownership."
                                }
                            } catch (e: Exception) {
                                statusMsg = "Error: ${e.message}"
                            }
                        }
                    } else {
                        statusMsg = "Please provide valid IDs and a valid borrow date (YYYY-MM-DD)."
                    }
                }) {
                    Text("Lend Game")
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(
            "Active & Past Borrowings (Sorted by Soonest Return)",
            style = MaterialTheme.typography.subtitle1
        )

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(
                items = allBorrowingsSorted,
                key = { borrowing -> borrowing.id }
            ) { borrowing ->
                val isMyLending = currentPlayer != null && borrowing.ownerId == currentPlayer.id

                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), elevation = 1.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Game: ${borrowing.gameName} [${if (isMyLending) "Lent out" else "Borrowed by me"}]",
                                style = MaterialTheme.typography.subtitle2
                            )
                            Text("Instance ID: ${borrowing.instanceId} | Borrowed: ${borrowing.borrowDate}")
                            Text(
                                "Due Return: ${borrowing.returnDate ?: "No due date"}",
                                color = MaterialTheme.colors.primary
                            )
                        }

                        val today = kotlin.time.Clock.System.todayIn(TimeZone.currentSystemDefault())

                        if (isMyLending) {
                            Button(onClick = {
                                scope.launch {
                                    try {
                                        val updated = gameService.returnBorrowing(borrowing.id, today)
                                        if (updated != null) {
                                            statusMsg = "Game returned successfully."
                                            loadBorrowings()
                                            onRefresh()
                                        } else {
                                            statusMsg = "Failed to process return."
                                        }
                                    } catch (e: Exception) {
                                        statusMsg = "Error returning: ${e.message}"
                                    }
                                }
                            }) {
                                Text("Return")
                            }
                        }
                    }
                }
            }
        }

        statusMsg?.let { Text(it, color = MaterialTheme.colors.primary) }
    }
}

@Composable
fun FriendsAndPreferencesScreen(
    currentPlayer: PlayerResponse?,
    gameService: GameService,
    onRefresh: () -> Unit
) {
    var friends by remember { mutableStateOf<List<PlayerResponse>>(emptyList()) }
    var allPlayers by remember { mutableStateOf<List<PlayerResponse>>(emptyList()) }
    var friendNameInput by remember { mutableStateOf("") }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    var maxWeightInput by remember { mutableStateOf("") }
    var prefTimeInput by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    // Sync input fields when currentPlayer data loads or updates
    LaunchedEffect(currentPlayer) {
        currentPlayer?.maxWeight?.let { maxWeightInput = it.toString() }
        currentPlayer?.prefTime?.let { prefTimeInput = it.toString() }
    }

    LaunchedEffect(Unit) {
        friends = gameService.getMyFriends()
        allPlayers = gameService.getPlayers()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Friends & Preferences", style = MaterialTheme.typography.h5)
        Spacer(Modifier.height(12.dp))

        Card(Modifier.fillMaxWidth(), elevation = 2.dp) {
            Column(Modifier.padding(12.dp)) {
                Text("My Preferences (Registration Settings)", style = MaterialTheme.typography.h6)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = maxWeightInput,
                        onValueChange = { maxWeightInput = it },
                        label = { Text("Max Weight (opt)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = prefTimeInput,
                        onValueChange = { prefTimeInput = it },
                        label = { Text("Pref Time HH:mm (opt)") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    val mw = maxWeightInput.toDoubleOrNull()
                    val pt = if (prefTimeInput.isBlank()) null else try {
                        LocalTime.parse(prefTimeInput.trim())
                    } catch (e: Exception) {
                        null
                    }
                    scope.launch {
                        val success = gameService.changePreferences(
                            maxWeight = mw,
                            prefTime = pt,
                            tagPreferences = emptyList()
                        )
                        statusMsg = if (success) "Preferences updated successfully!" else "Failed to update preferences."
                        if (success) onRefresh()
                    }
                }) {
                    Text("Save Preferences")
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Card(Modifier.fillMaxWidth(), elevation = 2.dp) {
            Column(Modifier.padding(12.dp)) {
                Text("Add Friend by Name", style = MaterialTheme.typography.h6)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = friendNameInput,
                        onValueChange = { friendNameInput = it },
                        label = { Text("Friend Name") },
                        modifier = Modifier.weight(1f)
                    )
                    Button(onClick = {
                        // Ensure players list is loaded before checking
                        if (allPlayers.isEmpty()) {
                            statusMsg = "Still loading players, please try again in a moment."
                            return@Button
                        }

                        val targetPlayer = allPlayers.firstOrNull {
                            it.name.equals(friendNameInput.trim(), ignoreCase = true)
                        }
                        if (targetPlayer != null) {
                            scope.launch {
                                val success = gameService.addFriend(targetPlayer.id)
                                statusMsg = if (success) "Friend added successfully!" else "Failed to add friend."
                                if (success) {
                                    friends = gameService.getMyFriends()
                                    friendNameInput = ""
                                    onRefresh()
                                }
                            }
                        } else {
                            statusMsg = "Player with name '$friendNameInput' not found."
                        }
                    }) {
                        Text("Add Friend")
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Text("My Friends (${friends.size})", style = MaterialTheme.typography.subtitle1)
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(friends) { friend ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), elevation = 1.dp) {
                    Column(Modifier.padding(8.dp)) {
                        Text(friend.name, style = MaterialTheme.typography.subtitle2)
                        Text("Email: ${friend.email}", style = MaterialTheme.typography.caption)
                    }
                }
            }
        }

        statusMsg?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colors.primary)
        }
    }
}

@Composable
fun PreferencesScreen(
    currentPlayer: PlayerResponse?,
    gameService: GameService,
    onRefresh: () -> Unit
) {
    FriendsAndPreferencesScreen(currentPlayer, gameService, onRefresh)
}

@Composable
fun StatisticsScreen(
    currentPlayer: PlayerResponse?,
    gameService: GameService,
    onRefresh: () -> Unit
) {
    var allPlayers by remember { mutableStateOf<List<PlayerResponse>>(emptyList()) }
    var allInstances by remember { mutableStateOf<List<InstanceResponse>>(emptyList()) }
    var allPlays by remember { mutableStateOf<List<PlayResponse>>(emptyList()) }
    var friendsMap by remember { mutableStateOf(emptyMap<Int, List<PlayerResponse>>()) }
    var borrowingsList by remember { mutableStateOf<List<BorrowingResponse>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(currentPlayer) {
        scope.launch {
            isLoading = true
            allPlayers = gameService.getPlayers()
            allInstances = gameService.getCollection(available = null)
            allPlays = gameService.getPlays(null, null)
            borrowingsList = gameService.getBorrowingsFrom(currentPlayer?.id ?: 0)

            val fMap = mutableMapOf<Int, List<PlayerResponse>>()
            if (currentPlayer != null) {
                fMap[currentPlayer.id] = gameService.getMyFriends()
            }
            friendsMap = fMap
            isLoading = false
        }
    }

    val sortedPlayers = remember(allPlayers, currentPlayer) {
        if (currentPlayer == null) allPlayers
        else listOf(currentPlayer) + allPlayers.filter { it.id != currentPlayer.id }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Statistics Dashboard", style = MaterialTheme.typography.h5)
            Button(onClick = onRefresh) { Text("Refresh") }
        }
        Spacer(Modifier.height(12.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(sortedPlayers) { player ->
                    val isMe = currentPlayer != null && player.id == currentPlayer.id
                    val gamesOwned = allInstances.count { it.ownerId == player.id }
                    val friendCount = friendsMap[player.id]?.size ?: 0

                    var wins = 0
                    var losses = 0
                    allPlays.forEach { play ->
                        play.scores.forEach { score ->
                            if (score.playerId == player.id) {
                                if (score.place == 1) wins++ else losses++
                            }
                        }
                    }

                    val lentCount = borrowingsList.count { it.ownerId == player.id }
                    val borrowedCount = borrowingsList.count { it.borrowerId == player.id }

                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        elevation = if (isMe) 6.dp else 2.dp,
                        backgroundColor = if (isMe) MaterialTheme.colors.primary.copy(alpha = 0.08f) else MaterialTheme.colors.surface
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                text = "${player.name} ${if (isMe) "(You — Logged In)" else ""}",
                                style = MaterialTheme.typography.h6
                            )
                            Spacer(Modifier.height(4.dp))
                            Divider()
                            Spacer(Modifier.height(6.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("🏆 Wins: $wins")
                                    Text("❌ Losses: $losses")
                                    Text("📦 Games Owned: $gamesOwned")
                                }
                                Column {
                                    Text("👥 Friends: $friendCount")
                                    Text("📤 Games Lent: $lentCount")
                                    Text("📥 Games Borrowed: $borrowedCount")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}