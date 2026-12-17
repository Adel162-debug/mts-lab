package com.example.homepageproject

import android.content.Context
import android.graphics.Bitmap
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
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class VehicleDetailActivity : AppCompatActivity() {

    private lateinit var dbHelper: KarflexDatabaseHelper
    private val imageExecutor: ExecutorService = Executors.newSingleThreadExecutor()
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
        val targetVehicleId = vehicle?.vehicleId ?: rawVehicleId

        val modelName = vehicle?.modelName ?: intent.getStringExtra("model_name").orEmpty().ifEmpty { "Unknown Vehicle" }
        val brand = vehicle?.brand ?: intent.getStringExtra("brand").orEmpty().ifEmpty { "KARFLEX" }
        val type = vehicle?.type ?: intent.getStringExtra("type").orEmpty().ifEmpty { "Car" }
        val transmission = vehicle?.transmission ?: intent.getStringExtra("transmission").orEmpty().ifEmpty { "Automatic" }
        pricePerDay = vehicle?.pricePerDay ?: intent.getIntExtra("price_per_day", 0)
        val description = vehicle?.description ?: intent.getStringExtra("description").orEmpty().ifEmpty {
            "Comfortable and well-maintained vehicle available through KarFlex."
        }
        val imageKey = vehicle?.image ?: intent.getStringExtra("image").orEmpty()
        val assetImageName = intent.getStringExtra("image_name").orEmpty().ifEmpty {
            guessAssetNameFromModel(modelName)
        }
        val isRented = vehicle?.isRented ?: intent.getBooleanExtra("is_rented", false)

        val capacityText = intent.getStringExtra("capacity").orEmpty().ifEmpty {
            when (type.uppercase(Locale.US)) {
                "MOTORCYCLE" -> "2 seats"
                "SUV", "MPV" -> "7 seats"
                "CAR", "HATCHBACK", "SEDAN" -> "5 seats"
                else -> "2–7 seats"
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
            tvAvailability.text = "• Rented Out"
            tvAvailability.setTextColor("#B71C1C".toColorInt())
            tvRentedOutNotice.visibility = View.VISIBLE
            tvRentedOutNotice.text = "This vehicle is currently rented out."
            layoutRentForm.visibility = View.GONE
            btnRentVehicle.visibility = View.GONE
            btnRentVehicle.isEnabled = false
        } else {
            tvAvailability.text = "• Available"
            tvAvailability.setTextColor("#781D32".toColorInt())
            tvRentedOutNotice.visibility = View.GONE
            layoutRentForm.visibility = View.VISIBLE
            btnRentVehicle.visibility = View.VISIBLE
            btnRentVehicle.isEnabled = true
        }

        val isBrio = modelName.contains("brio", ignoreCase = true) ||
                assetImageName.equals("brio", ignoreCase = true) ||
                assetImageName.equals("brio.jpg", ignoreCase = true)

        if (isBrio) {
            val brioBitmap = decodeAssetBitmap("brio.jpg")
            if (brioBitmap != null) {
                ivVehicle.setImageBitmap(brioBitmap)
            } else {
                ivVehicle.setImageResource(R.drawable.ic_vehicle_mpv)
            }
        } else {
            loadVehicleImageWithAssetFallback(
                imageView = ivVehicle,
                imageUrlOrKey = imageKey,
                assetName = assetImageName,
                placeholderRes = R.drawable.ic_vehicle_mpv
            )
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
            if (isRented) {
                Toast.makeText(this, "This vehicle is currently rented out.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val prefs = getSharedPreferences("karflex_prefs", Context.MODE_PRIVATE)
            val userId = prefs.getInt("user_id", -1)
            val rawDuration = etRentalDuration.text.toString().trim()
            val duration = rawDuration.toIntOrNull()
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
            if (rawDuration.isEmpty()) {
                Toast.makeText(this, "Duration must be filled.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (duration == null) {
                Toast.makeText(this, "Duration must be a number.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (duration <= 0) {
                Toast.makeText(this, "Duration must be greater than 0.", Toast.LENGTH_SHORT).show()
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

    private fun loadVehicleImageWithAssetFallback(
        imageView: ImageView,
        imageUrlOrKey: String,
        assetName: String,
        placeholderRes: Int
    ) {
        val cleanUrlOrKey = imageUrlOrKey.trim()
        val cleanAssetName = assetName.trim().ifEmpty {
            if (!cleanUrlOrKey.startsWith("http", ignoreCase = true)) cleanUrlOrKey else ""
        }

        val immediateAsset = if (cleanAssetName.isNotEmpty()) decodeAssetBitmap(cleanAssetName) else null
        if (immediateAsset != null) {
            imageView.setImageBitmap(immediateAsset)
        } else {
            imageView.setImageResource(placeholderRes)
        }

        if (!cleanUrlOrKey.startsWith("http", ignoreCase = true)) {
            return
        }

        imageView.tag = cleanUrlOrKey
        imageExecutor.execute {
            if (imageExecutor.isShutdown) return@execute
            val remoteBitmap = fetchUrlBitmap(cleanUrlOrKey)
            val fallbackBitmap = remoteBitmap ?: immediateAsset ?: if (cleanAssetName.isNotEmpty()) {
                decodeAssetBitmap(cleanAssetName)
            } else {
                null
            }

            mainHandler.post {
                if (imageView.tag == cleanUrlOrKey) {
                    if (fallbackBitmap != null) {
                        imageView.setImageBitmap(fallbackBitmap)
                    } else {
                        imageView.setImageResource(placeholderRes)
                    }
                }
            }
        }
    }

    private fun fetchUrlBitmap(urlStr: String): Bitmap? {
        return runCatching {
            val connection = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                setRequestProperty("User-Agent", "Mozilla/5.0")
                instanceFollowRedirects = true
            }
            connection.inputStream.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }.getOrNull()
    }

    private fun decodeAssetBitmap(name: String): Bitmap? {
        val candidates = buildList {
            add(name)
            if (!name.contains('/')) {
                add("vehicles/$name")
            }
            if (!name.substringAfterLast('/', name).contains('.')) {
                for (ext in listOf(".jpg", ".jpeg", ".png", ".webp")) {
                    add("$name$ext")
                    if (!name.contains('/')) {
                        add("vehicles/$name$ext")
                    }
                }
            }
        }

        for (path in candidates.distinct()) {
            try {
                assets.open(path).use { stream ->
                    val bmp = BitmapFactory.decodeStream(stream)
                    if (bmp != null) return bmp
                }
            } catch (_: IOException) {
            }
        }
        return null
    }

    private fun guessAssetNameFromModel(modelName: String): String {
        return modelName.trim()
            .lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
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