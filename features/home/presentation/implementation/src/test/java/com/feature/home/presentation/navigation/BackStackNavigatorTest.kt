package com.feature.home.presentation.navigation

import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Test

class BackStackNavigatorTest {
    private data object First : NavKey

    private data object Second : NavKey

    private data object Third : NavKey

    private val backStack = mutableListOf<NavKey>(First)
    private val navigator = BackStackNavigator(backStack)

    @Test
    fun navigateOpensTheKeyOnTop() {
        navigator.navigate(Second)

        assertEquals(listOf(First, Second), backStack)
    }

    @Test
    fun backClosesTheTopButNeverTheLastScreen() {
        navigator.navigate(Second)
        navigator.back()
        navigator.back()

        assertEquals(listOf<NavKey>(First), backStack)
    }

    @Test
    fun replaceAllLeavesOnlyTheNewKey() {
        navigator.navigate(Second)
        navigator.replaceAll(Third)

        assertEquals(listOf<NavKey>(Third), backStack)
    }
}
