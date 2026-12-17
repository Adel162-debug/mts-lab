package com.example.homepageproject.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.model.GlideUrl
import com.bumptech.glide.load.model.LazyHeaders
import com.example.homepageproject.R
import com.example.homepageproject.model.Rental
import java.text.NumberFormat
import java.util.Locale

class RentalAdapter(
    private val context: Context,
    private var rentalList: List<Rental>,
    private val onUpdateClick: (Rental) -> Unit = {},
    private val onCancelClick: (Rental) -> Unit = {}
) : RecyclerView.Adapter<RentalAdapter.RentalViewHolder>() {

    class RentalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivRentalVehicle: ImageView = itemView.findViewById(R.id.ivRentalVehicle)
        val tvRentalVehicleName: TextView = itemView.findViewById(R.id.tvRentalVehicleName)
        val tvRentalBrand: TextView? = itemView.findViewById(R.id.tvRentalBrand)
        val tvRentalStatus: TextView? = itemView.findViewById(R.id.tvRentalStatus)
        val tvRentalDate: TextView? = itemView.findViewById(R.id.tvRentalDate)
        val tvRentalDuration: TextView? = itemView.findViewById(R.id.tvRentalDuration)
        val btnUpdateDuration: Button = itemView.findViewById(R.id.btnUpdateDuration)
        val btnCancelRental: Button = itemView.findViewById(R.id.btnCancelRental)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RentalViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_my_rental, parent, false)
        return RentalViewHolder(view)
    }

    override fun onBindViewHolder(holder: RentalViewHolder, position: Int) {
        val rental = rentalList[position]

        val dayLabel = if (rental.durationDays == 1) "1 Day" else "${rental.durationDays} Days"
        val formattedPrice = NumberFormat.getNumberInstance(Locale("in", "ID"))
            .format(rental.totalPrice)

        holder.tvRentalBrand?.text = rental.brand
        holder.tvRentalVehicleName.text = rental.vehicleName
        holder.tvRentalDate?.text = rental.rentalDate
        holder.tvRentalDuration?.text = if (rental.totalPrice > 0) {
            "$dayLabel • Rp $formattedPrice"
        } else {
            dayLabel
        }

        holder.tvRentalStatus?.let { statusView ->
            statusView.text = if (rental.status.equals("Active", ignoreCase = true)) {
                "Active rental"
            } else {
                rental.status
            }
            if (rental.status.equals("Active", ignoreCase = true)) {
                statusView.setTextColor(Color.parseColor("#781D32"))
            } else {
                statusView.setTextColor(Color.parseColor("#5C534E"))
            }
        }

        val isBrio = rental.vehicleName.contains("brio", ignoreCase = true) ||
                rental.imageUrl.contains("brio", ignoreCase = true)

        val modelToLoad: Any = when {
            isBrio -> "file:///android_asset/brio.jpg"
            rental.imageUrl.startsWith("http", ignoreCase = true) -> {
                GlideUrl(
                    rental.imageUrl,
                    LazyHeaders.Builder()
                        .addHeader(
                            "User-Agent",
                            "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/120.0.0.0 Mobile Safari/537.36"
                        )
                        .build()
                )
            }
            rental.imageUrl.isNotEmpty() -> {
                val resId = context.resources.getIdentifier(
                    rental.imageUrl,
                    "drawable",
                    context.packageName
                )
                if (resId != 0) resId else android.R.drawable.ic_menu_gallery
            }
            else -> android.R.drawable.ic_menu_gallery
        }

        Glide.with(context)
            .load(modelToLoad)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery)
            .into(holder.ivRentalVehicle)

        holder.btnUpdateDuration.setOnClickListener { onUpdateClick(rental) }
        holder.btnCancelRental.setOnClickListener { onCancelClick(rental) }
    }

    override fun getItemCount(): Int = rentalList.size

    fun updateData(newList: List<Rental>) {
        rentalList = newList
        notifyDataSetChanged()
    }
}