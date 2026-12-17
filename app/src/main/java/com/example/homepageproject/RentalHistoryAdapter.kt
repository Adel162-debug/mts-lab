package com.example.homepageproject

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.RecyclerView
import com.example.homepageproject.util.AssetImageLoader

class RentalHistoryAdapter(
    private var items: List<RentalHistoryItem>
) : RecyclerView.Adapter<RentalHistoryAdapter.HistoryViewHolder>() {

    class HistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivVehicle: ImageView = itemView.findViewById(R.id.ivHistoryVehicle)
        val tvModelName: TextView = itemView.findViewById(R.id.tvHistoryModelName)
        val tvBrand: TextView = itemView.findViewById(R.id.tvHistoryBrand)
        val tvStartDate: TextView = itemView.findViewById(R.id.tvHistoryStartDate)
        val tvDuration: TextView = itemView.findViewById(R.id.tvHistoryDuration)
        val tvStatus: TextView = itemView.findViewById(R.id.tvHistoryStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_rental_history, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context

        holder.tvModelName.text = item.modelName
        holder.tvBrand.text = item.brand
        holder.tvStartDate.text = context.getString(R.string.history_start_date, item.startDate)
        holder.tvDuration.text = context.resources.getQuantityString(
            R.plurals.rental_duration_days,
            item.durationDays,
            item.durationDays
        )
        holder.tvStatus.text = item.status

        if (item.status.equals("Active", ignoreCase = true)) {
            holder.tvStatus.setTextColor("#2E7D32".toColorInt())
            holder.tvStatus.setBackgroundColor("#E8F5E9".toColorInt())
        } else {
            holder.tvStatus.setTextColor("#6E656C".toColorInt())
            holder.tvStatus.setBackgroundColor("#EFECE9".toColorInt())
        }

        AssetImageLoader.load(
            context = context,
            imageView = holder.ivVehicle,
            imageUrlOrKey = item.imageKey,
            modelName = item.modelName
        )
    }

    override fun getItemCount(): Int = items.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newItems: List<RentalHistoryItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}