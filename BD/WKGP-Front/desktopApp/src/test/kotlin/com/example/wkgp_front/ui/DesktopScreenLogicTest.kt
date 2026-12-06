package com.example.wkgp_front.ui

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class DesktopScreenLogicTest {

    @Test
    fun positiveIntRejectsZeroAndNegativeValues() {
        assertEquals(7, parsePositiveInt(" 7 "))
        assertNull(parsePositiveInt("0"))
        assertNull(parsePositiveInt("-2"))
        assertNull(parsePositiveInt("abc"))
    }

    @Test
    fun collectionFormParsesValidDataAndNormalizesValues() {
        val form = parseCollectionForm(
            name = "  Brass  ",
            weight = "3.2",
            minPlayers = "2",
            maxPlayers = "4",
            time = "01:30",
            genre = " ",
            coop = false,
            rating = "",
            tags = "Strategia, Ekonomia, Strategia "
        )

        assertNotNull(form)
        assertEquals("Brass", form.name)
        assertEquals(3.2, form.weight)
        assertEquals(2, form.minPlayers)
        assertEquals(4, form.maxPlayers)
        assertEquals(LocalTime.parse("01:30"), form.time)
        assertEquals("General", form.genre)
        assertNull(form.rating)
        assertEquals(listOf("Strategia", "Ekonomia", "Strategia"), form.tags)
    }

    @Test
    fun collectionFormRejectsInvalidRangeOrRating() {
        assertNull(
            parseCollectionForm(
                name = "Game",
                weight = "2",
                minPlayers = "5",
                maxPlayers = "3",
                time = "01:00",
                genre = "Strategy",
                coop = false,
                rating = "5",
                tags = ""
            )
        )
        assertNull(
            parseCollectionForm(
                name = "Game",
                weight = "2",
                minPlayers = "1",
                maxPlayers = "4",
                time = "01:00",
                genre = "Strategy",
                coop = false,
                rating = "11",
                tags = ""
            )
        )
    }

    @Test
    fun playFormParsesAllRequiredFields() {
        val form = parsePlayForm(
            name = "  Azul ",
            playtime = "00:45",
            dateOfPlay = "2026-12-06",
            playerRows = listOf(
                PlayPlayerData(playerId = 10, place = 1, points = 85),
                PlayPlayerData(playerId = 11, place = 2, points = 72)
            )
        )

        assertNotNull(form)
        assertEquals("Azul", form.name)
        assertEquals(LocalTime.parse("00:45"), form.playtime)
        assertEquals(LocalDate.parse("2026-12-06"), form.dateOfPlay)
        assertEquals(2, form.scores.size)
    }

    @Test
    fun playFormRejectsMissingPlayerDataOrInvalidDate() {
        assertNull(
            parsePlayForm(
                name = "Azul",
                playtime = "00:45",
                dateOfPlay = "not-a-date",
                playerRows = listOf(PlayPlayerData(10, 1, 85))
            )
        )
        assertNull(
            parsePlayForm(
                name = "Azul",
                playtime = "00:45",
                dateOfPlay = "2026-12-06",
                playerRows = listOf(PlayPlayerData(10, 1, 85), null)
            )
        )
    }

    @Test
    fun idPairRequiresTwoPositiveIds() {
        assertEquals(12 to 34, parseIdPair("12", "34"))
        assertNull(parseIdPair("12", "0"))
        assertNull(parseIdPair("x", "34"))
    }
}
