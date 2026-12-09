package com.example.homepageproject.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.homepageproject.model.User

/**
 * SQLite helper for KarFlex. Tables follow the ERD in the project case
 * (Users, Vehicle, Rentals). Auth part (Users) is implemented here, the Vehicle
 * and Rentals tables are only created so everyone shares ONE database file.
 */
class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    companion object {
        const val DB_NAME = "karflex.db"
        const val DB_VERSION = 1

        const val TABLE_USERS = "Users"
        const val COL_USER_ID = "UserID"
        const val COL_USERNAME = "Username"
        const val COL_PASSWORD = "Password"
        const val COL_PHONE = "PhoneNumber"

        const val TABLE_VEHICLE = "Vehicle"
        const val TABLE_RENTALS = "Rentals"
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        // UserID always increments (AUTOINCREMENT), Username must be unique (case-insensitive)
        db.execSQL(
            "CREATE TABLE $TABLE_USERS (" +
                    "$COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "$COL_USERNAME TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                    "$COL_PASSWORD TEXT NOT NULL, " +
                    "$COL_PHONE TEXT NOT NULL)"
        )
        db.execSQL(
            "CREATE TABLE $TABLE_VEHICLE (" +
                    "VehicleID INTEGER PRIMARY KEY, " +
                    "ModelName TEXT, Type TEXT, Brand TEXT, PricePerDay INTEGER, " +
                    "Transmission TEXT, Image TEXT, Description TEXT)"
        )
        db.execSQL(
            "CREATE TABLE $TABLE_RENTALS (" +
                    "RentalID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "VehicleID INTEGER NOT NULL REFERENCES $TABLE_VEHICLE(VehicleID), " +
                    "UserID INTEGER NOT NULL REFERENCES $TABLE_USERS($COL_USER_ID), " +
                    "Duration INTEGER NOT NULL, StartDate TEXT NOT NULL, Status TEXT NOT NULL)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_RENTALS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_VEHICLE")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    /** True if the username is already used by another user. */
    fun isUsernameTaken(username: String): Boolean {
        readableDatabase.rawQuery(
            "SELECT 1 FROM $TABLE_USERS WHERE $COL_USERNAME = ? LIMIT 1",
            arrayOf(username)
        ).use { return it.moveToFirst() }
    }

    /** Inserts a new user. Returns the new UserID, or -1 if it failed. */
    fun registerUser(username: String, passwordHash: String, phoneNumber: String): Long {
        val values = ContentValues().apply {
            put(COL_USERNAME, username)
            put(COL_PASSWORD, passwordHash)
            put(COL_PHONE, phoneNumber)
        }
        return writableDatabase.insert(TABLE_USERS, null, values)
    }

    fun getUserByUsername(username: String): User? {
        readableDatabase.rawQuery(
            "SELECT $COL_USER_ID, $COL_USERNAME, $COL_PASSWORD, $COL_PHONE " +
                    "FROM $TABLE_USERS WHERE $COL_USERNAME = ? LIMIT 1",
            arrayOf(username)
        ).use { c ->
            return if (c.moveToFirst()) User(c.getInt(0), c.getString(1), c.getString(2), c.getString(3))
            else null
        }
    }

    /** Handy for the Profile page: load the logged-in user by id. */
    fun getUserById(userId: Int): User? {
        readableDatabase.rawQuery(
            "SELECT $COL_USER_ID, $COL_USERNAME, $COL_PASSWORD, $COL_PHONE " +
                    "FROM $TABLE_USERS WHERE $COL_USER_ID = ? LIMIT 1",
            arrayOf(userId.toString())
        ).use { c ->
            return if (c.moveToFirst()) User(c.getInt(0), c.getString(1), c.getString(2), c.getString(3))
            else null
        }
    }
}
