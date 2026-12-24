package com.pei.sigaprentan.data.remote

import android.util.Log
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import org.json.JSONArray
import org.json.JSONObject

class MockApiInterceptor : Interceptor {

    companion object {
        private val mockLaporanList = mutableListOf<JSONObject>()
        private var nextId = 4

        // Peta dinamis email -> user_id (mendukung lebih dari 2/3 user)
        private val userIdMap = mutableMapOf(
            "petugas@sigap.com" to 1,
            "warga1@sigap.com" to 101,
            "warga2@sigap.com" to 102
        )
        private var nextUserId = 103

        private fun getOrCreateUserId(email: String): Int {
            val key = email.lowercase().trim()
            return userIdMap.getOrPut(key) { nextUserId++ }
        }

        init {
            // 1. Laporan milik WARGA 1 (id: 101)
            mockLaporanList.add(
                JSONObject("""
                    {
                        "id": 1,
                        "user_id": 101,
                        "judul": "Evakuasi Lansia Panti Jompo Terendam Banjir",
                        "title": "Evakuasi Lansia Panti Jompo Terendam Banjir",
                        "deskripsi": "Banjir setinggi 1.8 meter merendam panti jompo. 12 lansia dan 2 pengasuh terjebak di lantai 2 membutuhkan perahu evakuasi.",
                        "description": "Banjir setinggi 1.8 meter merendam panti jompo. 12 lansia dan 2 pengasuh terjebak di lantai 2 membutuhkan perahu evakuasi.",
                        "lokasi": "Jl. Melati RT 04/02, Kel. Sukamaju",
                        "location": "Jl. Melati RT 04/02, Kel. Sukamaju",
                        "kategori_rentan_id": 1,
                        "category_id": 1,
                        "vulnerable_group_id": 1,
                        "status_triage": "MERAH_KRITIS",
                        "priority": "Tinggi",
                        "skor_triase": 11,
                        "status": "Pending",
                        "jumlah_jiwa_rentan": 14,
                        "bukti_foto_url": "https://images.unsplash.com/photo-1547683905-f686c993aae5",
                        "created_at": "2026-12-25 08:30:00",
                        "responded_at": "2026-12-25 08:45:00",
                        "durasi_respons_menit": 15,
                        "response_time_audit": "15 menit",
                        "kategori_rentan": {"id": 1, "nama_kategori": "Lansia Terisolir", "name": "Lansia Terisolir", "deskripsi": "Lansia"},
                        "user": {"id": 101, "name": "Siti Aminah (Warga 1)", "email": "warga1@sigap.com", "role": "citizen"}
                    }
                """.trimIndent())
            )
            // 2. Laporan milik WARGA 2 (id: 102)
            mockLaporanList.add(
                JSONObject("""
                    {
                        "id": 2,
                        "user_id": 102,
                        "judul": "Kebutuhan Susu Formula & Popok Bayi Pengungsian",
                        "title": "Kebutuhan Susu Formula & Popok Bayi Pengungsian",
                        "deskripsi": "Sebanyak 8 balita di tenda pengungsian darurat memerlukan suplai susu formula khusus dan popok bayi.",
                        "description": "Sebanyak 8 balita di tenda pengungsian darurat memerlukan suplai susu formula khusus dan popok bayi.",
                        "lokasi": "Posko Lapangan Gedung Serbaguna",
                        "location": "Posko Lapangan Gedung Serbaguna",
                        "kategori_rentan_id": 2,
                        "category_id": 2,
                        "vulnerable_group_id": 2,
                        "status_triage": "KUNING_DARURAT",
                        "priority": "Sedang",
                        "skor_triase": 5,
                        "status": "Verified",
                        "jumlah_jiwa_rentan": 8,
                        "bukti_foto_url": "https://images.unsplash.com/photo-1488521787991-ed7bbaae773c",
                        "created_at": "2026-12-25 09:15:00",
                        "responded_at": "2026-12-25 10:00:00",
                        "durasi_respons_menit": 45,
                        "response_time_audit": "45 menit",
                        "kategori_rentan": {"id": 2, "nama_kategori": "Balita & Ibu Hamil", "name": "Balita & Ibu Hamil", "deskripsi": "Balita"},
                        "user": {"id": 102, "name": "Budi Santoso (Warga 2)", "email": "warga2@sigap.com", "role": "citizen"}
                    }
                """.trimIndent())
            )
            // 3. Laporan milik WARGA 1 (id: 101)
            mockLaporanList.add(
                JSONObject("""
                    {
                        "id": 3,
                        "user_id": 101,
                        "judul": "Bantuan Kursi Roda Warga Difabel Terdampak Gempa",
                        "title": "Bantuan Kursi Roda Warga Difabel Terdampak Gempa",
                        "deskripsi": "Warga difabel korban gempa kehilangan akses kursi roda dan memerlukan mobilitas medis.",
                        "description": "Warga difabel korban gempa kehilangan akses kursi roda dan memerlukan mobilitas medis.",
                        "lokasi": "Desa Sukamanah RT 02",
                        "location": "Desa Sukamanah RT 02",
                        "kategori_rentan_id": 3,
                        "category_id": 3,
                        "vulnerable_group_id": 3,
                        "status_triage": "HIJAU_TERTANGANI",
                        "priority": "Rendah",
                        "skor_triase": 2,
                        "status": "Selesai",
                        "jumlah_jiwa_rentan": 3,
                        "bukti_foto_url": "https://images.unsplash.com/photo-1584515979956-d9f6e5d09982",
                        "created_at": "2026-12-25 07:00:00",
                        "responded_at": "2026-12-25 07:20:00",
                        "durasi_respons_menit": 20,
                        "response_time_audit": "20 menit",
                        "kategori_rentan": {"id": 3, "nama_kategori": "Disabilitas / Keterbatasan Fisik", "name": "Disabilitas / Keterbatasan Fisik", "deskripsi": "Disabilitas"},
                        "user": {"id": 101, "name": "Siti Aminah (Warga 1)", "email": "warga1@sigap.com", "role": "citizen"}
                    }
                """.trimIndent())
            )
        }
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        val method = request.method

        val requestBodyString = try {
            val buffer = okio.Buffer()
            request.body?.writeTo(buffer)
            buffer.readUtf8()
        } catch (e: Exception) { "" }

        Log.d("MOCK_DEBUG", "$method $path | BODY: $requestBodyString")

        val jsonResponse = when {
            path.contains("login") || path.contains("register") || path.contains("auth") -> {
                val jsonBody = try { JSONObject(requestBodyString) } catch (e: Exception) { JSONObject() }
                val rawEmail = jsonBody.optString("email", "warga1@sigap.com").ifEmpty { "warga1@sigap.com" }.lowercase().trim()
                val rawName = jsonBody.optString("name", "")
                val isPetugas = rawEmail.contains("petugas") || rawEmail.contains("admin")

                val loginId = getOrCreateUserId(rawEmail)
                val loginRole = if (isPetugas) "admin" else "citizen"
                val loginName = when {
                    rawName.isNotEmpty() -> rawName
                    isPetugas -> "Petugas Kemanusiaan"
                    rawEmail == "warga1@sigap.com" -> "Siti Aminah (Warga 1)"
                    rawEmail == "warga2@sigap.com" -> "Budi Santoso (Warga 2)"
                    else -> rawEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
                }

                """{
                    "status": "success",
                    "message": "Autentikasi SiagaWarga berhasil",
                    "data": {
                        "token": "bearer_token_sigap_rentan_$loginId",
                        "user": {
                            "id": $loginId,
                            "name": ${JSONObject.quote(loginName)},
                            "email": ${JSONObject.quote(rawEmail)},
                            "role": "$loginRole"
                        }
                    },
                    "errors": null,
                    "meta": null
                }"""
            }
            path.contains("kategori") || path.contains("categories") || path.contains("vulnerable-groups") -> {
                """{
                    "status": "success",
                    "message": "Daftar kategori rentan berhasil dimuat",
                    "data": [
                        {"id": 1, "nama_kategori": "Lansia Terisolir (>60 Thn)", "name": "Lansia Terisolir (>60 Thn)", "deskripsi": "Lansia berumur di atas 60 tahun"},
                        {"id": 2, "nama_kategori": "Balita & Anak (<5 Thn)", "name": "Balita & Anak (<5 Thn)", "deskripsi": "Bayi, balita, dan ibu hamil"},
                        {"id": 3, "nama_kategori": "Disabilitas / Keterbatasan Fisik", "name": "Disabilitas / Keterbatasan Fisik", "deskripsi": "Warga difabel"},
                        {"id": 4, "nama_kategori": "Ibu Hamil & Menyusui", "name": "Ibu Hamil & Menyusui", "deskripsi": "Pasien penyakit kronis"}
                    ],
                    "errors": null,
                    "meta": {"total": 4}
                }"""
            }
            (path.contains("laporan") || path.contains("reports")) && method == "GET" -> {
                val jsonArray = JSONArray()
                mockLaporanList.forEach { jsonArray.put(it) }
                """{
                    "status": "success",
                    "message": "Daftar laporan darurat berhasil dimuat",
                    "data": $jsonArray,
                    "errors": null,
                    "meta": {"total": ${mockLaporanList.size}, "page": 1}
                }"""
            }
            (path.contains("laporan") || path.contains("reports")) && method == "POST" -> {
                val jsonBody = try { JSONObject(requestBodyString) } catch (e: Exception) { JSONObject() }

                val judulInput = jsonBody.optString("judul", jsonBody.optString("title", "Laporan Darurat Baru"))
                val deskripsiInput = jsonBody.optString("deskripsi", jsonBody.optString("description", "Berhasil diproses dengan triase otomatis."))
                val lokasiInput = jsonBody.optString("lokasi", jsonBody.optString("location", "Titik Lokasi Bencana"))
                val kategoriIdInput = jsonBody.optInt("kategori_rentan_id", jsonBody.optInt("category_id", 1))
                val jumlahJiwaInput = jsonBody.optInt("jumlah_jiwa_rentan", 1)
                val statusTriageInput = jsonBody.optString("status_triage", "KUNING_DARURAT")

                val priorityLabel = when (statusTriageInput) {
                    "MERAH_KRITIS" -> "Tinggi"
                    "KUNING_DARURAT" -> "Sedang"
                    else -> "Rendah"
                }
                val skor = when (statusTriageInput) {
                    "MERAH_KRITIS" -> 10
                    "KUNING_DARURAT" -> 5
                    else -> 2
                }

                val reporterEmail = jsonBody.optString("user_email", "warga1@sigap.com").ifEmpty { "warga1@sigap.com" }.lowercase().trim()
                val reporterId = getOrCreateUserId(reporterEmail)
                val isPetugasReporter = reporterEmail.contains("petugas") || reporterEmail.contains("admin")
                val reporterRole = if (isPetugasReporter) "admin" else "citizen"
                val reporterName = jsonBody.optString("user_name", "").ifEmpty {
                    when (reporterEmail) {
                        "warga1@sigap.com" -> "Siti Aminah (Warga 1)"
                        "warga2@sigap.com" -> "Budi Santoso (Warga 2)"
                        else -> reporterEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
                    }
                }

                val newId = nextId++
                val newItem = JSONObject().apply {
                    put("id", newId)
                    put("user_id", reporterId)
                    put("judul", judulInput)
                    put("title", judulInput)
                    put("deskripsi", deskripsiInput)
                    put("description", deskripsiInput)
                    put("lokasi", lokasiInput)
                    put("location", lokasiInput)
                    put("kategori_rentan_id", kategoriIdInput)
                    put("category_id", kategoriIdInput)
                    put("status_triage", statusTriageInput)
                    put("priority", priorityLabel)
                    put("skor_triase", skor)
                    put("status", "Pending")
                    put("jumlah_jiwa_rentan", jumlahJiwaInput)
                    put("bukti_foto_url", "https://images.unsplash.com/photo-1547683905-f686c993aae5")
                    put("created_at", "2026-12-25 04:11:00")
                    put("responded_at", "2026-12-25 04:11:00")
                    put("durasi_respons_menit", 5)
                    put("kategori_rentan", JSONObject().apply {
                        put("id", kategoriIdInput)
                        put("nama_kategori", "Kelompok Rentan")
                        put("name", "Kelompok Rentan")
                        put("deskripsi", "Prioritas")
                    })
                    put("user", JSONObject().apply {
                        put("id", reporterId)
                        put("name", reporterName)
                        put("email", reporterEmail)
                        put("role", reporterRole)
                    })
                }

                mockLaporanList.add(0, newItem)
                Log.d("MOCK_DEBUG", "CREATED id=$newId user_id=$reporterId email=$reporterEmail")

                """{
                    "status": "success",
                    "message": "Laporan berhasil disimpan ($statusTriageInput)",
                    "data": $newItem,
                    "errors": null,
                    "meta": null
                }"""
            }
            (path.contains("laporan") || path.contains("reports")) && method == "PUT" -> {
                val idToUpdate = path.substringAfterLast("/").toIntOrNull()
                val jsonBody = try { JSONObject(requestBodyString) } catch (e: Exception) { JSONObject() }
                val target = mockLaporanList.find { it.optInt("id") == idToUpdate }

                if (target != null) {
                    if (jsonBody.has("status_triage")) target.put("status_triage", jsonBody.optString("status_triage"))
                    if (jsonBody.has("priority")) target.put("priority", jsonBody.optString("priority"))
                    if (jsonBody.has("status")) target.put("status", jsonBody.optString("status"))
                    if (jsonBody.has("judul")) {
                        target.put("judul", jsonBody.optString("judul"))
                        target.put("title", jsonBody.optString("judul"))
                    }
                    if (jsonBody.has("lokasi")) {
                        target.put("lokasi", jsonBody.optString("lokasi"))
                        target.put("location", jsonBody.optString("lokasi"))
                    }
                    if (jsonBody.has("deskripsi")) {
                        target.put("deskripsi", jsonBody.optString("deskripsi"))
                        target.put("description", jsonBody.optString("deskripsi"))
                    }
                    Log.d("MOCK_DEBUG", "UPDATED id=$idToUpdate")
                }

                """{
                    "status": "success",
                    "message": "Laporan berhasil diperbarui",
                    "data": ${target ?: "{}"},
                    "errors": null,
                    "meta": null
                }"""
            }
            (path.contains("laporan") || path.contains("reports")) && method == "DELETE" -> {
                val idToDelete = path.substringAfterLast("/").toIntOrNull()
                if (idToDelete != null) {
                    mockLaporanList.removeAll { it.optInt("id") == idToDelete }
                    Log.d("MOCK_DEBUG", "DELETED id=$idToDelete")
                }
                """{
                    "status": "success",
                    "message": "Laporan berhasil dihapus",
                    "data": null,
                    "errors": null,
                    "meta": null
                }"""
            }
            else -> {
                """{
                    "status": "success",
                    "message": "Operasi berhasil",
                    "data": null,
                    "errors": null,
                    "meta": null
                }"""
            }
        }

        return Response.Builder()
            .code(200)
            .message("OK")
            .protocol(Protocol.HTTP_1_1)
            .request(request)
            .body(jsonResponse.toResponseBody("application/json".toMediaTypeOrNull()))
            .build()
    }
}
