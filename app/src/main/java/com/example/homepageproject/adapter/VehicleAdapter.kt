package com.example.homepageproject.adapter

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.homepageproject.R
import com.example.homepageproject.VehicleDetailActivity
import com.example.homepageproject.model.Vehicle
import java.text.NumberFormat
import java.util.Locale

class VehicleAdapter (
    private val context: Context,
    private val vehicleList: List<Vehicle>
) : RecyclerView.Adapter<VehicleAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardVehicle: CardView = itemView.findViewById(R.id.cardVehicle)
        val ivVehicleImg: ImageView = itemView.findViewById(R.id.ivVehicleImg)
        val tvModelName: TextView = itemView.findViewById(R.id.tvModelName)
        val tvBrandTrans: TextView = itemView.findViewById(R.id.tvBrandTrans)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_vehicle, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val v = vehicleList[position]

        holder.tvModelName.text = v.modelName
        holder.tvBrandTrans.text = "${v.brand} â€¢ ${v.transmission}"

        // Format IDR
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        holder.tvPrice.text = "${formatRupiah.format(v.pricePerDay)} / hari"

        Glide.with(context).load(v.imageUrl).into(holder.ivVehicleImg)

        // Card background merah kalau sedang disewa
        if (v.isRented) {
            holder.cardVehicle.setCardBackgroundColor(Color.parseColor("#FFCDD2"))
        } else {
            holder.cardVehicle.setCardBackgroundColor(Color.WHITE)
        }


        holder.itemView.setOnClickListener {
        }
    }

    override fun getItemCount(): Int = vehicleList.size
}

