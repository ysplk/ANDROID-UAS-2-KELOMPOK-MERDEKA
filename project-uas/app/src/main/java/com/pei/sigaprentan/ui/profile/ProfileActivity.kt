package com.pei.sigaprentan.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.pei.sigaprentan.data.local.SessionManager
import com.pei.sigaprentan.data.model.UiState
import com.pei.sigaprentan.databinding.ActivityProfileBinding
import com.pei.sigaprentan.ui.auth.LoginActivity
import com.pei.sigaprentan.ui.laporan.DetailLaporanActivity
import com.pei.sigaprentan.ui.laporan.LaporanAdapter
import com.pei.sigaprentan.ui.laporan.LaporanViewModel

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private val viewModel: LaporanViewModel by viewModels()
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: LaporanAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        sessionManager = SessionManager(this)

        binding.toolbarProfile.setNavigationOnClickListener { finish() }

        setupProfileInfo()
        setupRecyclerView()
        setupObservers()
        setupListeners()
    }

    private fun setupProfileInfo() {
        binding.tvProfileName.text = sessionManager.getUserName()
        binding.tvProfileEmail.text = sessionManager.getUserEmail()

        val isOfficer = sessionManager.getUserRole() == "admin" || sessionManager.getUserRole() == "volunteer"
        binding.chipProfileRole.text = if (isOfficer) "Petugas / Relawan (Officer)" else "Warga Pelapor (Citizen)"
    }

    private fun setupRecyclerView() {
        adapter = LaporanAdapter(emptyList()) { laporan ->
            val intent = Intent(this, DetailLaporanActivity::class.java).apply {
                putExtra("extra_id", laporan.id)
                putExtra("extra_judul", laporan.judul)
                putExtra("extra_deskripsi", laporan.deskripsi)
                putExtra("extra_lokasi", laporan.lokasi)
                putExtra("extra_status", laporan.statusTriage)
                putExtra("extra_jumlah", laporan.jumlahJiwaRentan)
                putExtra("extra_durasi", laporan.durasiResponsMenit ?: 0)
                putExtra("extra_tanggal", laporan.createdAt ?: "-")
            }
            startActivity(intent)
        }
        binding.rvProfileHistory.apply {
            layoutManager = LinearLayoutManager(this@ProfileActivity)
            adapter = this@ProfileActivity.adapter
        }
    }

    private fun setupObservers() {
        viewModel.laporanState.observe(this) { state ->
            if (state is UiState.Success) {
                val list = state.data
                val total = list.size
                val activeCount = list.count { it.statusTriage == "MERAH_KRITIS" || it.statusTriage == "KUNING_DARURAT" || it.status == "Pending" || it.status == "Verified" }
                val doneCount = list.count { it.statusTriage == "HIJAU_TERTANGANI" || it.status == "Selesai" }

                binding.tvStatTotal.text = total.toString()
                binding.tvStatActive.text = activeCount.toString()
                binding.tvStatDone.text = doneCount.toString()

                adapter.updateData(list)
            }
        }
    }

    private fun setupListeners() {
        binding.btnProfileLogout.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Keluar Akun (Logout)")
                .setMessage("Apakah Anda yakin ingin keluar dari sesi aplikasi SIGAP Rentan?")
                .setPositiveButton("Keluar") { _, _ ->
                    sessionManager.logout()
                    val intent = Intent(this, LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finishAffinity()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }
}
