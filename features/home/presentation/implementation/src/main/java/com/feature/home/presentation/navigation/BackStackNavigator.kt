package com.feature.home.presentation.navigation

import androidx.navigation3.runtime.NavKey
import com.core.architecture.presentation.navigation.Navigator

/** [Navigator] over the activity's back stack, a snapshot-state list that NavDisplay observes. */
internal class BackStackNavigator(private val backStack: MutableList<NavKey>) : Navigator {
    override fun navigate(key: NavKey) {
        backStack.add(key)
    }

    override fun back() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    override fun replaceAll(key: NavKey) {
        backStack.add(key)
        while (backStack.size > 1) backStack.removeAt(0)
    }
}
