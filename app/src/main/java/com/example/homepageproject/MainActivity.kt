package com.example.homepageproject

import android.content.Intent
import android.os.Bundle
import android.view.View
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


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        rvMyRental = findViewById<RecyclerView>(R.id.rvMyRental)
        rvBrowseVehicle = findViewById<RecyclerView>(R.id.rvBrowseVehicle)
        tvEmptyMyRental = findViewById<TextView>(R.id.tvEmptyMyRental)

        rvMyRental.layoutManager = LinearLayoutManager(this)
        rvBrowseVehicle.layoutManager = LinearLayoutManager(this)

        val dummyVehicles = listOf(
            Vehicle(1, "Avanza Veloz", "Toyota", "Automatic", 350000, "", false),
            Vehicle(2, "Civic RS", "Honda", "Automatic", 650000, "", true),
            Vehicle(3, "Xpander Cross", "Mitsubishi", "Manual", 400000, "", false),
            Vehicle(4, "Brio RS", "Honda", "Automatic", 280000, "", false)
        )

        val dummyRentals = mutableListOf(
            Rental(
                rentalId = 1,
                userId = 1,
                vehicleId = 2,
                modelName = "Civic RS",
                brand = "Honda",
                imageUrl = "",
                durationDays = 3,
                startTimestamp = System.currentTimeMillis(),
                status = "Active"
            )
        )

        rvMyRental.adapter = RentalAdapter(this, dummyRentals) {
            if (dummyRentals.isEmpty()) {
                tvEmptyMyRental.visibility = View.VISIBLE
                rvMyRental.visibility = View.GONE
            }
        }
        rvBrowseVehicle.adapter = VehicleAdapter(this, dummyVehicles)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_profile -> {
                    Toast.makeText(this, "Profile", Toast.LENGTH_SHORT).show()
                    true
                }
                else -> true
            }
        }



    }
}
