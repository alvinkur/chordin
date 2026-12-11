package com.example.chordin.navigation

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.chordin.core.theme.AppTheme
import com.example.chordin.core.ui.StatusBarIcons
import com.example.chordin.core.ui.Tab
import com.example.chordin.data.AppState
import com.example.chordin.data.model.Chord
import com.example.chordin.data.model.MAX_ARRANGEMENTS_PER_SONG
import com.example.chordin.data.model.Practice
import com.example.chordin.data.model.PremiumSubscription
import com.example.chordin.data.model.formatDateId
import com.example.chordin.data.model.PracticeHistory
import com.example.chordin.data.model.RecentPractice
import com.example.chordin.data.model.Song
import com.example.chordin.data.model.ThemeMode
import com.example.chordin.data.model.canEditArrangements
import com.example.chordin.data.model.forSong
import com.example.chordin.data.model.nextArrangementName
import com.example.chordin.data.model.toArrangement
import com.example.chordin.data.model.isLocked
import com.example.chordin.data.repository.AuthRepository
import com.example.chordin.data.repository.LocalRepositories
import com.example.chordin.data.repository.PracticeHistoryRepository
import com.example.chordin.data.repository.PremiumRepository
import com.example.chordin.data.repository.Repositories
import com.example.chordin.data.repository.ThemeRepository
import com.example.chordin.data.sample.DemoConfig
import com.example.chordin.feature.auth.AuthScreen
import com.example.chordin.feature.home.HomeScreen
import com.example.chordin.feature.learn.LearnScreen
import com.example.chordin.feature.learn.SongFinishedScreen
import com.example.chordin.feature.learn.TrackerErrorScreen
import com.example.chordin.feature.learn.calibration.CalibrationScreen
import com.example.chordin.feature.learn.camera.CameraPermissionScreen
import com.example.chordin.feature.learn.camera.CameraScreen
import com.example.chordin.feature.learn.camera.hasCameraPermission
import com.example.chordin.feature.library.ChordDetailScreen
import com.example.chordin.feature.library.LibraryScreen
import com.example.chordin.feature.plus.PremiumStatusScreen
import com.example.chordin.feature.plus.SubscribePaymentScreen
import com.example.chordin.feature.plus.SubscribeScreen
import com.example.chordin.feature.plus.SubscribeSuccessScreen
import com.example.chordin.feature.profile.ProfileScreen
import com.example.chordin.feature.song.SongDetailScreen
import com.example.chordin.feature.splash.SplashScreen
import java.util.UUID
import kotlinx.coroutines.launch

