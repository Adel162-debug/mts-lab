package com.example.homepageproject

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.homepageproject.model.User
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_USERS (
                $COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USERNAME TEXT NOT NULL UNIQUE COLLATE NOCASE,
                $COL_PASSWORD TEXT NOT NULL,
                $COL_PHONE TEXT NOT NULL,
                FullName TEXT,
                Email TEXT,
                Phone TEXT
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_VEHICLE (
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
            CREATE TABLE IF NOT EXISTS $TABLE_RENTALS (
                RentalID INTEGER PRIMARY KEY AUTOINCREMENT,
                VehicleID INTEGER NOT NULL REFERENCES $TABLE_VEHICLE(VehicleID),
                UserID INTEGER NOT NULL REFERENCES $TABLE_USERS($COL_USER_ID),
                Duration INTEGER NOT NULL,
                StartDate TEXT NOT NULL,
                Status TEXT NOT NULL
            )
            """.trimIndent()
        )

        seedInitialVehiclesIfEmpty(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_RENTALS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_VEHICLE")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    private fun seedInitialVehiclesIfEmpty(db: SQLiteDatabase) {
        db.rawQuery("SELECT COUNT(*) FROM $TABLE_VEHICLE", null).use { cursor ->
            if (cursor.moveToFirst() && cursor.getInt(0) > 0) return
        }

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

    fun isUsernameTaken(username: String): Boolean {
        readableDatabase.rawQuery(
            "SELECT 1 FROM $TABLE_USERS WHERE $COL_USERNAME = ? LIMIT 1",
            arrayOf(username)
        ).use { return it.moveToFirst() }
    }

    fun registerUser(username: String, passwordHash: String, phoneNumber: String): Long {
        val values = ContentValues().apply {
            put(COL_USERNAME, username)
            put(COL_PASSWORD, passwordHash)
            put(COL_PHONE, phoneNumber)
            put("FullName", username)
            put("Phone", phoneNumber)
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