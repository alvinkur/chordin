package com.example.chordin.data.repository

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest

data class Account(val name: String, val email: String)

/** Semua urusan akun lewat sini (Firebase Authentication, Email/Password). */
object AuthRepository {
    private val auth get() = FirebaseAuth.getInstance()

    /** Akun yang masih login di HP ini, atau null. */
    fun currentAccount(): Account? = auth.currentUser?.toAccount()

    fun register(
        name: String,
        email: String,
        password: String,
        onSuccess: (Account) -> Unit,
        onError: (String) -> Unit,
    ) {
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            val user = auth.currentUser
            if (!task.isSuccessful || user == null) {
                onError(errorMessage(task.exception, registering = true))
                return@addOnCompleteListener
            }
            // Nama disimpan di profil akun (displayName)
            user.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(name).build())
                .addOnCompleteListener {
                    // Akun sudah jadi. Kalau simpan nama gagal, nama tetap dipakai untuk sesi ini.
                    onSuccess(Account(name, user.email ?: email))
                }
        }
    }

    fun login(
        email: String,
        password: String,
        onSuccess: (Account) -> Unit,
        onError: (String) -> Unit,
    ) {
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            val account = currentAccount()
            if (task.isSuccessful && account != null) onSuccess(account)
            else onError(errorMessage(task.exception, registering = false))
        }
    }

    fun logout() {
        auth.signOut()
    }

    /** Ganti password. Firebase mewajibkan login ulang dengan password sekarang. */
    fun changePassword(
        currentPassword: String,
        newPassword: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        val user = auth.currentUser
        val email = user?.email
        if (user == null || email == null) {
            onError("Sesi berakhir. Masuk lagi untuk mengganti password.")
            return
        }
        val credential = EmailAuthProvider.getCredential(email, currentPassword)
        user.reauthenticate(credential).addOnCompleteListener { reauth ->
            if (!reauth.isSuccessful) {
                val code = (reauth.exception as? FirebaseAuthException)?.errorCode
                onError(
                    if (code == "ERROR_WRONG_PASSWORD") "Password sekarang salah."
                    else errorMessage(reauth.exception, registering = false),
                )
                return@addOnCompleteListener
            }
            user.updatePassword(newPassword).addOnCompleteListener { update ->
                if (update.isSuccessful) onSuccess()
                else onError(errorMessage(update.exception, registering = false))
            }
        }
    }

    private fun FirebaseUser.toAccount(): Account {
        val mail = email.orEmpty()
        val name = displayName?.takeIf { it.isNotBlank() } ?: mail.substringBefore('@')
        return Account(name, mail)
    }

    private fun errorMessage(error: Exception?, registering: Boolean): String {
        val code = (error as? FirebaseAuthException)?.errorCode
        return when {
            error is FirebaseNetworkException ->
                "Tidak ada koneksi. Cek internetmu, lalu coba lagi."
            error is FirebaseTooManyRequestsException ->
                "Terlalu banyak percobaan. Coba lagi nanti."
            code == "ERROR_OPERATION_NOT_ALLOWED" ->
                "Login Email/Password belum diaktifkan di Firebase."
            code == "ERROR_PASSWORD_DOES_NOT_MEET_REQUIREMENTS" ||
                error is FirebaseAuthWeakPasswordException ->
                "Password terlalu lemah. Coba yang lebih panjang dan beragam."
            error is FirebaseAuthUserCollisionException ->
                "Email ini sudah terdaftar. Coba masuk."
            registering && error is FirebaseAuthInvalidCredentialsException ->
                "Format email tidak valid."
            error is FirebaseAuthInvalidCredentialsException ||
                error is FirebaseAuthInvalidUserException ->
                "Email atau password salah. Cek lagi, lalu coba masuk."
            // Pesan asli ditampilkan supaya masalah konfigurasi mudah dilacak
            else -> "Gagal: ${error?.localizedMessage ?: "kesalahan tidak dikenal"}"
        }
    }
}
