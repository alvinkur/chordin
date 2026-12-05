package com.example.chordin.data.repository

import com.example.chordin.data.model.Song
import com.example.chordin.data.sample.SampleData

/** Daftar lagu statis bawaan aplikasi. */
object LocalSongRepository : SongRepository {
    override val songs: List<Song> get() = SampleData.songs

    override fun song(id: String): Song = SampleData.song(id)
}
