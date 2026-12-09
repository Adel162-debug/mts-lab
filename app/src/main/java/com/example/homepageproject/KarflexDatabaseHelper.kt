package com.example.homepageproject

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DbUserRecord(
    val userId: Int,
    val fullName: String,
    val username: String,
    val email: String,
    val phoneNumber: String
)

data class DbVehicleRecord(
    val vehicleId: Int,
    val modelName: String,
    val type: String,
    val brand: String,
    val pricePerDay: Int,
    val transmission: String,
    val image: String?,
    val description: String?,
    val isRented: Boolean
)

data class DbRentalHistoryRecord(
    val rentalId: Int,
    val vehicleId: Int,
    val userId: Int,
    val modelName: String,
    val brand: String,
    val startDate: String,
    val duration: Int,
    val status: String,
    val image: String?
)

class KarflexDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "karflex.db"
        const val DATABASE_VERSION = 1

        const val TABLE_USERS = "Users"
        const val TABLE_VEHICLE = "Vehicle"
        const val TABLE_RENTALS = "Rentals"
    }

    override fun onCreate(db: SQLiteDatabase) {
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
        val defaultUser = ContentValues().apply {
            put("FullName", "Adellia Valencia")
            put("Email", "adel@karflex.com")
            put("Password", "123456")
            put("Phone", "081234567890")
        }
        db.insert(TABLE_USERS, null, defaultUser)

        val vehicles = listOf(
            ContentValues().apply {
                put("ModelName", "Avanza Veloz")
                put("Type", "MPV")
                put("Brand", "Toyota")
                put("PricePerDay", 350000)
                put("Transmission", "Automatic")
                put("Image", "avanza")
                put("Description", "Room for everyone. Ready for anything. The Toyota Avanza Veloz brings comfort, smooth handling, and plenty of space to every journey.")
            },
            ContentValues().apply {
                put("ModelName", "Brio RS")
                put("Type", "City Car")
                put("Brand", "Honda")
                put("PricePerDay", 280000)
                put("Transmission", "Automatic")
                put("Image", "brio")
                put("Description", "Compact, fuel-efficient, and agile for daily city commuting and quick errands.")
            },
            ContentValues().apply {
                put("ModelName", "Pajero Sport")
                put("Type", "SUV")
                put("Brand", "Mitsubishi")
                put("PricePerDay", 650000)
                put("Transmission", "Automatic")
                put("Image", "pajero")
                put("Description", "Bold design and strong performance built for both highway cruising and tough terrain.")
            },
            ContentValues().apply {
                put("ModelName", "Innova Reborn")
                put("Type", "MPV")
                put("Brand", "Toyota")
                put("PricePerDay", 550000)
                put("Transmission", "Automatic")
                put("Image", "innova")
                put("Description", "Spacious cabin, reliable performance, and smooth ride suited for family trips and long journeys.")
            }
        )

        for (vehicle in vehicles) {
            db.insert(TABLE_VEHICLE, null, vehicle)
        }
    }

    fun getUserById(userId: Int): DbUserRecord? {
        readableDatabase.rawQuery(
            "SELECT UserID, FullName, Email, Phone FROM $TABLE_USERS WHERE UserID = ?",
            arrayOf(userId.toString())
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("UserID"))
                val fullName = cursor.getString(cursor.getColumnIndexOrThrow("FullName")).orEmpty()
                val email = cursor.getString(cursor.getColumnIndexOrThrow("Email")).orEmpty()
                val phone = cursor.getString(cursor.getColumnIndexOrThrow("Phone")).orEmpty()
                val username = email.substringBefore("@").ifEmpty { fullName }
                return DbUserRecord(id, fullName, username, email, phone)
            }
        }
        return null
    }

    fun getVehicleById(vehicleId: Int): DbVehicleRecord? {
        readableDatabase.rawQuery(
            """
            SELECT v.VehicleID, v.ModelName, v.Type, v.Brand, v.PricePerDay, v.Transmission, v.Image, v.Description,
                   EXISTS(
                       SELECT 1 FROM $TABLE_RENTALS r
                       WHERE r.VehicleID = v.VehicleID AND LOWER(r.Status) = 'active'
                   ) AS IsRented
            FROM $TABLE_VEHICLE v
            WHERE v.VehicleID = ?
            """.trimIndent(),
            arrayOf(vehicleId.toString())
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                return DbVehicleRecord(
                    vehicleId = cursor.getInt(cursor.getColumnIndexOrThrow("VehicleID")),
                    modelName = cursor.getString(cursor.getColumnIndexOrThrow("ModelName")).orEmpty(),
                    type = cursor.getString(cursor.getColumnIndexOrThrow("Type")).orEmpty(),
                    brand = cursor.getString(cursor.getColumnIndexOrThrow("Brand")).orEmpty(),
                    pricePerDay = cursor.getInt(cursor.getColumnIndexOrThrow("PricePerDay")),
                    transmission = cursor.getString(cursor.getColumnIndexOrThrow("Transmission")).orEmpty(),
                    image = cursor.getString(cursor.getColumnIndexOrThrow("Image")),
                    description = cursor.getString(cursor.getColumnIndexOrThrow("Description")),
                    isRented = cursor.getInt(cursor.getColumnIndexOrThrow("IsRented")) == 1
                )
            }
        }
        return null
    }

    fun getAllVehicles(): List<DbVehicleRecord> {
        val results = mutableListOf<DbVehicleRecord>()
        readableDatabase.rawQuery(
            """
            SELECT v.VehicleID, v.ModelName, v.Type, v.Brand, v.PricePerDay, v.Transmission, v.Image, v.Description,
                   EXISTS(
                       SELECT 1 FROM $TABLE_RENTALS r
                       WHERE r.VehicleID = v.VehicleID AND LOWER(r.Status) = 'active'
                   ) AS IsRented
            FROM $TABLE_VEHICLE v
            ORDER BY v.VehicleID ASC
            """.trimIndent(),
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                results.add(
                    DbVehicleRecord(
                        vehicleId = cursor.getInt(cursor.getColumnIndexOrThrow("VehicleID")),
                        modelName = cursor.getString(cursor.getColumnIndexOrThrow("ModelName")).orEmpty(),
                        type = cursor.getString(cursor.getColumnIndexOrThrow("Type")).orEmpty(),
                        brand = cursor.getString(cursor.getColumnIndexOrThrow("Brand")).orEmpty(),
                        pricePerDay = cursor.getInt(cursor.getColumnIndexOrThrow("PricePerDay")),
                        transmission = cursor.getString(cursor.getColumnIndexOrThrow("Transmission")).orEmpty(),
                        image = cursor.getString(cursor.getColumnIndexOrThrow("Image")),
                        description = cursor.getString(cursor.getColumnIndexOrThrow("Description")),
                        isRented = cursor.getInt(cursor.getColumnIndexOrThrow("IsRented")) == 1
                    )
                )
            }
        }
        return results
    }

    fun createRental(
        vehicleId: Int,
        userId: Int,
        duration: Int,
        startDate: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    ): Long {
        val values = ContentValues().apply {
            put("VehicleID", vehicleId)
            put("UserID", userId)
            put("Duration", duration)
            put("StartDate", startDate)
            put("Status", "Active")
        }
        return writableDatabase.insert(TABLE_RENTALS, null, values)
    }

    fun getRentalHistoryByUser(userId: Int, query: String = ""): List<DbRentalHistoryRecord> {
        val results = mutableListOf<DbRentalHistoryRecord>()
        val trimmed = query.trim()
        val sql = if (trimmed.isEmpty()) {
            """
            SELECT r.RentalID, r.VehicleID, r.UserID, v.ModelName, v.Brand,
                   r.StartDate, r.Duration, r.Status, v.Image
            FROM $TABLE_RENTALS r
            LEFT JOIN $TABLE_VEHICLE v ON r.VehicleID = v.VehicleID
            WHERE r.UserID = ?
            ORDER BY r.RentalID DESC
            """.trimIndent()
        } else {
            """
            SELECT r.RentalID, r.VehicleID, r.UserID, v.ModelName, v.Brand,
                   r.StartDate, r.Duration, r.Status, v.Image
            FROM $TABLE_RENTALS r
            LEFT JOIN $TABLE_VEHICLE v ON r.VehicleID = v.VehicleID
            WHERE r.UserID = ? AND (v.ModelName LIKE ? OR v.Brand LIKE ?)
            ORDER BY r.RentalID DESC
            """.trimIndent()
        }

        val args = if (trimmed.isEmpty()) {
            arrayOf(userId.toString())
        } else {
            val pattern = "%$trimmed%"
            arrayOf(userId.toString(), pattern, pattern)
        }

        readableDatabase.rawQuery(sql, args).use { cursor ->
            while (cursor.moveToNext()) {
                results.add(
                    DbRentalHistoryRecord(
                        rentalId = cursor.getInt(cursor.getColumnIndexOrThrow("RentalID")),
                        vehicleId = cursor.getInt(cursor.getColumnIndexOrThrow("VehicleID")),
                        userId = cursor.getInt(cursor.getColumnIndexOrThrow("UserID")),
                        modelName = cursor.getString(cursor.getColumnIndexOrThrow("ModelName")).orEmpty(),
                        brand = cursor.getString(cursor.getColumnIndexOrThrow("Brand")).orEmpty(),
                        startDate = cursor.getString(cursor.getColumnIndexOrThrow("StartDate")).orEmpty(),
                        duration = cursor.getInt(cursor.getColumnIndexOrThrow("Duration")),
                        status = cursor.getString(cursor.getColumnIndexOrThrow("Status")).orEmpty(),
                        image = cursor.getString(cursor.getColumnIndexOrThrow("Image"))
                    )
                )
            }
        }
        return results
    }
    fun updateRentalDuration(rentalId: Int, newDuration: Int): Int {
        val values = ContentValues().apply {
            put("Duration", newDuration)
        }
        return writableDatabase.update(
            TABLE_RENTALS,
            values,
            "RentalID = ?",
            arrayOf(rentalId.toString())
        )
    }

    fun deleteRental(rentalId: Int): Int {
        return writableDatabase.delete(
            TABLE_RENTALS,
            "RentalID = ?",
            arrayOf(rentalId.toString())
        )
    }
}

