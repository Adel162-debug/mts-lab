package com.example.homepageproject

import android.content.Context
import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.graphics.toColorInt
import java.net.URL
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

class VehicleDetailActivity : AppCompatActivity() {

    private lateinit var dbHelper: KarflexDatabaseHelper
    private val imageExecutor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    private var pricePerDay: Int = 0
    private var isUpdatingDurationText: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vehicle_detail)

        dbHelper = KarflexDatabaseHelper(this)

        val toolbar = findViewById<Toolbar>(R.id.toolbarVehicleDetail)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        toolbar.setNavigationOnClickListener { finish() }

        val ivVehicle = findViewById<ImageView>(R.id.ivDetailVehicle)
        val tvBrandType = findViewById<TextView>(R.id.tvDetailBrandType)
        val tvAvailability = findViewById<TextView>(R.id.tvDetailAvailability)
        val tvModelName = findViewById<TextView>(R.id.tvDetailModelName)
        val tvPrice = findViewById<TextView>(R.id.tvDetailPrice)
        val tvTransmission = findViewById<TextView>(R.id.tvDetailTransmission)
        val tvCapacity = findViewById<TextView>(R.id.tvDetailCapacity)
        val tvType = findViewById<TextView>(R.id.tvDetailType)
        val tvDescription = findViewById<TextView>(R.id.tvDetailDescription)
        val tvRentedOutNotice = findViewById<TextView>(R.id.tvRentedOutNotice)
        val layoutRentForm = findViewById<LinearLayout>(R.id.layoutRentForm)
        val btnDecreaseDuration = findViewById<TextView>(R.id.btnDecreaseDuration)
        val etRentalDuration = findViewById<EditText>(R.id.etRentalDuration)
        val btnIncreaseDuration = findViewById<TextView>(R.id.btnIncreaseDuration)
        val tvTotalLabel = findViewById<TextView>(R.id.tvTotalLabel)
        val tvTotalPrice = findViewById<TextView>(R.id.tvTotalPrice)
        val btnRentVehicle = findViewById<FrameLayout>(R.id.btnRentVehicle)

        val rawVehicleId = intent.getIntExtra("vehicle_id", -1)
        val vehicle = if (rawVehicleId != -1) dbHelper.getVehicleById(rawVehicleId) else null
        val targetVehicleId = vehicle?.vehicleId ?: if (rawVehicleId != -1) rawVehicleId else 1

        val modelName = vehicle?.modelName ?: intent.getStringExtra("model_name").orEmpty().ifEmpty { "Avanza Veloz" }
        val brand = vehicle?.brand ?: intent.getStringExtra("brand").orEmpty().ifEmpty { "TOYOTA" }
        val type = vehicle?.type ?: intent.getStringExtra("type").orEmpty().ifEmpty { "MPV" }
        val transmission = vehicle?.transmission ?: intent.getStringExtra("transmission").orEmpty().ifEmpty { "Automatic" }
        pricePerDay = vehicle?.pricePerDay ?: intent.getIntExtra("price_per_day", 350000)
        val description = vehicle?.description ?: intent.getStringExtra("description").orEmpty().ifEmpty {
            "Room for everyone. Ready for anything. The Toyota Avanza Veloz brings comfort, smooth handling, and plenty of space to every journey â€” from city errands to weekend escapes."
        }
        val imageKey = vehicle?.image ?: intent.getStringExtra("image").orEmpty()
        val isRented = vehicle?.isRented ?: intent.getBooleanExtra("is_rented", false)

        val capacityText = intent.getStringExtra("capacity").orEmpty().ifEmpty {
            when (type.uppercase(Locale.US)) {
                "SUV", "MPV" -> "7 seats"
                "HATCHBACK", "SEDAN" -> "5 seats"
                else -> "5â€“7 seats"
            }
        }

        tvBrandType.text = "${brand.uppercase(Locale.US)} / ${type.uppercase(Locale.US)}"
        tvModelName.text = modelName
        tvPrice.text = formatRupiah(pricePerDay)
        tvTransmission.text = transmission
        tvCapacity.text = capacityText
        tvType.text = type
        tvDescription.text = description

        if (isRented) {
            tvAvailability.text = "â€¢ Unavailable"
            tvAvailability.setTextColor("#6E656C".toColorInt())
            tvRentedOutNotice.visibility = View.VISIBLE
            layoutRentForm.visibility = View.GONE
        } else {
            tvAvailability.text = "â€¢ Available"
            tvAvailability.setTextColor("#781D32".toColorInt())
            tvRentedOutNotice.visibility = View.GONE
            layoutRentForm.visibility = View.VISIBLE
        }

        val defaultDrawableRes = resources.getIdentifier("avanza", "drawable", packageName).let {
            if (it != 0) it else R.drawable.ic_vehicle_mpv
        }
        ivVehicle.setImageResource(defaultDrawableRes)

        if (imageKey.startsWith("http", ignoreCase = true)) {
            imageExecutor.execute {
                val bitmap = runCatching {
                    URL(imageKey).openStream().use { BitmapFactory.decodeStream(it) }
                }.getOrNull()
                if (bitmap != null) {
                    mainHandler.post { ivVehicle.setImageBitmap(bitmap) }
                }
            }
        } else if (imageKey.isNotEmpty()) {
            val cleanName = imageKey.substringBeforeLast(".").lowercase()
            val resId = resources.getIdentifier(cleanName, "drawable", packageName)
            if (resId != 0) {
                ivVehicle.setImageResource(resId)
            }
        }

        fun getCurrentDuration(): Int {
            return etRentalDuration.text.toString().trim().toIntOrNull()?.coerceAtLeast(1) ?: 1
        }

        fun updateTotalSummary(days: Int) {
            val dayWord = if (days == 1) "day" else "days"
            tvTotalLabel.text = "Total for $days $dayWord"
            tvTotalPrice.text = formatRupiah(pricePerDay * days)
        }

        val initialDuration = getCurrentDuration()
        updateTotalSummary(initialDuration)

        btnDecreaseDuration.setOnClickListener {
            val nextDays = (getCurrentDuration() - 1).coerceAtLeast(1)
            isUpdatingDurationText = true
            etRentalDuration.setText(nextDays.toString())
            etRentalDuration.setSelection(etRentalDuration.text.length)
            isUpdatingDurationText = false
            updateTotalSummary(nextDays)
        }

        btnIncreaseDuration.setOnClickListener {
            val nextDays = (getCurrentDuration() + 1).coerceAtMost(365)
            isUpdatingDurationText = true
            etRentalDuration.setText(nextDays.toString())
            etRentalDuration.setSelection(etRentalDuration.text.length)
            isUpdatingDurationText = false
            updateTotalSummary(nextDays)
        }

        etRentalDuration.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (isUpdatingDurationText) return
                val parsed = s?.toString()?.trim()?.toIntOrNull()
                if (parsed != null && parsed > 0) {
                    updateTotalSummary(parsed)
                } else {
                    updateTotalSummary(1)
                }
            }

            override fun afterTextChanged(s: Editable?) = Unit
        })

        btnRentVehicle.setOnClickListener {
            val prefs = getSharedPreferences("karflex_prefs", Context.MODE_PRIVATE)
            val userId = prefs.getInt("user_id", -1)
            val duration = etRentalDuration.text.toString().trim().toIntOrNull() ?: 0
            val startDate = intent.getStringExtra("start_date").orEmpty().ifEmpty {
                SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            }

            if (userId == -1) {
                Toast.makeText(this, "Please log in first.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (targetVehicleId <= 0) {
                Toast.makeText(this, "Invalid vehicle data.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (duration <= 0) {
                Toast.makeText(this, "Duration must be at least 1 day.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val insertedId = dbHelper.createRental(targetVehicleId, userId, duration, startDate)
            if (insertedId != -1L) {
                Toast.makeText(this, "Vehicle rented successfully!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Failed to create rental.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        imageExecutor.shutdown()
    }

    private fun formatRupiah(amount: Int): String {
        val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
        return "Rp ${formatter.format(amount)}"
    }
}
