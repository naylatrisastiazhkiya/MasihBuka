package com.example.masibuka

import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PlaceAdapter(
    private var items: List<Place>,
    private val onConfirm: (Place) -> Unit,
    private val onOpenDetail: (Place) -> Unit
) : RecyclerView.Adapter<PlaceAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvName: TextView = v.findViewById(R.id.tvName)
        val tvDistance: TextView = v.findViewById(R.id.tvDistance)
        val tvStatus: TextView = v.findViewById(R.id.tvStatus)
        val tvTime: TextView = v.findViewById(R.id.tvTime)
        val tvConfirm: TextView = v.findViewById(R.id.tvConfirm)
    }

    fun setData(newItems: List<Place>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_place, parent, false)
        return VH(view)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val place = items[position]

        holder.tvName.text = place.name
        val distance = if (place.distanceMeters < 1000) {
            "${place.distanceMeters.toInt()} m"
        } else {
            "%.1f km".format(place.distanceMeters / 1000)
        }
        holder.tvDistance.text = "${place.category}  •  $distance dari lokasi"

        if (place.isVerified()) {
            holder.tvStatus.text = "Terverifikasi buka"
            holder.tvStatus.setTextColor(holder.itemView.context.getColor(R.color.status_open_text))
            holder.tvStatus.setBackgroundResource(R.drawable.bg_chip_green)
        } else {
            holder.tvStatus.text = "Belum terkonfirmasi"
            holder.tvStatus.setTextColor(holder.itemView.context.getColor(R.color.status_pending_text))
            holder.tvStatus.setBackgroundResource(R.drawable.bg_chip_pink)
        }

        holder.tvTime.text = place.lastConfirmedAt?.let {
            "Konfirmasi " + DateUtils.getRelativeTimeSpanString(
                it.toDate().time,
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS
            ) + " · ${place.confirmCount} kali"
        } ?: "Belum ada riwayat konfirmasi"

        holder.tvConfirm.setOnClickListener { onConfirm(place) }
        holder.itemView.setOnClickListener { onOpenDetail(place) }
    }
}
