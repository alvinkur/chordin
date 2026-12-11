package com.example.chordin.navigation

import com.example.chordin.core.ui.Tab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigatorTest {
    @Test
    fun `push adds page and pop returns to previous`() {
        val nav = Navigator(listOf(Route.Home))

        nav.push(Route.Profile)
        assertEquals(Route.Profile, nav.current)
        assertTrue(nav.canGoBack)

        nav.pop()
        assertEquals(Route.Home, nav.current)
        assertFalse(nav.canGoBack)
    }

    @Test
    fun `pushing the same page twice is ignored`() {
        val nav = Navigator(listOf(Route.Home))

        nav.push(Route.Home)

        assertEquals(1, nav.keys.size)
        assertEquals(Route.Home, nav.current)
    }

    @Test
    fun `replace swaps only the top page`() {
        val nav = Navigator(listOf(Route.Home, Route.ChordDetail("C")))

        nav.replace(Route.ChordDetail("G"))

        assertEquals(Route.ChordDetail("G"), nav.current)
        assertEquals(2, nav.keys.size)
        nav.pop()
        assertEquals(Route.Home, nav.current)
    }

    @Test
    fun `reset clears history`() {
        val nav = Navigator(listOf(Route.Home, Route.SongDetail("sial")))

        nav.reset(Route.Auth)

        assertEquals(Route.Auth, nav.current)
        assertFalse(nav.canGoBack)
        assertEquals(1, nav.keys.size)
    }

    @Test
    fun `pop keeps at least one page`() {
        val nav = Navigator(listOf(Route.Splash))

        nav.pop()

        assertEquals(Route.Splash, nav.current)
        assertFalse(nav.canGoBack)
    }

    @Test
    fun `opening home tab resets to a single page`() {
        val nav = Navigator(listOf(Route.Home, Route.Library))

        nav.openTab(Tab.Home)

        assertEquals(Route.Home, nav.current)
        assertFalse(nav.canGoBack)
    }

    @Test
    fun `opening another tab keeps home underneath`() {
        val nav = Navigator(listOf(Route.Home, Route.Library))

        nav.openTab(Tab.Profile)

        assertEquals(Route.Profile, nav.current)
        assertTrue(nav.canGoBack)
        nav.pop()
        assertEquals(Route.Home, nav.current)
    }

    @Test
    fun `tab Plus untuk akun Free membuka halaman berlangganan`() {
        val nav = Navigator(listOf(Route.Home))

        nav.openTab(Tab.Plus, premium = false)

        assertEquals(Route.Subscribe(), nav.current)
    }

    @Test
    fun `tab Plus untuk akun premium membuka halaman status Plus`() {
        val nav = Navigator(listOf(Route.Home))

        nav.openTab(Tab.Plus, premium = true)

        assertEquals(Route.PremiumStatus, nav.current)
        nav.pop()
        assertEquals(Route.Home, nav.current)
    }
}
