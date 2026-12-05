package com.example.chordin

import android.content.pm.ApplicationInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.chordin.data.repository.FirestoreArrangementRepository
import com.example.chordin.data.repository.FirestoreCatalog
import com.example.chordin.data.repository.Repositories
import com.example.chordin.navigation.AppNavigation

class MainActivity : ComponentActivity() {
    private val catalog = FirestoreCatalog()
    private val arrangements = FirestoreArrangementRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Pengisian awal Firestore: hanya build debug, dan hanya lewat extra `seed_catalog`.
        val debuggable = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        catalog.start(seedOnSignIn = debuggable && intent.getBooleanExtra(EXTRA_SEED_CATALOG, false))
        setContent {
            AppNavigation(
                Repositories(
                    chords = catalog, songs = catalog, catalog = catalog,
                    arrangements = arrangements,
                ),
            )
        }
    }

    override fun onDestroy() {
        catalog.stop()
        super.onDestroy()
    }

    private companion object {
        const val EXTRA_SEED_CATALOG = "seed_catalog"
    }
}
