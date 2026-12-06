package com.example.wkgp_front

import kotlin.test.Test
import kotlin.test.assertEquals

class SharedLogicAndroidHostTest {

    @Test
    fun androidPlatformNameIsPresent() {
        assertEquals(true, getPlatform().name.startsWith("Android "))
    }

    @Test
    fun androidGreetingMatchesPlatform() {
        assertEquals("Hello, ${getPlatform().name}!", Greeting().greet())
    }
}