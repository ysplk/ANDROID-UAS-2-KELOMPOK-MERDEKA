package com.pei.sigaprentan.ui.home

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.pei.sigaprentan.R
import com.pei.sigaprentan.data.local.SessionManager
import com.pei.sigaprentan.data.model.UiState
import com.pei.sigaprentan.databinding.FragmentHomeBinding
import com.pei.sigaprentan.ui.laporan.DetailLaporanActivity
import com.pei.sigaprentan.ui.laporan.LaporanAdapter
import com.pei.sigaprentan.ui.laporan.LaporanViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LaporanViewModel by activityViewModels()
    private lateinit var adapter: LaporanAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        setupRecyclerView()
        setupObservers()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadLaporan(null, null, null)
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
        binding.rvLaporan.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@HomeFragment.adapter
        }
    }

    private fun setupObservers() {
        viewModel.laporanState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is UiState.Loading -> {
                    binding.swipeRefresh.isRefreshing = true
                    binding.progressBar.visibility = View.VISIBLE
                    binding.layoutEmptyState.visibility = View.GONE
                    binding.rvLaporan.visibility = View.GONE
                }
                is UiState.Success -> {
                    binding.swipeRefresh.isRefreshing = false
                    binding.progressBar.visibility = View.GONE

                    val role = sessionManager.getUserRole()
                    val userEmail = sessionManager.getUserEmail()

                    val filteredData = if (role == "citizen") {
                        state.data.filter { laporan ->
                            val rEmail = laporan.user?.email ?: ""
                            rEmail.equals(userEmail, ignoreCase = true)
                        }
                    } else {
                        state.data
                    }

                    if (filteredData.isEmpty()) {
                        binding.rvLaporan.visibility = View.GONE
                        binding.layoutEmptyState.visibility = View.VISIBLE
                    } else {
                        binding.layoutEmptyState.visibility = View.GONE
                        binding.rvLaporan.visibility = View.VISIBLE
                        adapter.updateData(filteredData)
                    }
                }
                is UiState.Empty -> {
                    binding.swipeRefresh.isRefreshing = false
                    binding.progressBar.visibility = View.GONE
                    binding.rvLaporan.visibility = View.GONE
                    binding.layoutEmptyState.visibility = View.VISIBLE
                }
                is UiState.Error -> {
                    binding.swipeRefresh.isRefreshing = false
                    binding.progressBar.visibility = View.GONE
                    binding.rvLaporan.visibility = View.GONE
                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setupListeners() {
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadLaporan(null, null, null)
        }

        binding.btnResetFilter.setOnClickListener {
            binding.etSearch.setText("")
            binding.chipSemua.isChecked = true
            viewModel.loadLaporan(null, null, null)
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim()
                viewModel.loadLaporan(query, null, null)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.chipGroupFilters.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.chipMerah -> viewModel.loadLaporan(null, "MERAH_KRITIS", null)
                R.id.chipKuning -> viewModel.loadLaporan(null, "KUNING_DARURAT", null)
                R.id.chipHijau -> viewModel.loadLaporan(null, "HIJAU_TERTANGANI", null)
                else -> viewModel.loadLaporan(null, null, null)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
