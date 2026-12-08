package com.example.homepageproject

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class RentalHistoryActivity : AppCompatActivity() {

    private lateinit var toolbarRentalHistory: Toolbar
    private lateinit var etSearchVehicle: EditText
    private lateinit var rvRentalHistory: RecyclerView
    private lateinit var tvEmptyHistory: TextView
    private lateinit var adapter: RentalHistoryAdapter
    private lateinit var dbHelper: KarflexDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rental_history)

        dbHelper = KarflexDatabaseHelper(this)
        dbHelper.writableDatabase

        toolbarRentalHistory = findViewById(R.id.toolbarRentalHistory)
        etSearchVehicle = findViewById(R.id.etSearchVehicle)
        rvRentalHistory = findViewById(R.id.rvRentalHistory)
        tvEmptyHistory = findViewById(R.id.tvEmptyHistory)

        setSupportActionBar(toolbarRentalHistory)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        toolbarRentalHistory.setNavigationOnClickListener {
            finish()
        }

        adapter = RentalHistoryAdapter(emptyList())
        rvRentalHistory.layoutManager = LinearLayoutManager(this)
        rvRentalHistory.adapter = adapter

        loadHistory(etSearchVehicle.text.toString())

        etSearchVehicle.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                loadHistory(s?.toString().orEmpty())
            }

            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    override fun onResume() {
        super.onResume()
        loadHistory(etSearchVehicle.text.toString())
    }

    private fun loadHistory(query: String) {
        val prefs = getSharedPreferences("karflex_prefs", Context.MODE_PRIVATE)
        val userId = prefs.getInt("user_id", -1)

        val mappedItems = if (userId == -1) {
            emptyList()
        } else {
            dbHelper.getRentalHistoryByUser(userId, query).map { record ->
                RentalHistoryItem(
                    rentalId = record.rentalId,
                    modelName = record.modelName,
                    brand = record.brand,
                    startDate = record.startDate,
                    durationDays = record.duration,
                    status = record.status,
                    imageKey = record.image.orEmpty()
                )
            }
        }

        adapter.updateList(mappedItems)
        tvEmptyHistory.visibility = if (mappedItems.isEmpty()) View.VISIBLE else View.GONE
        rvRentalHistory.visibility = if (mappedItems.isEmpty()) View.GONE else View.VISIBLE
    }
}
