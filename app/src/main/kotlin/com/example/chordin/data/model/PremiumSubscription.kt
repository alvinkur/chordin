package com.example.chordin.data.model

import java.util.Calendar
import java.util.TimeZone

/**
 * Langganan ChordIn Plus milik satu akun: paket aktif, kapan dibeli, dan kapan berakhir.
 * Semua waktu dalam milidetik epoch. Fungsi di sini murni, jadi waktu "sekarang" selalu dioper
 * dari luar dan mudah diuji.
 */
data class PremiumSubscription(
    val plan: PlusPlan,
    /** Tanggal pembelian. Tidak berubah saat perpanjangan selagi masih aktif. */
    val purchasedAt: Long,
    val expiresAt: Long,
) {
    enum class Status { Active, ExpiringSoon, Expired }

    fun isActive(now: Long): Boolean = now < expiresAt

    /** Sisa hari, dibulatkan ke atas supaya hari terakhir masih terhitung 1 hari. 0 kalau sudah berakhir. */
    fun daysLeft(now: Long): Int =
        if (!isActive(now)) 0 else ((expiresAt - now + DAY_MS - 1) / DAY_MS).toInt()

    fun status(now: Long): Status = when {
        !isActive(now) -> Status.Expired
        daysLeft(now) <= EXPIRING_SOON_DAYS -> Status.ExpiringSoon
        else -> Status.Active
    }

    /**
     * Hasil perpanjangan dengan [plan]. Selagi masih aktif, masa baru ditambahkan di belakang tanggal
     * berakhir (sisa tidak hangus) dan tanggal beli tetap. Kalau sudah berakhir, mulai dari [now].
     */
    fun renewed(plan: PlusPlan, now: Long): PremiumSubscription =
        if (isActive(now)) {
            copy(plan = plan, expiresAt = addMonths(expiresAt, plan.months))
        } else {
            start(plan, now)
        }

    companion object {
        const val EXPIRING_SOON_DAYS = 7
        private const val DAY_MS = 24L * 60 * 60 * 1000

        fun start(plan: PlusPlan, now: Long): PremiumSubscription =
            PremiumSubscription(plan, purchasedAt = now, expiresAt = addMonths(now, plan.months))
    }
}

/** Tambah [months] bulan kalender (31 Jan + 1 bulan jatuh di akhir Februari, bukan 30 hari). */
internal fun addMonths(millis: Long, months: Int, zone: TimeZone = TimeZone.getDefault()): Long =
    Calendar.getInstance(zone).apply {
        timeInMillis = millis
        add(Calendar.MONTH, months)
    }.timeInMillis

private val MONTHS_ID = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember",
)

/** 1 Januari 2027. Tidak bergantung pada locale perangkat. */
fun formatDateId(millis: Long, zone: TimeZone = TimeZone.getDefault()): String {
    val c = Calendar.getInstance(zone).apply { timeInMillis = millis }
    return "${c.get(Calendar.DAY_OF_MONTH)} ${MONTHS_ID[c.get(Calendar.MONTH)]} ${c.get(Calendar.YEAR)}"
}
