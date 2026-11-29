package com.example.chordin.data

/** Saklar untuk melihat state error di desain. Ubah, lalu Run ulang. */
object DemoConfig {
    const val SERVER_REACHABLE = true        // false: Splash "Server belum kejangkau"
    const val HOME_LOAD_FAILS = false        // true: Home "Daftar lagu gagal dimuat"
    const val HAND_TRACKER_AVAILABLE = true  // false: "Pelacak tangan gagal dimuat"
    const val START_AS_PREMIUM = false       // true: tampilan user Premium
}
