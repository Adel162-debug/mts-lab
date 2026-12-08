package com.example.homepageproject

import android.annotation.SuppressLint
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.RecyclerView
import java.net.URL
import java.util.concurrent.Executors

class RentalHistoryAdapter(
    private var items: List<RentalHistoryItem>
) : RecyclerView.Adapter<RentalHistoryAdapter.HistoryViewHolder>() {

    private val imageExecutor = Executors.newFixedThreadPool(2)
    private val mainHandler = Handler(Looper.getMainLooper())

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
            holder.tvStatus.setTextColor("#2B5288".toColorInt())
            holder.tvStatus.setBackgroundColor("#E8EFF8".toColorInt())
        } else {
            holder.tvStatus.setTextColor("#2E6B3E".toColorInt())
            holder.tvStatus.setBackgroundColor("#E6F4EA".toColorInt())
        }

        val rawImage = item.imageKey.trim()
        holder.ivVehicle.setImageResource(R.drawable.ic_vehicle_mpv)
        holder.ivVehicle.tag = null

        if (rawImage.startsWith("http", ignoreCase = true)) {
            holder.ivVehicle.tag = rawImage
            imageExecutor.execute {
                val bitmap = runCatching {
                    URL(rawImage).openStream().use { BitmapFactory.decodeStream(it) }
                }.getOrNull()
                if (bitmap != null) {
                    mainHandler.post {
                        if (holder.ivVehicle.tag == rawImage) {
                            holder.ivVehicle.setImageBitmap(bitmap)
                        }
                    }
                }
            }
        } else if (rawImage.isNotEmpty()) {
            val cleanName = rawImage.substringBeforeLast(".").lowercase()
            val resId = context.resources.getIdentifier(cleanName, "drawable", context.packageName)
            if (resId != 0) {
                holder.ivVehicle.setImageResource(resId)
            }
        }
    }

    override fun getItemCount(): Int = items.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newItems: List<RentalHistoryItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}
