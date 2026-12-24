package com.pei.sigaprentan.ui.laporan

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.pei.sigaprentan.data.local.SessionManager
import com.pei.sigaprentan.databinding.ActivityDetailLaporanBinding

class DetailLaporanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailLaporanBinding
    private val viewModel: LaporanViewModel by viewModels()
    private lateinit var sessionManager: SessionManager
    private var reportId: Int = 1
    private var currentStatus: String = "MERAH_KRITIS"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailLaporanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        sessionManager = SessionManager(this)

        reportId = intent.getIntExtra("extra_id", 1)
        val judul = intent.getStringExtra("extra_judul") ?: "Laporan Darurat"
        val deskripsi = intent.getStringExtra("extra_deskripsi") ?: "-"
        val lokasi = intent.getStringExtra("extra_lokasi") ?: "-"
        currentStatus = intent.getStringExtra("extra_status") ?: "MERAH_KRITIS"
        val jumlahJiwa = intent.getIntExtra("extra_jumlah", 1)
        val durasi = intent.getIntExtra("extra_durasi", 0)
        val tanggal = intent.getStringExtra("extra_tanggal") ?: "-"

        binding.toolbarDetail.setNavigationOnClickListener { finish() }

        binding.tvDetailJudul.text = judul
        binding.tvDetailDeskripsi.text = deskripsi
        binding.tvDetailLokasi.text = lokasi
        binding.tvDetailJumlahJiwa.text = "👥 $jumlahJiwa Jiwa Rentan"
        binding.tvDetailDurasi.text = "⏱ Durasi Respon: $durasi menit"
        binding.tvDetailWaktu.text = tanggal

        tampilkanStatusChip(currentStatus)

        val role = sessionManager.getUserRole()
        val isOfficer = role == "admin" || role == "volunteer"

        if (isOfficer) {
            // Petugas: hanya bisa update status, tombol Hapus disembunyikan
            binding.btnSelesaikan.text = "Update Status Triase"
            binding.btnSelesaikan.visibility = View.VISIBLE
            binding.btnHapus.visibility = View.GONE
        } else {
            // Warga: tetap bisa update & hapus laporannya sendiri
            binding.btnSelesaikan.text = "Update Status Triase"
            binding.btnSelesaikan.visibility = View.VISIBLE
            binding.btnHapus.visibility = View.VISIBLE
        }

        viewModel.operationResult.observe(this) { success ->
            if (success == true) {
                Toast.makeText(this, "Aksi laporan berhasil diproses!", Toast.LENGTH_SHORT).show()
                finish()
            } else if (success == false) {
                Toast.makeText(this, "Gagal memproses aksi laporan.", Toast.LENGTH_SHORT).show()
            }
        }

        // Update Status Triase (bisa pilih Merah, Kuning, atau Hijau)
        binding.btnSelesaikan.setOnClickListener {
            val pilihanLabel = arrayOf("Merah Kritis", "Kuning Darurat", "Hijau Tertangani (Selesai)")
            val pilihanValue = arrayOf("MERAH_KRITIS", "KUNING_DARURAT", "HIJAU_TERTANGANI")
            val checkedIndex = pilihanValue.indexOf(currentStatus).coerceAtLeast(0)

            var selectedStatus = pilihanValue[checkedIndex]
            MaterialAlertDialogBuilder(this)
                .setTitle("Update Status Triase")
                .setSingleChoiceItems(pilihanLabel, checkedIndex) { _, which ->
                    selectedStatus = pilihanValue[which]
                }
                .setPositiveButton("Simpan") { _, _ ->
                    viewModel.updateLaporan(reportId, selectedStatus)
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        // Hapus Laporan (hanya tampil untuk selain Petugas)
        binding.btnHapus.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Laporan Darurat")
                .setMessage("Apakah Anda yakin ingin menghapus laporan darurat ini dari sistem?")
                .setPositiveButton("Hapus") { _, _ ->
                    viewModel.deleteLaporan(reportId)
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    private fun tampilkanStatusChip(statusTriage: String) {
        binding.chipDetailStatus.text = when (statusTriage) {
            "MERAH_KRITIS" -> "MERAH KRITIS"
            "KUNING_DARURAT" -> "KUNING DARURAT"
            else -> "HIJAU TERTANGANI"
        }

        when (statusTriage) {
            "MERAH_KRITIS" -> binding.chipDetailStatus.setChipBackgroundColorResource(android.R.color.holo_red_dark)
            "KUNING_DARURAT" -> binding.chipDetailStatus.setChipBackgroundColorResource(android.R.color.holo_orange_dark)
            else -> binding.chipDetailStatus.setChipBackgroundColorResource(android.R.color.holo_green_dark)
        }
        binding.chipDetailStatus.setTextColor(Color.WHITE)
    }
}
