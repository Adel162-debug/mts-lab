package com.example.homepageproject

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.NestedScrollView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import com.example.homepageproject.adapter.RentalAdapter
import com.example.homepageproject.adapter.VehicleAdapter
import com.example.homepageproject.model.Rental
import com.example.homepageproject.model.Vehicle
import org.json.JSONArray
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    companion object {
        private const val KARFLEX_JSON_URL =
            "https://gist.githubusercontent.com/axelkrnwn/01c506ac60735f553af951e550634b59/raw/08489b2ff76e1356a6df38d09948716628024195/karflex.json"
    }

    private lateinit var rvMyRental: RecyclerView
    private lateinit var rvBrowseVehicle: RecyclerView
    private lateinit var tvEmptyMyRental: TextView
    private lateinit var tvCarCount: TextView
    private lateinit var tvUserAvatar: TextView
    private lateinit var vehicleAdapter: VehicleAdapter
    private lateinit var rentalAdapter: RentalAdapter

    private lateinit var layoutMainContent: NestedScrollView
    private lateinit var fragmentContainer: FrameLayout
    private lateinit var layoutBrowseSection: LinearLayout
    private lateinit var layoutMyRentalSection: LinearLayout

    private lateinit var btnFilterAll: Button
    private lateinit var btnFilterAuto: Button
    private lateinit var btnFilterManual: Button

    private var selectedTransmission = "ALL"
    private var searchQuery = ""
    private var currentTab = BottomNavHelper.Tab.BROWSE
    private var hasFetchedRemoteVehicles = false

    private lateinit var dbHelper: KarflexDatabaseHelper
    private var vehicles: MutableList<Vehicle> = mutableListOf()
    private var rentals: MutableList<Rental> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val rootView = findViewById<View>(R.id.main)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        dbHelper = KarflexDatabaseHelper(this)

        layoutMainContent = findViewById(R.id.layoutMainContent)
        fragmentContainer = findViewById(R.id.fragmentContainer)
        layoutBrowseSection = findViewById(R.id.layoutBrowseSection)
        layoutMyRentalSection = findViewById(R.id.layoutMyRentalSection)

        rvMyRental = findViewById(R.id.rvMyRental)
        rvBrowseVehicle = findViewById(R.id.rvBrowseVehicle)
        tvEmptyMyRental = findViewById(R.id.tvEmptyMyRental)
        val tvActiveRentalCount = findViewById<TextView>(R.id.tvActiveRentalCount)
        val tvMyRentalHeadline = findViewById<TextView>(R.id.tvMyRentalHeadline)
        val layoutEmptyMyRental = findViewById<LinearLayout>(R.id.layoutEmptyMyRental)
        val btnExploreFromRental = findViewById<Button>(R.id.btnExploreFromRental)
        val tvViewRentalHistoryLink = findViewById<TextView>(R.id.tvViewRentalHistoryLink)

        val headlineText = "Good plans.\nGreat journeys."
        tvMyRentalHeadline.text = android.text.SpannableString(headlineText).apply {
            setSpan(
                android.text.style.ForegroundColorSpan(Color.parseColor("#781D32")),
                headlineText.length - 1,
                headlineText.length,
                android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        btnExploreFromRental.setOnClickListener {
            switchTab(BottomNavHelper.Tab.BROWSE)
        }

        tvViewRentalHistoryLink.setOnClickListener {
            startActivity(Intent(this, RentalHistoryActivity::class.java))
        }
        tvCarCount = findViewById(R.id.tvCarCount)
        tvUserAvatar = findViewById(R.id.tvUserAvatar)

        btnFilterAll = findViewById(R.id.btnFilterAll)
        btnFilterAuto = findViewById(R.id.btnFilterAuto)
        btnFilterManual = findViewById(R.id.btnFilterManual)
        val etSearchVehicle = findViewById<EditText>(R.id.etSearchVehicle)

        rvMyRental.layoutManager = LinearLayoutManager(this)
        rvBrowseVehicle.layoutManager = LinearLayoutManager(this)

        vehicleAdapter = VehicleAdapter(
            context = this,
            vehicleList = mutableListOf(),
            onVehicleClick = { selectedVehicle ->
                val intent = Intent(this, VehicleDetailActivity::class.java).apply {
                    putExtra("vehicle_id", selectedVehicle.vehicleId)
                }
                startActivity(intent)
            },
            onRentClick = { selectedVehicle ->
                addVehicleToMyRental(selectedVehicle)
            }
        )
        rvBrowseVehicle.adapter = vehicleAdapter

        btnFilterAll.setOnClickListener {
            selectedTransmission = "ALL"
            updateFilterButtons(btnFilterAll)
            applyFilter()
        }
        btnFilterAuto.setOnClickListener {
            selectedTransmission = "Automatic"
            updateFilterButtons(btnFilterAuto)
            applyFilter()
        }
        btnFilterManual.setOnClickListener {
            selectedTransmission = "Manual"
            updateFilterButtons(btnFilterManual)
            applyFilter()
        }

        etSearchVehicle.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s.toString().trim()
                applyFilter()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        bindUserAvatar()
        refreshAllData()
        fetchVehiclesFromJsonWithVolley()

        val initialTab = parseTabFromIntent(intent)
        switchTab(initialTab)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        bindUserAvatar()
        refreshAllData()
        switchTab(parseTabFromIntent(intent))
    }

    override fun onResume() {
        super.onResume()
        bindUserAvatar()
        refreshAllData()
        BottomNavHelper.setup(this, findViewById(R.id.main), currentTab)
    }

    private fun parseTabFromIntent(intent: Intent?): BottomNavHelper.Tab {
        return when (intent?.getStringExtra("open_tab")?.uppercase(Locale.ROOT)) {
            "PROFILE" -> BottomNavHelper.Tab.PROFILE
            "MY_RENTAL" -> BottomNavHelper.Tab.MY_RENTAL
            else -> BottomNavHelper.Tab.BROWSE
        }
    }

    fun switchTab(tab: BottomNavHelper.Tab) {
        currentTab = tab
        when (tab) {
            BottomNavHelper.Tab.BROWSE -> {
                fragmentContainer.visibility = View.GONE
                layoutMainContent.visibility = View.VISIBLE
                layoutBrowseSection.visibility = View.VISIBLE
                layoutMyRentalSection.visibility = View.GONE
                loadVehiclesFromDb()
                applyFilter()
            }

            BottomNavHelper.Tab.MY_RENTAL -> {
                fragmentContainer.visibility = View.GONE
                layoutMainContent.visibility = View.VISIBLE
                layoutBrowseSection.visibility = View.GONE
                layoutMyRentalSection.visibility = View.VISIBLE
                loadRentalsFromDb()
            }

            BottomNavHelper.Tab.PROFILE -> {
                layoutMainContent.visibility = View.GONE
                fragmentContainer.visibility = View.VISIBLE
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, ProfileFragment())
                    .commitAllowingStateLoss()
            }
        }
        BottomNavHelper.setup(this, findViewById(R.id.main), currentTab)
    }

    private fun bindUserAvatar() {
        val prefs = getSharedPreferences("karflex_prefs", Context.MODE_PRIVATE)
        val username = prefs.getString("username", "").orEmpty().trim()
        val initial = username.firstOrNull()?.uppercaseChar()?.toString() ?: "K"
        tvUserAvatar.text = initial
    }

    private fun refreshAllData() {
        loadVehiclesFromDb()
        applyFilter()
        loadRentalsFromDb()
    }

    private fun fetchVehiclesFromJsonWithVolley() {
        if (hasFetchedRemoteVehicles) return

        val queue = Volley.newRequestQueue(this)
        val request = JsonArrayRequest(
            Request.Method.GET,
            KARFLEX_JSON_URL,
            null,
            { response: JSONArray ->
                if (response.length() == 0) {
                    Toast.makeText(this, "JSON kosong", Toast.LENGTH_SHORT).show()
                    return@JsonArrayRequest
                }

                val syncedIds = mutableListOf<Int>()
                for (i in 0 until response.length()) {
                    val obj = response.optJSONObject(i) ?: continue
                    val rawId = obj.optInt("id", i + 1)
                    val modelName = obj.optString("model_name", "").trim()
                    val type = obj.optString("type", "Car").trim()
                    val brand = obj.optString("brand", "").trim()
                    val pricePerDay = obj.optInt("price_per_day", 0)
                    val transmission = obj.optString("transmission", "Automatic").trim()
                    val imageUrl = obj.optString("image_url", "").trim()
                    val description = obj.optString("description", "").trim()

                    if (modelName.isNotEmpty()) {
                        val savedId = dbHelper.upsertVehicleFromJson(
                            vehicleId = rawId,
                            modelName = modelName,
                            type = type.ifEmpty { "Car" },
                            brand = brand.ifEmpty { "KarFlex" },
                            pricePerDay = pricePerDay,
                            transmission = transmission.ifEmpty { "Automatic" },
                            image = imageUrl,
                            description = description
                        )
                        if (savedId > 0) {
                            syncedIds.add(savedId)
                        }
                    }
                }
                if (syncedIds.isNotEmpty()) {
                    dbHelper.removeVehiclesNotInIds(syncedIds)
                }
                hasFetchedRemoteVehicles = true
                refreshAllData()
            },
            { error ->
                android.util.Log.e("KarFlexVolley", "Volley error", error)
                Toast.makeText(
                    this,
                    "Gagal load JSON: ${error.localizedMessage ?: error::class.java.simpleName}",
                    Toast.LENGTH_LONG
                ).show()
                loadVehiclesFromDb()
                applyFilter()
            }
        )

        queue.add(request)
    }

    private fun loadVehiclesFromDb() {
        val dbVehicles = dbHelper.getAllVehicles()
        vehicles = dbVehicles.map { record ->
            Vehicle(
                vehicleId = record.vehicleId,
                modelName = record.modelName,
                brand = record.brand,
                transmission = record.transmission,
                pricePerDay = record.pricePerDay,
                imageUrl = record.image.orEmpty(),
                isRented = record.isRented
            )
        }.toMutableList()
    }

    private fun loadRentalsFromDb() {
        val prefs = getSharedPreferences("karflex_prefs", Context.MODE_PRIVATE)
        val userId = prefs.getInt("user_id", 1)

        val priceMap = vehicles.associateBy({ it.vehicleId }, { it.pricePerDay })
        val dbRentals = dbHelper.getActiveRentalsByUser(userId)

        rentals = dbRentals.map { record ->
            val unitPrice = priceMap[record.vehicleId]
                ?: dbHelper.getVehicleById(record.vehicleId)?.pricePerDay
                ?: 0
            Rental(
                id = record.rentalId,
                vehicleName = record.modelName,
                brand = record.brand,
                rentalDate = record.startDate,
                durationDays = record.duration,
                totalPrice = unitPrice * record.duration,
                status = record.status,
                imageUrl = record.image.orEmpty()
            )
        }.toMutableList()

        if (!::rentalAdapter.isInitialized) {
            rentalAdapter = RentalAdapter(
                context = this,
                rentalList = rentals,
                onUpdateClick = { rental -> showUpdateDurationDialog(rental) },
                onCancelClick = { rental -> cancelRentalItem(rental) }
            )
            rvMyRental.adapter = rentalAdapter
        } else {
            rentalAdapter.updateData(rentals)
        }

        findViewById<TextView>(R.id.tvActiveRentalCount)?.text = "${rentals.size} active"

        val emptyContainer = findViewById<View>(R.id.layoutEmptyMyRental)
        if (rentals.isEmpty()) {
            emptyContainer?.visibility = View.VISIBLE
            tvEmptyMyRental.visibility = View.VISIBLE
            rvMyRental.visibility = View.GONE
        } else {
            emptyContainer?.visibility = View.GONE
            rvMyRental.visibility = View.VISIBLE
        }
    }

    private fun showUpdateDurationDialog(rental: Rental) {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(rental.durationDays.toString())
            setSelection(text.length)
            hint = "Enter duration (days)"
        }

        AlertDialog.Builder(this)
            .setTitle("Update Duration")
            .setMessage("${rental.brand} ${rental.vehicleName}")
            .setView(input)
            .setPositiveButton("Update") { _, _ ->
                val rawInput = input.text.toString().trim()
                if (rawInput.isEmpty()) {
                    Toast.makeText(this, "Duration must be filled.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val newDuration = rawInput.toIntOrNull()
                if (newDuration == null) {
                    Toast.makeText(this, "Duration must be a number.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (newDuration <= 0) {
                    Toast.makeText(this, "Duration must be greater than 0.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val updated = dbHelper.updateRentalDuration(rental.id, newDuration)
                if (updated > 0) {
                    Toast.makeText(this, "Rental duration updated.", Toast.LENGTH_SHORT).show()
                    refreshAllData()
                } else {
                    Toast.makeText(this, "Failed to update rental duration.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun cancelRentalItem(rental: Rental) {
        AlertDialog.Builder(this)
            .setTitle("Cancel Rental")
            .setMessage("Are you sure you want to cancel the rental for ${rental.brand} ${rental.vehicleName}?")
            .setPositiveButton("Yes") { _, _ ->
                val deleted = dbHelper.deleteRental(rental.id)
                if (deleted > 0) {
                    Toast.makeText(this, "Rental cancelled.", Toast.LENGTH_SHORT).show()
                    refreshAllData()
                } else {
                    Toast.makeText(this, "Failed to cancel rental.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun updateFilterButtons(activeBtn: Button) {
        val buttons = listOf(btnFilterAll, btnFilterAuto, btnFilterManual)
        for (btn in buttons) {
            if (btn == activeBtn) {
                btn.setBackgroundColor(Color.parseColor("#6B1D2F"))
                btn.setTextColor(Color.WHITE)
            } else {
                btn.setBackgroundColor(Color.WHITE)
                btn.setTextColor(Color.parseColor("#5C534E"))
            }
        }
    }

    private fun applyFilter() {
        val filtered = vehicles.filter { vehicle ->
            val matchTrans = selectedTransmission == "ALL" ||
                    vehicle.transmission.equals(selectedTransmission, ignoreCase = true)
            val matchQuery = searchQuery.isEmpty() ||
                    vehicle.modelName.contains(searchQuery, ignoreCase = true) ||
                    vehicle.brand.contains(searchQuery, ignoreCase = true)
            matchTrans && matchQuery
        }
        if (::vehicleAdapter.isInitialized) {
            vehicleAdapter.updateData(filtered)
        }
        tvCarCount.text = if (filtered.size == 1) "${filtered.size} vehicle" else "${filtered.size} vehicles"    }

    private fun addVehicleToMyRental(vehicle: Vehicle) {
        if (vehicle.isRented) {
            Toast.makeText(
                this,
                "${vehicle.brand} ${vehicle.modelName} is currently rented out.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val prefs = getSharedPreferences("karflex_prefs", Context.MODE_PRIVATE)
        val userId = prefs.getInt("user_id", 1)

        val insertedId = dbHelper.createRental(
            vehicleId = vehicle.vehicleId,
            userId = userId,
            duration = 1
        )

        if (insertedId != -1L) {
            refreshAllData()
            val formattedPrice = NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
                maximumFractionDigits = 0
            }.format(vehicle.pricePerDay)
            Toast.makeText(
                this,
                "${vehicle.brand} ${vehicle.modelName} ($formattedPrice/day) ditambahkan ke My Rental!",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            Toast.makeText(
                this,
                "Gagal menyimpan rental ke database",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}