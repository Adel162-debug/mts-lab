package com.example.homepageproject.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.homepageproject.KarflexDatabaseHelper
import com.example.homepageproject.R
import com.example.homepageproject.model.Rental
import java.text.NumberFormat
import java.util.Locale

class RentalAdapter(
    private val context: Context,
    private var rentalList: List<Rental>
) : RecyclerView.Adapter<RentalAdapter.RentalViewHolder>() {

    private val dbHelper = KarflexDatabaseHelper(context)

    class RentalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivRentalVehicle: ImageView = itemView.findViewById(R.id.ivRentalVehicle)
        val tvRentalVehicleName: TextView = itemView.findViewById(R.id.tvRentalVehicleName)
        val tvRentalStatus: TextView = itemView.findViewById(R.id.tvRentalStatus)
        val tvRentalDate: TextView = itemView.findViewById(R.id.tvRentalDate)
        val tvRentalTotalPrice: TextView = itemView.findViewById(R.id.tvRentalTotalPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RentalViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_rental, parent, false)
        return RentalViewHolder(view)
    }

    override fun onBindViewHolder(holder: RentalViewHolder, position: Int) {
        val rental = rentalList[position]

        holder.tvRentalVehicleName.text = "${rental.brand} ${rental.vehicleName}"
        holder.tvRentalDate.text = "${rental.rentalDate} (${rental.durationDays} Days)"

        val formattedPrice = NumberFormat.getNumberInstance(Locale("in", "ID"))
            .format(rental.totalPrice)
        holder.tvRentalTotalPrice.text = "Total: Rp $formattedPrice"

        holder.tvRentalStatus.text = rental.status
        if (rental.status.equals("Active", ignoreCase = true)) {
            holder.tvRentalStatus.setBackgroundColor(Color.parseColor("#E8F5E9"))
            holder.tvRentalStatus.setTextColor(Color.parseColor("#2E7D32"))
        } else {
            holder.tvRentalStatus.setBackgroundColor(Color.parseColor("#EFECE9"))
            holder.tvRentalStatus.setTextColor(Color.parseColor("#5C534E"))
        }

        val imageResId = if (rental.imageUrl.isNotEmpty() && !rental.imageUrl.startsWith("http")) {
            context.resources.getIdentifier(rental.imageUrl, "drawable", context.packageName)
        } else {
            0
        }

        Glide.with(context)
            .load(if (imageResId != 0) imageResId else rental.imageUrl.ifEmpty { android.R.drawable.ic_menu_gallery })
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery)
            .into(holder.ivRentalVehicle)
    }

    override fun getItemCount(): Int = rentalList.size

    fun updateData(newList: List<Rental>) {
        rentalList = newList
        notifyDataSetChanged()
    }
}