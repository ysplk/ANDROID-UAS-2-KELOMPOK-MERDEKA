package com.pei.sigaprentan.data.repository

import android.util.Log
import com.pei.sigaprentan.data.model.*
import com.pei.sigaprentan.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SigapRepository {
    private val api = RetrofitClient.apiService

    suspend fun login(email: String, pass: String): ApiResponse<AuthResponse>? {
        return withContext(Dispatchers.IO) {
            try {
                val res = api.login(mapOf("email" to email, "password" to pass))
                res.body()
            } catch (e: Exception) {
                Log.e("SIGAP_REPO", "login error", e)
                ApiResponse("error", e.localizedMessage ?: "Network error", null, null, null)
            }
        }
    }

    suspend fun register(name: String, email: String, pass: String): ApiResponse<AuthResponse>? {
        return withContext(Dispatchers.IO) {
            try {
                val res = api.register(mapOf("name" to name, "email" to email, "password" to pass))
                res.body()
            } catch (e: Exception) {
                Log.e("SIGAP_REPO", "register error", e)
                ApiResponse("error", e.localizedMessage ?: "Network error", null, null, null)
            }
        }
    }

    suspend fun getLaporanList(query: String?, filter: String?, sort: String?): ApiResponse<List<LaporanDarurat>>? {
        return withContext(Dispatchers.IO) {
            try {
                val res = api.getLaporanList(query, filter, sort)
                res.body()
            } catch (e: Exception) {
                Log.e("SIGAP_REPO", "getLaporanList error", e)
                ApiResponse("error", e.localizedMessage ?: "Network error", emptyList(), null, null)
            }
        }
    }

    suspend fun getLaporanDetail(id: Int): ApiResponse<LaporanDarurat>? {
        return withContext(Dispatchers.IO) {
            try {
                val res = api.getLaporanDetail(id)
                res.body()
            } catch (e: Exception) {
                Log.e("SIGAP_REPO", "getLaporanDetail error", e)
                ApiResponse("error", e.localizedMessage ?: "Network error", null, null, null)
            }
        }
    }

    suspend fun createLaporan(body: Map<String, Any>): ApiResponse<LaporanDarurat>? {
        return withContext(Dispatchers.IO) {
            try {
                val res = api.createLaporan(body)
                if (res.isSuccessful && res.body() != null) {
                    res.body()
                } else {
                    Log.e("SIGAP_REPO", "createLaporan failed: code=${res.code()} err=${res.errorBody()?.string()}")
                    ApiResponse("error", "Gagal membuat laporan (${res.code()})", null, null, null)
                }
            } catch (e: Exception) {
                Log.e("SIGAP_REPO", "createLaporan exception", e)
                ApiResponse("error", e.localizedMessage ?: "Terjadi kesalahan saat mengirim", null, null, null)
            }
        }
    }

    suspend fun updateLaporan(id: Int, body: Map<String, Any>): ApiResponse<LaporanDarurat>? {
        return withContext(Dispatchers.IO) {
            try {
                val res = api.updateLaporan(id, body)
                res.body()
            } catch (e: Exception) {
                Log.e("SIGAP_REPO", "updateLaporan error", e)
                ApiResponse("error", e.localizedMessage ?: "Network error", null, null, null)
            }
        }
    }

    suspend fun deleteLaporan(id: Int): ApiResponse<Any>? {
        return withContext(Dispatchers.IO) {
            try {
                val res = api.deleteLaporan(id)
                res.body()
            } catch (e: Exception) {
                Log.e("SIGAP_REPO", "deleteLaporan error", e)
                ApiResponse("error", e.localizedMessage ?: "Network error", null, null, null)
            }
        }
    }

    suspend fun getKategoriList(): ApiResponse<List<KategoriRentan>>? {
        return withContext(Dispatchers.IO) {
            try {
                val res = api.getKategoriList()
                res.body()
            } catch (e: Exception) {
                Log.e("SIGAP_REPO", "getKategoriList error", e)
                ApiResponse("error", e.localizedMessage ?: "Network error", emptyList(), null, null)
            }
        }
    }
}
