package com.example.homepageproject.adapter

import android.app.AlertDialog
import android.content.Context
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.homepageproject.R
import com.example.homepageproject.KarflexDatabaseHelper
import com.example.homepageproject.model.Rental

class RentalAdapter(
    private val context: Context,
    private val rentalList: List<Rental>,
    private val onDataChanged: () -> Unit
) : RecyclerView.Adapter<RentalAdapter.ViewHolder>() {

    private val dbHelper = KarflexDatabaseHelper(context)

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivRentalImg: ImageView = itemView.findViewById(R.id.ivRentalImg)
        val tvRentalModel: TextView = itemView.findViewById(R.id.tvRentalModel)
        val tvRentalDuration: TextView = itemView.findViewById(R.id.tvRentalDuration)
        val btnUpdateDuration: Button = itemView.findViewById(R.id.btnUpdateDuration)
        val btnCancelRental: Button = itemView.findViewById(R.id.btnCancelRental)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_my_rental, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val rental = rentalList[position]

        holder.tvRentalModel.text = "${rental.brand} ${rental.modelName}"
        holder.tvRentalDuration.text = "Durasi: ${rental.durationDays} Hari"
        Glide.with(context).load(rental.imageUrl).into(holder.ivRentalImg)

        holder.btnUpdateDuration.setOnClickListener { showUpdateDialog(rental) }
        holder.btnCancelRental.setOnClickListener { showCancelDialog(rental) }
    }

    private fun showUpdateDialog(rental: Rental) {
        val input = EditText(context).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = "Masukkan durasi baru (hari)"
            setText(rental.durationDays.toString())
        }

        AlertDialog.Builder(context)
            .setTitle("Update Durasi Sewa")
            .setView(input)
            .setPositiveButton("Simpan") { _, _ ->
                val valStr = input.text.toString().trim()
                val newDuration = valStr.toIntOrNull() ?: 0

                if (newDuration <= 0) {
                    Toast.makeText(context, "Durasi harus angka lebih dari 0!", Toast.LENGTH_SHORT).show()
                } else {
                    dbHelper.updateRentalDuration(rental.rentalId, newDuration)
                    Toast.makeText(context, "Durasi berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                    onDataChanged()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showCancelDialog(rental: Rental) {
        AlertDialog.Builder(context)
            .setTitle("Batalkan Sewa")
            .setMessage("Yakin ingin membatalkan sewa ${rental.modelName}?")
            .setPositiveButton("Ya, Batalkan") { _, _ ->
                dbHelper.deleteRental(rental.rentalId)
                Toast.makeText(context, "Rental berhasil dibatalkan.", Toast.LENGTH_SHORT).show()
                onDataChanged()
            }
            .setNegativeButton("Tidak", null)
            .show()
    }

    override fun getItemCount(): Int = rentalList.size
}

