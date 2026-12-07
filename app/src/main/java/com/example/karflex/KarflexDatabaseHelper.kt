package com.example.karflex

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class KarflexDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "karflex.db"
        const val DATABASE_VERSION = 1

        // Nama Tabel
        const val TABLE_USERS = "Users"
        const val TABLE_VEHICLE = "Vehicle"
        const val TABLE_RENTALS = "Rentals"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // 1. Tabel Users (untuk Login, Register, Profile)
        db.execSQL(
            """
            CREATE TABLE $TABLE_USERS (
                UserID INTEGER PRIMARY KEY AUTOINCREMENT,
                FullName TEXT NOT NULL,
                Email TEXT NOT NULL UNIQUE,
                Password TEXT NOT NULL,
                Phone TEXT
            )
            """.trimIndent()
        )

        // 2. Tabel Vehicle (untuk Home, Search Vehicle, Vehicle Detail)
        db.execSQL(
            """
            CREATE TABLE $TABLE_VEHICLE (
                VehicleID INTEGER PRIMARY KEY AUTOINCREMENT,
                ModelName TEXT NOT NULL,
                Type TEXT NOT NULL,
                Brand TEXT NOT NULL,
                PricePerDay INTEGER NOT NULL,
                Transmission TEXT NOT NULL,
                Image TEXT,
                Description TEXT
            )
            """.trimIndent()
        )

        // 3. Tabel Rentals (untuk Sewa, My Rental, Rental History)
        db.execSQL(
            """
            CREATE TABLE $TABLE_RENTALS (
                RentalID INTEGER PRIMARY KEY AUTOINCREMENT,
                VehicleID INTEGER NOT NULL,
                UserID INTEGER NOT NULL,
                Duration INTEGER NOT NULL,
                StartDate TEXT NOT NULL,
                Status TEXT NOT NULL,
                FOREIGN KEY (VehicleID) REFERENCES $TABLE_VEHICLE(VehicleID),
                FOREIGN KEY (UserID) REFERENCES $TABLE_USERS(UserID)
            )
            """.trimIndent()
        )

        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_RENTALS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_VEHICLE")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        // Akun dummy default untuk testing
        val defaultUser = ContentValues().apply {
            put("FullName", "Adellia Valencia")
            put("Email", "adel@karflex.com")
            put("Password", "123456")
            put("Phone", "081234567890")
        }
        db.insert(TABLE_USERS, null, defaultUser)

        // Data awal kendaraan (nama kolom Image disesuaikan dengan nama file di res/drawable)
        val vehicles = listOf(
            ContentValues().apply {
                put("ModelName", "Avanza Veloz")
                put("Type", "MPV")
                put("Brand", "Toyota")
                put("PricePerDay", 350000)
                put("Transmission", "Automatic")
                put("Image", "avanza")
                put(
                    "Description",
                    "Room for everyone. Ready for anything. The Toyota Avanza Veloz brings comfort, smooth handling, and plenty of space to every journey."
                )
            },
            ContentValues().apply {
                put("ModelName", "Brio RS")
                put("Type", "City Car")
                put("Brand", "Honda")
                put("PricePerDay", 280000)
                put("Transmission", "Automatic")
                put("Image", "brio")
                put(
                    "Description",
                    "Compact, fuel-efficient, and agile for daily city commuting and quick errands."
                )
            },
            ContentValues().apply {
                put("ModelName", "Pajero Sport")
                put("Type", "SUV")
                put("Brand", "Mitsubishi")
                put("PricePerDay", 650000)
                put("Transmission", "Automatic")
                put("Image", "pajero")
                put(
                    "Description",
                    "Bold design and strong performance built for both highway cruising and tough terrain."
                )
            },
            ContentValues().apply {
                put("ModelName", "Innova Reborn")
                put("Type", "MPV")
                put("Brand", "Toyota")
                put("PricePerDay", 550000)
                put("Transmission", "Automatic")
                put("Image", "innova")
                put(
                    "Description",
                    "Spacious cabin, reliable performance, and smooth ride suited for family trips and long journeys."
                )
            }        )

        for (vehicle in vehicles) {
            db.insert(TABLE_VEHICLE, null, vehicle)
        }
    }
}