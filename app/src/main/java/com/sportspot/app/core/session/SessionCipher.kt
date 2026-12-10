package com.sportspot.app.core.session

/** Encrypts the stored session. The app uses [KeystoreCipher]; tests swap in a plain JVM cipher. */
interface SessionCipher {
    fun encrypt(plain: String): String

    /** Returns null if the data can't be decrypted (e.g. the key was reset): the user simply signs in again. */
    fun decrypt(encoded: String): String?
}
