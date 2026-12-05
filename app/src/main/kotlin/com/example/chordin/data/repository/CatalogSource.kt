package com.example.chordin.data.repository

/** Keadaan pengambilan katalog dari server. Data bawaan selalu tersedia di semua keadaan. */
enum class CatalogState { Loading, Ready, Failed }

/** Sumber status katalog, supaya layar bisa menampilkan loading atau pemberitahuan offline. */
interface CatalogSource {
    val state: CatalogState

    /** Ambil ulang katalog dari server. */
    fun refresh()
}

/** Katalog bawaan yang tidak perlu menunggu apa pun. */
object LocalCatalog : CatalogSource {
    override val state: CatalogState get() = CatalogState.Ready

    override fun refresh() = Unit
}
