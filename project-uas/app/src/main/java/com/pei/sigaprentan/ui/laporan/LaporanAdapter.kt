package com.pei.sigaprentan.ui.laporan

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.pei.sigaprentan.R
import com.pei.sigaprentan.data.model.LaporanDarurat

class LaporanAdapter(
    private var list: List<LaporanDarurat>,
    private val onItemClick: (LaporanDarurat) -> Unit
) : RecyclerView.Adapter<LaporanAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvJudul: TextView = view.findViewById(R.id.tvJudul)
        val tvPelapor: TextView = view.findViewById(R.id.tvPelapor)
        val tvDeskripsi: TextView = view.findViewById(R.id.tvDeskripsi)
        val tvLokasi: TextView = view.findViewById(R.id.tvLokasi)
        val tvJumlahJiwa: TextView = view.findViewById(R.id.tvJumlahJiwa)
        val tvKategori: TextView = view.findViewById(R.id.tvKategori)
        val tvDurasi: TextView = view.findViewById(R.id.tvDurasi)
        val chipStatusTriage: Chip = view.findViewById(R.id.chipStatusTriage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_laporan, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.tvJudul.text = item.judul
        
        val pelaporName = item.user?.name ?: "Budi Santoso (Warga)"
        holder.tvPelapor.text = "👤 Pelapor: $pelaporName"

        holder.tvDeskripsi.text = item.deskripsi
        holder.tvLokasi.text = item.lokasi
        holder.tvJumlahJiwa.text = "👥 ${item.jumlahJiwaRentan} Jiwa Rentan"
        holder.tvKategori.text = "Kategori: ${item.kategoriRentan?.namaKategori ?: "Umum"}"
        holder.tvDurasi.text = "⏱ Respon: ${item.durasiResponsMenit ?: 0} mnt"

        holder.chipStatusTriage.text = when (item.statusTriage) {
            "MERAH_KRITIS" -> "MERAH KRITIS"
            "KUNING_DARURAT" -> "KUNING DARURAT"
            else -> "HIJAU TERTANGANI"
        }

        // Color coding for triage status
        when (item.statusTriage) {
            "MERAH_KRITIS" -> {
                holder.chipStatusTriage.setChipBackgroundColorResource(android.R.color.holo_red_dark)
                holder.chipStatusTriage.setTextColor(Color.WHITE)
            }
            "KUNING_DARURAT" -> {
                holder.chipStatusTriage.setChipBackgroundColorResource(android.R.color.holo_orange_dark)
                holder.chipStatusTriage.setTextColor(Color.WHITE)
            }
            else -> {
                holder.chipStatusTriage.setChipBackgroundColorResource(android.R.color.holo_green_dark)
                holder.chipStatusTriage.setTextColor(Color.WHITE)
            }
        }

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = list.size

    fun updateData(newList: List<LaporanDarurat>) {
        list = newList
        notifyDataSetChanged()
    }
}
