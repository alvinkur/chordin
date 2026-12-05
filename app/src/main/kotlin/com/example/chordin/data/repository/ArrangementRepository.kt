package com.example.chordin.data.repository

import android.util.Log
import com.example.chordin.data.model.Arrangement
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

/** Penyimpanan ulikan milik akun yang sedang masuk. */
interface ArrangementRepository {
    /** Semua ulikan akun ini, yang terbaru dulu. Dokumen rusak dilewati. */
    suspend fun list(): List<Arrangement>

    suspend fun save(arrangement: Arrangement)

    suspend fun delete(id: String)
}

/** Ulikan di Firestore: `users/{uid}/arrangements/{id}`. Hanya pemilik yang boleh mengaksesnya (lihat firestore.rules). */
class FirestoreArrangementRepository(
    private val firestore: () -> FirebaseFirestore = { FirebaseFirestore.getInstance() },
    private val auth: () -> FirebaseAuth = { FirebaseAuth.getInstance() },
) : ArrangementRepository {
    private fun collection() = firestore().collection("users")
        .document(checkNotNull(auth().currentUser?.uid) { "Belum masuk" })
        .collection("arrangements")

    override suspend fun list(): List<Arrangement> =
        collection().get().await().documents
            .mapNotNull { doc ->
                CatalogMapper.arrangementFromMap(doc.id, doc.data ?: emptyMap())
                    .also { if (it == null) Log.w(TAG, "Ulikan ${doc.id} rusak, dilewati") }
            }
            .sortedByDescending { it.updatedAt }

    override suspend fun save(arrangement: Arrangement) {
        collection().document(arrangement.id).set(CatalogMapper.arrangementToMap(arrangement)).await()
    }

    override suspend fun delete(id: String) {
        collection().document(id).delete().await()
    }

    private companion object {
        const val TAG = "ArrangementRepo"
    }
}

/** Penyimpanan di memori, untuk tes dan default ketika Firestore tidak dipakai. */
class InMemoryArrangementRepository(initial: List<Arrangement> = emptyList()) : ArrangementRepository {
    private val items = initial.associateBy { it.id }.toMutableMap()

    override suspend fun list(): List<Arrangement> = items.values.sortedByDescending { it.updatedAt }

    override suspend fun save(arrangement: Arrangement) {
        items[arrangement.id] = arrangement
    }

    override suspend fun delete(id: String) {
        items.remove(id)
    }
}

private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { cont.resume(it) }
    addOnFailureListener { cont.resumeWithException(it) }
}
