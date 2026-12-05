package com.example.chordin.data.model

import com.example.chordin.data.repository.Repositories
import java.util.TimeZone

enum class PracticeKind { Chord, Song }

/**
 * Satu entri riwayat latihan. Untuk lagu, [progress] adalah jumlah chord yang sudah dilewati
 * dari [total]; untuk chord keduanya 0.
 */
data class RecentPractice(
    val kind: PracticeKind,
    val key: String,
    val progress: Int = 0,
    val total: Int = 0,
    val timestamp: Long,
)

/** Riwayat latihan terakhir per akun: urutan, serialisasi, dan teks untuk layar. */
object PracticeHistory {
    const val MAX_ENTRIES = 5
    private const val DAY_MS = 86_400_000L

    /** Entri terbaru di depan; entri lama untuk chord/lagu yang sama diganti. */
    fun merge(current: List<RecentPractice>, entry: RecentPractice): List<RecentPractice> =
        (listOf(entry) + current.filterNot { it.kind == entry.kind && it.key == entry.key })
            .take(MAX_ENTRIES)

    fun serialize(list: List<RecentPractice>): String = list.joinToString("\n") {
        listOf(it.kind.name, it.key, it.progress, it.total, it.timestamp).joinToString("\t")
    }

    /** Baris rusak dilewati supaya satu data buruk tidak menghapus seluruh riwayat. */
    fun parse(raw: String?): List<RecentPractice> = raw.orEmpty().lines().mapNotNull { line ->
        val part = line.split("\t")
        if (part.size != 5) return@mapNotNull null
        runCatching {
            RecentPractice(PracticeKind.valueOf(part[0]), part[1], part[2].toInt(), part[3].toInt(), part[4].toLong())
        }.getOrNull()
    }.take(MAX_ENTRIES)

    /** Lagu dilanjutkan dari chord berikutnya; lagu yang sudah selesai mulai dari awal. */
    fun toPractice(entry: RecentPractice): Practice = when (entry.kind) {
        PracticeKind.Chord -> Practice(chordName = entry.key)
        PracticeKind.Song -> Practice(
            songId = entry.key,
            startIndex = if (entry.progress in 1 until entry.total) entry.progress else 0,
        )
    }

    fun dayLabel(
        timestamp: Long,
        now: Long,
        zoneOffset: (Long) -> Int = { TimeZone.getDefault().getOffset(it) },
    ): String {
        val days = Math.floorDiv(now + zoneOffset(now), DAY_MS) - Math.floorDiv(timestamp + zoneOffset(timestamp), DAY_MS)
        return when {
            days <= 0 -> "Hari ini"
            days == 1L -> "Kemarin"
            else -> "$days hari lalu"
        }
    }

    fun subtitle(entry: RecentPractice, now: Long, zoneOffset: (Long) -> Int = { TimeZone.getDefault().getOffset(it) }): String {
        val day = dayLabel(entry.timestamp, now, zoneOffset)
        return when {
            entry.kind == PracticeKind.Chord -> day
            entry.total > 0 && entry.progress >= entry.total -> "Selesai, ${day.replaceFirstChar { it.lowercase() }}"
            entry.progress in 1 until entry.total -> "Sampai chord ${entry.progress + 1} dari ${entry.total}"
            else -> day
        }
    }

    /** Judul untuk layar, atau null kalau chord/lagunya sudah tidak ada di katalog. */
    fun title(entry: RecentPractice, repositories: Repositories): String? = when (entry.kind) {
        PracticeKind.Chord -> runCatching { repositories.chords.chord(entry.key) }.getOrNull()?.let { "Chord ${it.name}" }
        PracticeKind.Song -> runCatching { repositories.songs.song(entry.key) }.getOrNull()?.title
    }
}
