package com.example.homepageproject

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.homepageproject.adapter.RentalAdapter
import com.example.homepageproject.model.Rental

class MyRentalFragment : Fragment() {

    private lateinit var dbHelper: KarflexDatabaseHelper
    private lateinit var adapter: RentalAdapter

    private lateinit var tvActiveBadge: TextView
    private lateinit var tvIntroTitle: TextView
    private lateinit var rvMyRentals: RecyclerView
    private lateinit var layoutEmptyRental: LinearLayout
    private lateinit var btnBrowseVehicles: Button
    private lateinit var tvViewRentalHistory: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_my_rental, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = KarflexDatabaseHelper(requireContext())

        tvActiveBadge = view.findViewById(R.id.tvActiveBadge)
        tvIntroTitle = view.findViewById(R.id.tvIntroTitle)
        rvMyRentals = view.findViewById(R.id.rvMyRentals)
        layoutEmptyRental = view.findViewById(R.id.layoutEmptyRental)
        btnBrowseVehicles = view.findViewById(R.id.btnBrowseVehicles)
        tvViewRentalHistory = view.findViewById(R.id.tvViewRentalHistory)

        tvIntroTitle.text = styleMaroonPeriod("Good plans.\nGreat journeys.")

        adapter = RentalAdapter(
            context = requireContext(),
            rentalList = mutableListOf(),
            onUpdateClick = { rental: Rental -> showUpdateDurationDialog(rental) },
            onCancelClick = { rental: Rental -> showCancelRentalDialog(rental) }
        )

        rvMyRentals.layoutManager = LinearLayoutManager(requireContext())
        rvMyRentals.adapter = adapter

        btnBrowseVehicles.setOnClickListener {
            (activity as? MainActivity)?.switchTab(BottomNavHelper.Tab.BROWSE)
        }

        tvViewRentalHistory.setOnClickListener {
            runCatching {
                val clazz = Class.forName("com.example.homepageproject.RentalHistoryActivity")
                startActivity(Intent(requireContext(), clazz))
            }.onFailure {
                Toast.makeText(
                    requireContext(),
                    "Rental History screen is not available yet.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        loadActiveRentals()
    }

    override fun onResume() {
        super.onResume()
        if (::dbHelper.isInitialized) {
            loadActiveRentals()
        }
    }

    fun loadActiveRentals() {
        val prefs = requireContext().getSharedPreferences("karflex_prefs", Context.MODE_PRIVATE)
        val userId = prefs.getInt("user_id", 1)

        val activeRecords = dbHelper.getActiveRentalsByUser(userId)

        val mappedRentals = activeRecords.map { record ->
            val vehicleRecord = dbHelper.getVehicleById(record.vehicleId)
            val pricePerDay = vehicleRecord?.pricePerDay ?: 0
            val imageKey = record.image ?: vehicleRecord?.image.orEmpty()

            Rental(
                id = record.rentalId,
                vehicleName = record.modelName,
                brand = record.brand,
                rentalDate = record.startDate,
                durationDays = record.duration,
                totalPrice = pricePerDay * record.duration,
                status = record.status,
                imageUrl = imageKey
            )
        }

        tvActiveBadge.text = "${mappedRentals.size} active"
        adapter.updateData(mappedRentals)

        if (mappedRentals.isEmpty()) {
            rvMyRentals.visibility = View.GONE
            layoutEmptyRental.visibility = View.VISIBLE
        } else {
            rvMyRentals.visibility = View.VISIBLE
            layoutEmptyRental.visibility = View.GONE
        }
    }

    private fun showUpdateDurationDialog(rental: Rental) {
        val input = EditText(requireContext()).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(rental.durationDays.toString())
            setSelection(text.length)
            hint = "Duration (days)"
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Update Duration")
            .setMessage("Enter new duration for ${rental.vehicleName}:")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val raw = input.text.toString().trim()
                if (raw.isEmpty()) {
                    Toast.makeText(requireContext(), "Duration must be filled.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val days = raw.toIntOrNull()
                if (days == null) {
                    Toast.makeText(
                        requireContext(),
                        "Duration must be a number.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }
                if (days <= 0) {
                    Toast.makeText(
                        requireContext(),
                        "Duration must be greater than 0.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                val updated = dbHelper.updateRentalDuration(rental.id, days)
                if (updated > 0) {
                    Toast.makeText(requireContext(), "Duration updated.", Toast.LENGTH_SHORT).show()
                    loadActiveRentals()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Failed to update duration.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showCancelRentalDialog(rental: Rental) {
        AlertDialog.Builder(requireContext())
            .setTitle("Cancel Rental")
            .setMessage("Are you sure you want to cancel ${rental.brand} ${rental.vehicleName}?")
            .setPositiveButton("Yes") { _, _ ->
                val deleted = dbHelper.deleteRental(rental.id)
                if (deleted > 0) {
                    Toast.makeText(requireContext(), "Rental cancelled.", Toast.LENGTH_SHORT).show()
                    loadActiveRentals()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Failed to cancel rental.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun styleMaroonPeriod(text: String): SpannableString {
        return SpannableString(text).apply {
            if (text.endsWith(".")) {
                setSpan(
                    ForegroundColorSpan(Color.parseColor("#781D32")),
                    text.length - 1,
                    text.length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }
    }
}