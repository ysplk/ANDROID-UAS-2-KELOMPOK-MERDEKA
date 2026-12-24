package com.pei.sigaprentan.ui.laporan

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pei.sigaprentan.data.model.KategoriRentan
import com.pei.sigaprentan.data.model.LaporanDarurat
import com.pei.sigaprentan.data.model.UiState
import com.pei.sigaprentan.data.repository.SigapRepository
import kotlinx.coroutines.launch

class LaporanViewModel : ViewModel() {
    private val repository = SigapRepository()

    private val _laporanState = MutableLiveData<UiState<List<LaporanDarurat>>>()
    val laporanState: LiveData<UiState<List<LaporanDarurat>>> = _laporanState

    private val _kategoriState = MutableLiveData<List<KategoriRentan>>()
    val kategoriState: LiveData<List<KategoriRentan>> = _kategoriState

    private val _operationResult = MutableLiveData<Boolean>()
    val operationResult: LiveData<Boolean> = _operationResult

    init {
        fetchKategori()
        loadLaporan(null, null, null)
    }

    fun loadLaporan(query: String?, filter: String?, sort: String?) {
        _laporanState.value = UiState.Loading
        viewModelScope.launch {
            val response = repository.getLaporanList(query, filter, sort)
            if (response?.status == "success") {
                var list = response.data ?: emptyList()

                // Client-side filtering fallback for search query and triage filter
                if (!query.isNullOrEmpty()) {
                    list = list.filter {
                        it.judul.contains(query, ignoreCase = true) ||
                        it.deskripsi.contains(query, ignoreCase = true) ||
                        it.lokasi.contains(query, ignoreCase = true) ||
                        (it.kategoriRentan?.namaKategori?.contains(query, ignoreCase = true) == true)
                    }
                }

                if (!filter.isNullOrEmpty()) {
                    list = list.filter {
                        it.statusTriage.equals(filter, ignoreCase = true) ||
                        (filter == "MERAH_KRITIS" && it.priority == "Tinggi") ||
                        (filter == "KUNING_DARURAT" && it.priority == "Sedang") ||
                        (filter == "HIJAU_TERTANGANI" && (it.priority == "Rendah" || it.status == "Selesai"))
                    }
                }

                if (list.isEmpty()) {
                    _laporanState.value = UiState.Empty
                } else {
                    _laporanState.value = UiState.Success(list)
                }
            } else {
                _laporanState.value = UiState.Error(response?.message ?: "Gagal memuat data laporan", response?.errors)
            }
        }
    }

    fun fetchKategori() {
        viewModelScope.launch {
            val response = repository.getKategoriList()
            if (response?.status == "success") {
                _kategoriState.value = response.data ?: emptyList()
            }
        }
    }

    fun createLaporan(judul: String, deskripsi: String, lokasi: String, kategoriRentanId: Int, statusTriage: String, jumlahJiwaRentan: Int, buktiFotoUrl: String, userEmail: String, userName: String) {
        _laporanState.value = UiState.Loading
        viewModelScope.launch {
            val priorityStr = when (statusTriage) {
                "MERAH_KRITIS" -> "Tinggi"
                "KUNING_DARURAT" -> "Sedang"
                else -> "Rendah"
            }

            val body = mapOf(
                "title" to judul,
                "judul" to judul,
                "description" to deskripsi,
                "deskripsi" to deskripsi,
                "location" to lokasi,
                "lokasi" to lokasi,
                "category_id" to kategoriRentanId,
                "vulnerable_group_id" to kategoriRentanId,
                "kategori_rentan_id" to kategoriRentanId,
                "status_triage" to statusTriage,
                "priority" to priorityStr,
                "status" to "Pending",
                "jumlah_jiwa_rentan" to jumlahJiwaRentan,
                "evidence_photo" to buktiFotoUrl,
                "bukti_foto_url" to buktiFotoUrl,
                "user_email" to userEmail,
                "user_name" to userName
            )
            val response = repository.createLaporan(body)
            if (response?.status == "success") {
                _operationResult.value = true
                loadLaporan(null, null, null)
            } else {
                _operationResult.value = false
                _laporanState.value = UiState.Error(response?.message ?: "Gagal membuat laporan", response?.errors)
            }
        }
    }

    fun updateLaporan(id: Int, statusTriage: String) {
        _laporanState.value = UiState.Loading
        viewModelScope.launch {
            val priorityStr = when (statusTriage) {
                "MERAH_KRITIS" -> "Tinggi"
                "KUNING_DARURAT" -> "Sedang"
                else -> "Rendah"
            }
            val statusStr = if (statusTriage == "HIJAU_TERTANGANI") "Selesai" else "Pending"

            val body = mapOf(
                "status_triage" to statusTriage,
                "priority" to priorityStr,
                "status" to statusStr
            )
            val response = repository.updateLaporan(id, body)
            if (response?.status == "success") {
                _operationResult.value = true
                loadLaporan(null, null, null)
            } else {
                _operationResult.value = false
                _laporanState.value = UiState.Error(response?.message ?: "Gagal update laporan", response?.errors)
            }
        }
    }

    fun deleteLaporan(id: Int) {
        _laporanState.value = UiState.Loading
        viewModelScope.launch {
            val response = repository.deleteLaporan(id)
            if (response?.status == "success") {
                _operationResult.value = true
                loadLaporan(null, null, null)
            } else {
                _operationResult.value = false
                _laporanState.value = UiState.Error(response?.message ?: "Gagal menghapus laporan", response?.errors)
            }
        }
    }
}
