package com.example.wkgp_front

import com.example.wkgp_front.dto.LoginRequest
import com.example.wkgp_front.dto.RegisterRequest
import com.example.wkgp_front.dto.TagPreferenceDto
import com.example.wkgp_front.dto.UpdateAccountPreferencesRequest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class SharedCommonTest {

    @Test
    fun sayHelloFormatsName() {
        assertEquals("Hello, Anna!", sayHello("Anna"))
    }

    @Test
    fun greetingUsesCurrentPlatformName() {
        assertEquals("Hello, ${getPlatform().name}!", Greeting().greet())
    }

    @Test
    fun localDateSerializerRoundTripsIsoDate() {
        val date = LocalDate.parse("2026-12-06")
        val encoded = Json.encodeToString(LocalDateSerializer, date)
        val decoded = Json.decodeFromString(LocalDateSerializer, encoded)

        assertEquals(date, decoded)
    }

    @Test
    fun localTimeSerializerRoundTripsIsoTime() {
        val time = LocalTime.parse("15:40")
        val encoded = Json.encodeToString(LocalTimeSerializer, time)
        val decoded = Json.decodeFromString(LocalTimeSerializer, encoded)

        assertEquals(time, decoded)
    }

    @Test
    fun loginRequestJsonRoundTrips() {
        val request = LoginRequest("anna@example.com", 1234)
        val json = Json.encodeToString(request)
        val decoded = Json.decodeFromString<LoginRequest>(json)

        assertEquals(request, decoded)
    }

    @Test
    fun registerRequestPreservesOptionalPreferences() {
        val request = RegisterRequest(
            email = "anna@example.com",
            name = "Anna",
            pin = 1234,
            maxWeight = 3.5,
            prefTime = LocalTime.parse("18:30")
        )

        val json = Json.encodeToString(request)
        val decoded = Json.decodeFromString<RegisterRequest>(json)

        assertEquals(request, decoded)
    }

    @Test
    fun preferencesRequestJsonRoundTripsTagPreferences() {
        val request = UpdateAccountPreferencesRequest(
            maxWeight = 2.0,
            prefTime = LocalTime.parse("20:00"),
            tagPreferences = listOf(
                TagPreferenceDto("Strategiczne", true),
                TagPreferenceDto("DuzeLosowanie", false)
            )
        )

        val json = Json.encodeToString(request)
        val decoded = Json.decodeFromString<UpdateAccountPreferencesRequest>(json)

        assertEquals(request, decoded)
    }
}
