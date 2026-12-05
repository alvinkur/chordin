package com.example.chordin.data.model

/**
 * Paket langganan ChordIn Plus. Harga di sini masih contoh untuk mode demo;
 * ganti saat Google Play Billing dipasang.
 */
enum class PlusPlan(val label: String, val priceRupiah: Int, val months: Int, val period: String) {
    Monthly("Bulanan", 29_000, 1, "bulan"),
    Yearly("Tahunan", 249_000, 12, "tahun");

    val price: String get() = formatRupiah(priceRupiah)

    /** Harga per bulan, dibulatkan ke bawah. */
    val pricePerMonth: Int get() = priceRupiah / months

    /** Persen hemat dibanding membayar bulanan terus; 0 untuk paket bulanan itu sendiri. */
    val savingsPercent: Int
        get() {
            val full = Monthly.priceRupiah * months
            return if (this == Monthly || full <= 0) 0 else (full - priceRupiah) * 100 / full
        }
}

/** 29000 menjadi "Rp 29.000". Tidak bergantung pada locale perangkat. */
fun formatRupiah(amount: Int): String {
    val digits = Math.abs(amount).toString()
    val grouped = digits.reversed().chunked(3).joinToString(".").reversed()
    return (if (amount < 0) "-Rp " else "Rp ") + grouped
}
