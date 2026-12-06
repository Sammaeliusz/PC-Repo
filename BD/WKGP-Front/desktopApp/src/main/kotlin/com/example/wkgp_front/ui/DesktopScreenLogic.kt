package com.example.wkgp_front.ui

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

data class CollectionFormData(
    val name: String,
    val weight: Double,
    val minPlayers: Int,
    val maxPlayers: Int,
    val time: LocalTime,
    val genre: String,
    val coop: Boolean,
    val rating: Int?,
    val tags: List<String>
)

data class PlayPlayerData(
    val playerId: Int,
    val place: Int,
    val points: Int
)

data class PlayFormData(
    val name: String,
    val playtime: LocalTime,
    val dateOfPlay: LocalDate,
    val scores: List<PlayPlayerData>
)

fun parsePositiveInt(value: String): Int? =
    value.trim().toIntOrNull()?.takeIf { it > 0 }

fun parseLocalTime(value: String): LocalTime? =
    runCatching { LocalTime.parse(value.trim()) }.getOrNull()

fun parseLocalDate(value: String): LocalDate? =
    runCatching { LocalDate.parse(value.trim()) }.getOrNull()

fun parseCollectionForm(
    name: String,
    weight: String,
    minPlayers: String,
    maxPlayers: String,
    time: String,
    genre: String,
    coop: Boolean,
    rating: String,
    tags: String
): CollectionFormData? {
    val parsedWeight = weight.trim().toDoubleOrNull()?.takeIf { it > 0.0 } ?: return null
    val parsedMinPlayers = parsePositiveInt(minPlayers) ?: return null
    val parsedMaxPlayers = parsePositiveInt(maxPlayers) ?: return null
    val parsedTime = parseLocalTime(time) ?: return null
    val parsedName = name.trim()

    if (parsedName.isEmpty() || parsedMinPlayers > parsedMaxPlayers) return null

    val trimmedRating = rating.trim()
    val parsedRating = if (trimmedRating.isEmpty()) {
        null
    } else {
        trimmedRating.toIntOrNull()?.takeIf { it in 1..10 } ?: return null
    }

    val parsedTags = tags.split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    return CollectionFormData(
        name = parsedName,
        weight = parsedWeight,
        minPlayers = parsedMinPlayers,
        maxPlayers = parsedMaxPlayers,
        time = parsedTime,
        genre = genre.trim().ifEmpty { "General" },
        coop = coop,
        rating = parsedRating,
        tags = parsedTags
    )
}

fun parsePlayForm(
    name: String,
    playtime: String,
    dateOfPlay: String,
    playerRows: List<PlayPlayerData?>
): PlayFormData? {
    val parsedName = name.trim()
    val parsedPlaytime = parseLocalTime(playtime) ?: return null
    val parsedDate = parseLocalDate(dateOfPlay) ?: return null

    if (parsedName.isEmpty() || playerRows.isEmpty() || playerRows.any { it == null }) return null

    return PlayFormData(
        name = parsedName,
        playtime = parsedPlaytime,
        dateOfPlay = parsedDate,
        scores = playerRows.filterNotNull()
    )
}

fun parseIdPair(firstId: String, secondId: String): Pair<Int, Int>? {
    val first = parsePositiveInt(firstId) ?: return null
    val second = parsePositiveInt(secondId) ?: return null
    return first to second
}