@Composable
fun AppNavigation(repositories: Repositories = Repositories()) {
    val state = rememberSaveable(saver = AppState.Saver) { AppState() }
    val navigator = rememberSaveable(saver = Navigator.Saver) { Navigator(listOf(Route.Splash)) }
    val holder = rememberSaveableStateHolder()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val openTab: (Tab) -> Unit = { navigator.openTab(it, state.premium) }

    fun loadPremium(email: String) {
        scope.launch {
            val stored = PremiumRepository.read(context, email)
            val subscription = PremiumRepository.readSubscription(context, email)
            // Abaikan hasil kalau pengguna sudah berganti/keluar saat data dibaca
            if (state.email == email) {
                state.subscription = subscription
                // Langganan yang masa aktifnya habis tidak lagi premium; akun lama tanpa tanggal tetap premium
                state.premium = stored && (subscription?.isActive(System.currentTimeMillis()) ?: true)
            }
        }
    }

    // Riwayat latihan dimuat tiap akun berganti (juga setelah proses dipulihkan)
    LaunchedEffect(state.email) {
        if (state.email.isNotBlank()) state.recents = PracticeHistoryRepository.read(context, state.email)
    }

    fun recordPractice(entry: RecentPractice) {
        val email = state.email
        state.recents = PracticeHistory.merge(state.recents, entry)
        val snapshot = state.recents
        scope.launch { PracticeHistoryRepository.save(context, email, snapshot) }
    }

    // Ulikan dimuat tiap akun berganti
    LaunchedEffect(state.email) {
        val email = state.email
        if (email.isBlank()) return@LaunchedEffect
        runCatching { repositories.arrangements.list() }
            .onSuccess { if (state.email == email) state.arrangements = it }
            .onFailure { Log.w("AppNavigation", "Gagal memuat ulikan", it) }
    }

    fun createArrangement(song: Song) {
        if (!canEditArrangements(state.premium)) {
            navigator.push(Route.Subscribe(song.id))
            return
        }
        val existing = state.arrangements.forSong(song.id)
        if (existing.size >= MAX_ARRANGEMENTS_PER_SONG) {
            Toast.makeText(context, "Maksimal $MAX_ARRANGEMENTS_PER_SONG ulikan per lagu.", Toast.LENGTH_SHORT).show()
            return
        }
        val created = song.toArrangement(UUID.randomUUID().toString(), nextArrangementName(existing), System.currentTimeMillis())
        state.arrangements = state.arrangements + created
        scope.launch {
            runCatching { repositories.arrangements.save(created) }.onFailure {
                Log.w("AppNavigation", "Gagal menyimpan ulikan", it)
                state.arrangements = state.arrangements - created
                Toast.makeText(context, "Gagal menyimpan ulikan. Coba lagi.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun updateArrangement(changed: com.example.chordin.data.model.Arrangement) {
        val stamped = changed.copy(updatedAt = System.currentTimeMillis())
        state.arrangements = state.arrangements.map { if (it.id == stamped.id) stamped else it }
        scope.launch {
            runCatching { repositories.arrangements.save(stamped) }.onFailure {
                Log.w("AppNavigation", "Gagal menyimpan perubahan ulikan", it)
                Toast.makeText(context, "Gagal menyimpan perubahan. Coba lagi.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun deleteArrangement(target: com.example.chordin.data.model.Arrangement) {
        state.arrangements = state.arrangements - target
        scope.launch {
            runCatching { repositories.arrangements.delete(target.id) }.onFailure {
                Log.w("AppNavigation", "Gagal menghapus ulikan", it)
                state.arrangements = state.arrangements + target
                Toast.makeText(context, "Gagal menghapus ulikan. Coba lagi.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Tema tersimpan dimuat sekali saat aplikasi dibuka
    LaunchedEffect(Unit) { state.themeMode = ThemeRepository.read(context) }

    fun startPractice(practice: Practice) {
        val next = when {
            !DemoConfig.HAND_TRACKER_AVAILABLE -> Route.TrackerError
            context.hasCameraPermission() -> Route.Calibration(practice)
            else -> Route.CameraPermission(practice)
        }
        navigator.push(next)
    }

    fun openSong(song: Song) {
        when {
            song.isLocked(state.premium) -> navigator.push(Route.Subscribe(song.id))
            // Lagu dengan lirik atau tablatur punya halaman detail; sisanya langsung latihan
            song.premium || song.hasSheet || song.tablature != null -> navigator.push(Route.SongDetail(song.id))
            else -> startPractice(Practice(songId = song.id))
        }
    }

    val darkTheme = when (state.themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }

    CompositionLocalProvider(LocalRepositories provides repositories) {
    AppTheme(darkTheme = darkTheme) {
    val route = navigator.current
    BackHandler(enabled = navigator.canGoBack) { navigator.pop() }
    StatusBarIcons(
        // Latar ungu/kamera selalu butuh ikon terang
        light = darkTheme || route == Route.Splash ||
            route is Route.Calibration || route is Route.Camera,
    )

    // Buang state halaman yang sudah ditutup
    val keys = navigator.keys
    var previousKeys by remember { mutableStateOf(keys) }
    LaunchedEffect(keys) {
        (previousKeys - keys.toSet()).forEach { holder.removeState(it) }
        previousKeys = keys
    }

    holder.SaveableStateProvider(keys.last()) {
        when (route) {
            Route.Splash -> SplashScreen(
                onReady = {
                    val account = AuthRepository.currentAccount()
                    if (account == null) {
                        state.logout()
                        navigator.reset(Route.Auth)
                    } else {
                        state.signIn(account)
                        loadPremium(account.email)
                        navigator.reset(Route.Home)
                    }
                },
            )

            Route.Auth -> AuthScreen(
                onSuccess = {
                    state.signIn(it)
                    loadPremium(it.email)
                    navigator.reset(Route.Home)
                },
            )

            Route.Home -> HomeScreen(
                state = state,
                onTab = openTab,
                onChord = { navigator.push(Route.ChordDetail(it)) },
                onSong = { openSong(it) },
                onContinue = { startPractice(PracticeHistory.toPractice(it)) },
            )

            Route.Library -> LibraryScreen(
                onTab = openTab,
                onChord = { navigator.push(Route.ChordDetail(it)) },
            )

            is Route.ChordDetail -> ChordDetailScreen(
                chord = repositories.chords.chord(route.name),
                onBack = navigator::pop,
                onPractice = { startPractice(Practice(chordName = route.name)) },
            )

            is Route.SongDetail -> {
                val song = repositories.songs.song(route.id)
                SongDetailScreen(
                    song = song,
                    onBack = navigator::pop,
                    onChord = { name ->
                        // Chord hasil transpose bisa belum ada di katalog; jangan buka halaman yang akan crash
                        if (repositories.chords.chords.any { it.name == name }) {
                            navigator.push(Route.ChordDetail(name))
                        } else {
                            Toast.makeText(context, "Diagram jari $name belum tersedia.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onPractice = { startPractice(Practice(songId = route.id)) },
                    premium = state.premium,
                    arrangements = state.arrangements,
                    onCreateArrangement = { createArrangement(song) },
                    onDeleteArrangement = ::deleteArrangement,
                    onChangeArrangement = ::updateArrangement,
                )
            }

            is Route.Subscribe -> if (state.premium) {
                // Rute Subscribe untuk user Premium langsung ke Home
                LaunchedEffect(Unit) { navigator.reset(Route.Home) }
            } else {
                SubscribeScreen(
                    onTab = openTab,
                    onBack = navigator::pop,
                    onCheckout = { plan -> navigator.push(Route.SubscribePayment(route.songId, plan)) },
                )
            }

            is Route.SubscribePayment -> if (state.premium && !route.renew) {
                LaunchedEffect(Unit) { navigator.reset(Route.Home) }
            } else {
                SubscribePaymentScreen(
                    plan = route.plan,
                    onBack = navigator::pop,
                    renew = route.renew,
                    onPaid = {
                        val now = System.currentTimeMillis()
                        val subscription = state.subscription?.renewed(route.plan, now)
                            ?: PremiumSubscription.start(route.plan, now)
                        if (route.renew) {
                            navigator.pop()
                            Toast.makeText(
                                context,
                                "Langganan diperpanjang sampai ${formatDateId(subscription.expiresAt)}.",
                                Toast.LENGTH_LONG,
                            ).show()
                        } else {
                            // Ganti rute dulu supaya pengalihan Premium di atas tidak terpicu
                            navigator.replace(Route.SubscribeSuccess(route.songId))
                        }
                        state.subscription = subscription
                        state.premium = true
                        scope.launch { PremiumRepository.saveSubscription(context, state.email, subscription) }
                    },
                )
            }

            is Route.SubscribeSuccess -> {
                // Berlangganan dari tab Plus mengarah ke lagu pertama yang punya lirik, tempat fitur ulik dipakai
                val song = repositories.songs.song(
                    route.songId ?: repositories.songs.songs.firstOrNull { it.hasSheet }?.id ?: "sial",
                )
                SubscribeSuccessScreen(
                    // Dari lagu terkunci: kembali ke lagu itu. Dari tab Plus: langsung mengulik.
                    continueLabel = if (route.songId != null) "Lanjut ke lagu ${song.title}" else "Mulai mengulik",
                    onContinue = { navigator.reset(Route.Home, Route.SongDetail(song.id)) },
                )
            }

            Route.PremiumStatus -> if (!state.premium) {
                LaunchedEffect(Unit) { navigator.replace(Route.Subscribe()) }
            } else {
                PremiumStatusScreen(
                    subscription = state.subscription,
                    onTab = openTab,
                    onBack = navigator::pop,
                    onRenew = { plan -> navigator.push(Route.SubscribePayment(plan = plan, renew = true)) },
                )
            }

            Route.Profile -> ProfileScreen(
                state = state,
                onTab = openTab,
                onManageSubscription = { navigator.push(Route.PremiumStatus) },
                onThemeChange = { mode ->
                    state.themeMode = mode
                    scope.launch { ThemeRepository.save(context, mode) }
                },
                onLogout = {
                    AuthRepository.logout()
                    state.logout()
                    navigator.reset(Route.Auth)
                },
            )

            is Route.Learn -> LearnScreen(
                premium = state.premium,
                recents = state.recents,
                initialSheet = route.sheet,
                onTab = openTab,
                onPractice = { startPractice(it) },
                onResume = { startPractice(PracticeHistory.toPractice(it)) },
                onPremiumSong = { navigator.push(Route.Subscribe(it.id)) },
            )

            is Route.CameraPermission -> CameraPermissionScreen(
                onBack = navigator::pop,
                onGranted = { navigator.replace(Route.Calibration(route.practice)) },
            )

            is Route.Calibration -> CalibrationScreen(
                onClose = navigator::pop,
                onCameraError = { navigator.replace(Route.TrackerError) },
                onStart = { quad ->
                    navigator.replace(Route.Camera(route.practice.copy(calibration = quad)))
                },
            )

            is Route.Camera -> CameraScreen(
                practice = route.practice,
                onClose = navigator::pop,
                onRecalibrate = { navigator.replace(Route.Calibration(it)) },
                onOtherChord = { navigator.reset(Route.Home, Route.Learn(PickSheet.Chord)) },
                onSongFinished = { id, results -> navigator.replace(Route.SongFinished(id, results)) },
                onTrackerError = { navigator.replace(Route.TrackerError) },
                onProgress = ::recordPractice,
            )

            is Route.SongFinished -> SongFinishedScreen(
                song = repositories.songs.song(route.songId),
                results = route.results,
                onRepeat = {
                    navigator.replace(Route.Calibration(Practice(songId = route.songId)))
                },
                onHome = { navigator.reset(Route.Home) },
            )

            Route.TrackerError -> TrackerErrorScreen(
                onBack = navigator::pop,
                onLibrary = { navigator.openTab(Tab.Library) },
                onHome = { navigator.reset(Route.Home) },
            )
        }
    }
    }
    }
}
