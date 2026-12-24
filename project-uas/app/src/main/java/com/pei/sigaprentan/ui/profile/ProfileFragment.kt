package com.pei.sigaprentan.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.pei.sigaprentan.data.local.SessionManager
import com.pei.sigaprentan.data.model.UiState
import com.pei.sigaprentan.databinding.FragmentProfileBinding
import com.pei.sigaprentan.ui.auth.LoginActivity
import com.pei.sigaprentan.ui.laporan.DetailLaporanActivity
import com.pei.sigaprentan.ui.laporan.LaporanAdapter
import com.pei.sigaprentan.ui.laporan.LaporanViewModel

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LaporanViewModel by activityViewModels()
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: LaporanAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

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
            val intent = Intent(requireContext(), DetailLaporanActivity::class.java).apply {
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
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@ProfileFragment.adapter
        }
    }

    private fun setupObservers() {
        viewModel.laporanState.observe(viewLifecycleOwner) { state ->
            if (state is UiState.Success) {
                val role = sessionManager.getUserRole()
                val userEmail = sessionManager.getUserEmail()

                val list = if (role == "citizen") {
                    state.data.filter { laporan ->
                        val rEmail = laporan.user?.email ?: ""
                        val rId = laporan.userId ?: laporan.user?.id ?: 0
                        val expectedId = if (userEmail.contains("warga2", ignoreCase = true)) 102 else 101
                        rEmail.equals(userEmail, ignoreCase = true) || rId == expectedId || rEmail.isEmpty()
                    }
                } else {
                    state.data
                }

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
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Keluar Akun (Logout)")
                .setMessage("Apakah Anda yakin ingin keluar dari sesi aplikasi SIGAP Rentan?")
                .setPositiveButton("Keluar") { _, _ ->
                    sessionManager.logout()
                    val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    requireActivity().finishAffinity()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
