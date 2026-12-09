package com.example.homepageproject.util

import android.content.Context

/**
 * Remembers who is logged in. Other pages (Profile, My Rental, Rent button) can read it:
 *   SessionManager.getUserId(this), getUsername(this), getPhone(this)
 * The Profile page must call SessionManager.clear(this) when the user logs out.
 */
object SessionManager {
    private const val PREF = "karflex_session"
    private const val KEY_ID = "user_id"
    private const val KEY_USERNAME = "username"
    private const val KEY_PHONE = "phone"

    fun saveUser(context: Context, userId: Int, username: String, phone: String) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
            .putInt(KEY_ID, userId)
            .putString(KEY_USERNAME, username)
            .putString(KEY_PHONE, phone)
            .apply()

        context.getSharedPreferences("karflex_prefs", Context.MODE_PRIVATE).edit()
            .putInt(KEY_ID, userId)
            .putString(KEY_USERNAME, username)
            .putString(KEY_PHONE, phone)
            .apply()
    }

    fun getUserId(context: Context): Int =
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).getInt(KEY_ID, -1)

    fun getUsername(context: Context): String =
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(KEY_USERNAME, "") ?: ""

    fun getPhone(context: Context): String =
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(KEY_PHONE, "") ?: ""

    fun isLoggedIn(context: Context): Boolean = getUserId(context) != -1

    fun clear(context: Context) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().clear().apply()
        context.getSharedPreferences("karflex_prefs", Context.MODE_PRIVATE).edit().clear().apply()
    }
}
