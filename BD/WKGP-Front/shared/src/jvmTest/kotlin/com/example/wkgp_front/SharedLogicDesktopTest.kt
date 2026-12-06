package com.example.wkgp_front

import kotlin.test.Test
import kotlin.test.assertEquals

class SharedLogicDesktopTest {

    @Test
    fun desktopPlatformHasJvmName() {
        assertEquals(true, getPlatform().name.startsWith("Java "))
    }

    @Test
    fun desktopGreetingMatchesPlatform() {
        assertEquals("Hello, ${getPlatform().name}!", Greeting().greet())
    }
}