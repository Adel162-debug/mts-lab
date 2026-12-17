package com.example.homepageproject.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.model.GlideUrl
import com.bumptech.glide.load.model.LazyHeaders
import com.example.homepageproject.R
import com.example.homepageproject.model.Vehicle
import java.text.NumberFormat
import java.util.Locale

class VehicleAdapter(
    private val context: Context,
    private var vehicleList: List<Vehicle>,
    private val onVehicleClick: (Vehicle) -> Unit = {},
    private val onRentClick: (Vehicle) -> Unit = {}
) : RecyclerView.Adapter<VehicleAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardVehicle: CardView = itemView.findViewById(R.id.cvCardVehicle)
        val ivVehicleImg: ImageView = itemView.findViewById(R.id.ivVehicleImg)
        val tvStatusBadge: TextView = itemView.findViewById(R.id.tvStatusBadge)
        val tvBrand: TextView = itemView.findViewById(R.id.tvBrand)
        val tvModelName: TextView = itemView.findViewById(R.id.tvModelName)
        val tvTransmission: TextView = itemView.findViewById(R.id.tvTransmission)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_vehicle, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val v = vehicleList[position]

        holder.tvBrand.text = v.brand
        holder.tvModelName.text = v.modelName
        holder.tvTransmission.text = v.transmission

        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
            maximumFractionDigits = 0
        }
        holder.tvPrice.text = formatRupiah.format(v.pricePerDay)

        val isBrio = v.modelName.contains("brio", ignoreCase = true) ||
                v.imageUrl.contains("brio", ignoreCase = true)

        val modelToLoad: Any = when {
            isBrio -> "file:///android_asset/brio.jpg"
            v.imageUrl.startsWith("http", ignoreCase = true) -> GlideUrl(
                v.imageUrl,
                LazyHeaders.Builder()
                    .addHeader(
                        "User-Agent",
                        "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/120.0.0.0 Mobile Safari/537.36"
                    )
                    .build()
            )
            else -> R.mipmap.ic_launcher
        }

        Glide.with(context)
            .load(modelToLoad)
            .placeholder(R.mipmap.ic_launcher)
            .error(R.mipmap.ic_launcher)
            .into(holder.ivVehicleImg)

        if (v.isRented) {
            holder.tvStatusBadge.text = "• Rented Out"
            holder.tvStatusBadge.setTextColor(Color.parseColor("#B71C1C"))
            holder.cardVehicle.setCardBackgroundColor(Color.parseColor("#FFCDD2"))
        } else {
            holder.tvStatusBadge.text = "• Available"
            holder.tvStatusBadge.setTextColor(Color.parseColor("#6B1D2F"))
            holder.cardVehicle.setCardBackgroundColor(Color.parseColor("#FAF7F2"))
        }

        holder.itemView.setOnClickListener {
            onVehicleClick(v)
        }
        holder.cardVehicle.setOnLongClickListener {
            if (v.isRented) {
                Toast.makeText(
                    context,
                    "${v.brand} ${v.modelName} is currently rented out.",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                onRentClick(v)
            }
            true
        }
    }

    override fun getItemCount(): Int = vehicleList.size

    fun updateData(newList: List<Vehicle>) {
        vehicleList = newList
        notifyDataSetChanged()
    }
}