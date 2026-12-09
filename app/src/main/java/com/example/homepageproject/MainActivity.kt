package com.example.homepageproject

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.homepageproject.adapter.RentalAdapter
import com.example.homepageproject.adapter.VehicleAdapter
import com.example.homepageproject.model.Rental
import com.example.homepageproject.model.Vehicle
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var rvMyRental: RecyclerView
    private lateinit var rvBrowseVehicle: RecyclerView
    private lateinit var tvEmptyMyRental: TextView
    private lateinit var tvCarCount: TextView
    private lateinit var vehicleAdapter: VehicleAdapter
    private lateinit var rentalAdapter: RentalAdapter

    private lateinit var layoutBrowseSection: LinearLayout
    private lateinit var layoutMyRentalSection: LinearLayout

    private lateinit var btnFilterAll: Button
    private lateinit var btnFilterAuto: Button
    private lateinit var btnFilterManual: Button

    private var selectedTransmission = "ALL"
    private var searchQuery = ""

    private lateinit var dbHelper: KarflexDatabaseHelper
    private var vehicles: MutableList<Vehicle> = mutableListOf()
    private var rentals: MutableList<Rental> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        dbHelper = KarflexDatabaseHelper(this)

        layoutBrowseSection = findViewById(R.id.layoutBrowseSection)
        layoutMyRentalSection = findViewById(R.id.layoutMyRentalSection)

        rvMyRental = findViewById(R.id.rvMyRental)
        rvBrowseVehicle = findViewById(R.id.rvBrowseVehicle)
        tvEmptyMyRental = findViewById(R.id.tvEmptyMyRental)
        tvCarCount = findViewById(R.id.tvCarCount)

        btnFilterAll = findViewById(R.id.btnFilterAll)
        btnFilterAuto = findViewById(R.id.btnFilterAuto)
        btnFilterManual = findViewById(R.id.btnFilterManual)
        val etSearchVehicle = findViewById<EditText>(R.id.etSearchVehicle)

        rvMyRental.layoutManager = LinearLayoutManager(this)
        rvBrowseVehicle.layoutManager = LinearLayoutManager(this)

        loadVehiclesFromDb()

        vehicleAdapter = VehicleAdapter(
            context = this,
            vehicleList = vehicles,
            onVehicleClick = { selectedVehicle ->
                val intent = Intent(this, VehicleDetailActivity::class.java)
                intent.putExtra("VEHICLE_ID", selectedVehicle.vehicleId)
                startActivity(intent)
            },
            onRentClick = { selectedVehicle ->
                addVehicleToMyRental(selectedVehicle)
            }
        )
        rvBrowseVehicle.adapter = vehicleAdapter
        tvCarCount.text = "${vehicles.size} cars"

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

        setupMyRentalSection()

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_browse -> {
                    layoutBrowseSection.visibility = View.VISIBLE
                    layoutMyRentalSection.visibility = View.GONE
                    loadVehiclesFromDb()
                    applyFilter()
                    true
                }

                R.id.nav_my_rental -> {
                    layoutBrowseSection.visibility = View.GONE
                    layoutMyRentalSection.visibility = View.VISIBLE
                    loadRentalsFromDb()
                    true
                }

                R.id.nav_profile -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.main, ProfileFragment())
                        .addToBackStack(null)
                        .commit()
                    true
                }

                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadVehiclesFromDb()
        applyFilter()
        loadRentalsFromDb()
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
        val dbRentals = dbHelper.getRentalHistoryByUser(userId)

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
            rentalAdapter = RentalAdapter(this, rentals)
            rvMyRental.adapter = rentalAdapter
        } else {
            rentalAdapter.updateData(rentals)
        }

        if (rentals.isEmpty()) {
            tvEmptyMyRental.visibility = View.VISIBLE
            rvMyRental.visibility = View.GONE
        } else {
            tvEmptyMyRental.visibility = View.GONE
            rvMyRental.visibility = View.VISIBLE
        }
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
        tvCarCount.text = "${filtered.size} cars"
    }

    private fun setupMyRentalSection() {
        loadRentalsFromDb()
    }

    private fun addVehicleToMyRental(vehicle: Vehicle) {
        val prefs = getSharedPreferences("karflex_prefs", Context.MODE_PRIVATE)
        val userId = prefs.getInt("user_id", 1)

        val insertedId = dbHelper.createRental(
            vehicleId = vehicle.vehicleId,
            userId = userId,
            duration = 1
        )

        if (insertedId != -1L) {
            loadVehiclesFromDb()
            applyFilter()
            loadRentalsFromDb()
            Toast.makeText(
                this,
                "${vehicle.brand} ${vehicle.modelName} berhasil ditambahkan ke My Rental!",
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