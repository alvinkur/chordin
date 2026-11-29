package com.example.chordin.navigation

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.Saver
import com.example.chordin.core.ui.Tab

/** Tumpukan halaman sederhana. Bisa diganti Navigation 3 kalau sudah dibutuhkan. */
class Navigator(initial: List<Route>) {
    private val stack = mutableStateListOf<Route>().apply { addAll(initial) }

    val current: Route get() = stack.last()
    val canGoBack: Boolean get() = stack.size > 1

    /** Kunci unik tiap halaman, dipakai untuk menyimpan state-nya. */
    val keys: List<String> get() = stack.mapIndexed { index, route -> "$index:$route" }

    fun push(route: Route) {
        if (stack.last() != route) stack.add(route)
    }

    fun pop() {
        if (stack.size > 1) stack.removeAt(stack.lastIndex)
    }

    fun replace(route: Route) {
        stack[stack.lastIndex] = route
    }

    fun reset(vararg routes: Route) {
        stack.clear()
        stack.addAll(routes)
    }

    fun openTab(tab: Tab) {
        val route = when (tab) {
            Tab.Home -> Route.Home
            Tab.Library -> Route.Library
            Tab.Learn -> Route.Learn()
            Tab.Plus -> Route.Subscribe()
            Tab.Profile -> Route.Profile
        }
        if (route == Route.Home) reset(Route.Home) else reset(Route.Home, route)
    }

    companion object {
        val Saver = Saver<Navigator, ArrayList<Route>>(
            save = { ArrayList(it.stack) },
            restore = { Navigator(it) },
        )
    }
}
