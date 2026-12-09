package com.example.homepageproject.util

import java.security.MessageDigest

object PasswordUtil {
    /** SHA-256 hex, so plain passwords are never stored in the database. */
    fun hash(password: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(password.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}
