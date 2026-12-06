package com.example.wkgp_front

import kotlin.test.Test
import kotlin.test.assertEquals

class SharedLogicWebTest {

    @Test
    fun webPlatformNameIsPresent() {
        assertEquals(true, getPlatform().name.isNotBlank())
    }

    @Test
    fun webGreetingMatchesPlatform() {
        assertEquals("Hello, ${getPlatform().name}!", Greeting().greet())
    }
}