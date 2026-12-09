package com.example.homepageproject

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

    private lateinit var layoutBrowseSection: LinearLayout
    private lateinit var layoutMyRentalSection: LinearLayout

    private lateinit var btnFilterAll: Button
    private lateinit var btnFilterAuto: Button
    private lateinit var btnFilterManual: Button

    private var selectedTransmission = "ALL"
    private var searchQuery = ""
    private lateinit var rentalAdapter: RentalAdapter

    private val dummyVehicles = listOf(
        Vehicle(
            1,
            "Avanza Veloz",
            "Toyota",
            "Automatic",
            350000,
            "https://imgcdn.oto.com/large/gallery/exterior/38/2041/toyota-avanza-veloz-front-angle-low-view-718930.jpg",
            false
        ),
        Vehicle(
            2,
            "Civic RS",
            "Honda",
            "Automatic",
            650000,
            "https://imgcdn.oto.com/large/gallery/exterior/14/2482/honda-civic-rs-front-angle-low-view-530222.jpg",
            true
        ),
        Vehicle(
            3,
            "Xpander Cross",
            "Mitsubishi",
            "Manual",
            400000,
            "https://res.cloudinary.com/mufautoshow/image/upload/f_auto,f_auto/w_1200/v1608086376/moas/news/1605461108_mitsubishi-xpander-cross-kelebihan-spesifikasi-dan-harga.jpg",
            false
        ),
        Vehicle(
            4,
            "Brio RS",
            "Honda",
            "Automatic",
            280000,
            "https://admin-blog.caroline.id/uploads/medium_perbedaan_brio_rs_dan_urbanite_ec661bfa68.jpg",
            false
        )
    )

    private val dummyRentals = mutableListOf(
        Rental(
            id = 101,
            vehicleName = "Avanza Veloz",
            brand = "Toyota",
            rentalDate = "09 Dec - 11 Dec 2026",
            durationDays = 2,
            totalPrice = 700000,
            status = "Active",
            imageUrl = "https://imgcdn.oto.com/large/gallery/exterior/38/2041/toyota-avanza-veloz-front-angle-low-view-718930.jpg"
        ),
        Rental(
            id = 102,
            vehicleName = "Brio RS",
            brand = "Honda",
            rentalDate = "01 Dec - 03 Dec 2026",
            durationDays = 2,
            totalPrice = 560000,
            status = "Completed",
            imageUrl = "https://admin-blog.caroline.id/uploads/medium_perbedaan_brio_rs_dan_urbanite_ec661bfa68.jpg"
        )
    )


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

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

        vehicleAdapter = VehicleAdapter(this, dummyVehicles){ selectedVehicle ->
            addVehicleToMyRental(selectedVehicle)
        }
        rvBrowseVehicle.adapter = vehicleAdapter
        tvCarCount.text = "${dummyVehicles.size} cars"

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

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_browse -> {
                    layoutBrowseSection.visibility = View.VISIBLE
                    layoutMyRentalSection.visibility = View.GONE
                    true
                }

                R.id.nav_my_rental -> {
                    layoutBrowseSection.visibility = View.GONE
                    layoutMyRentalSection.visibility = View.VISIBLE
                    true
                }

                R.id.nav_profile -> {
                    Toast.makeText(this, "Halaman Profile (Bagian Anggota 3)", Toast.LENGTH_SHORT)
                        .show()
                    true
                }

                else -> false
            }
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
        val filtered = dummyVehicles.filter { vehicle ->
            val matchTrans = selectedTransmission == "ALL" ||
                    vehicle.transmission.equals(selectedTransmission, ignoreCase = true)
            val matchQuery = searchQuery.isEmpty() ||
                    vehicle.modelName.contains(searchQuery, ignoreCase = true) ||
                    vehicle.brand.contains(searchQuery, ignoreCase = true)
            matchTrans && matchQuery
        }
        vehicleAdapter.updateData(filtered)
        tvCarCount.text = "${filtered.size} cars"



    }
    private fun setupMyRentalSection() {
        rentalAdapter = RentalAdapter(this, dummyRentals)
        rvMyRental.adapter = rentalAdapter

        if (dummyRentals.isEmpty()) {
            tvEmptyMyRental.visibility = View.VISIBLE
            rvMyRental.visibility = View.GONE
        } else {
            tvEmptyMyRental.visibility = View.GONE
            rvMyRental.visibility = View.VISIBLE
        }
        setupMyRentalSection()
    }

    private fun addVehicleToMyRental(vehicle: Vehicle) {
        val newRental = Rental(
            id = (100..999).random(),
            vehicleName = vehicle.modelName,
            brand = vehicle.brand,
            rentalDate = "09 Dec - 10 Dec 2026",
            durationDays = 1,
            totalPrice = vehicle.pricePerDay,
            status = "Active",
            imageUrl = vehicle.imageUrl
        )

        dummyRentals.add(0, newRental)
        rentalAdapter.updateData(dummyRentals)

        tvEmptyMyRental.visibility = View.GONE
        rvMyRental.visibility = View.VISIBLE

        Toast.makeText(
            this,
            "${vehicle.brand} ${vehicle.modelName} berhasil ditambahkan ke My Rental!",
            Toast.LENGTH_SHORT
        ).show()
    }
}