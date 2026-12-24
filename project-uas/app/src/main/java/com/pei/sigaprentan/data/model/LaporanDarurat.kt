package com.pei.sigaprentan.data.model

import com.google.gson.annotations.SerializedName

data class LaporanDarurat(
    @SerializedName("id") val id: Int,
    @SerializedName("user_id") val userId: Int? = null,
    @SerializedName("judul") val rawJudul: String? = null,
    @SerializedName("title") val rawTitle: String? = null,
    @SerializedName("deskripsi") val rawDeskripsi: String? = null,
    @SerializedName("description") val rawDescription: String? = null,
    @SerializedName("lokasi") val rawLokasi: String? = null,
    @SerializedName("location") val rawLocation: String? = null,
    @SerializedName("kategori_rentan_id") val rawKategoriRentanId: Int? = null,
    @SerializedName("category_id") val rawCategoryId: Int? = null,
    @SerializedName("vulnerable_group_id") val rawVulnerableGroupId: Int? = null,
    @SerializedName("status_triage") val rawStatusTriage: String? = null,
    @SerializedName("priority") val priority: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("skor_triase") val skorTriase: Int? = null,
    @SerializedName("jumlah_jiwa_rentan") val rawJumlahJiwaRentan: Int? = null,
    @SerializedName("bukti_foto_url") val rawBuktiFotoUrl: String? = null,
    @SerializedName("evidence_photo") val rawEvidencePhoto: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("responded_at") val respondedAt: String? = null,
    @SerializedName("durasi_respons_menit") val rawDurasiResponsMenit: Int? = null,
    @SerializedName("response_time_audit") val responseTimeAudit: String? = null,
    @SerializedName("kategori_rentan") val rawKategoriRentan: KategoriRentan? = null,
    @SerializedName("category") val category: KategoriRentan? = null,
    @SerializedName("vulnerable_group") val vulnerableGroup: KategoriRentan? = null,
    @SerializedName("user") val user: User? = null
) {
    val judul: String
        get() = rawJudul ?: rawTitle ?: "Laporan Darurat"

    val deskripsi: String
        get() = rawDeskripsi ?: rawDescription ?: ""

    val lokasi: String
        get() = rawLokasi ?: rawLocation ?: ""

    val kategoriRentanId: Int
        get() = rawKategoriRentanId ?: rawCategoryId ?: rawVulnerableGroupId ?: 1

    val statusTriage: String
        get() {
            if (!rawStatusTriage.isNullOrEmpty()) return rawStatusTriage
            return when (priority) {
                "Tinggi" -> "MERAH_KRITIS"
                "Sedang" -> "KUNING_DARURAT"
                "Rendah" -> "HIJAU_TERTANGANI"
                else -> when (status) {
                    "Selesai" -> "HIJAU_TERTANGANI"
                    "Disalurkan", "Verified" -> "KUNING_DARURAT"
                    else -> "MERAH_KRITIS"
                }
            }
        }

    val jumlahJiwaRentan: Int
        get() = rawJumlahJiwaRentan ?: 1

    val buktiFotoUrl: String?
        get() = rawBuktiFotoUrl ?: rawEvidencePhoto

    val durasiResponsMenit: Int?
        get() = rawDurasiResponsMenit ?: 15

    val kategoriRentan: KategoriRentan?
        get() = rawKategoriRentan ?: category ?: vulnerableGroup
}

data class User(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("role") val role: String? = null
)

data class AuthResponse(
    @SerializedName("token") val token: String,
    @SerializedName("user") val user: User
)

// --- TAMBAHAN UNTUK TRIASE OTOMATIS ---
data class HasilTriase(
    val skor: Int,
    val statusTriage: String, // MERAH_KRITIS, KUNING_DARURAT, HIJAU_TERTANGANI
    val priority: String      // Tinggi, Sedang, Rendah
)

object TriaseCalculator {
    /**
     * - adaLansiaBalita: +3
     * - adaDisabilitas: +4
     * - levelAncaman: 5 (Mengancam jiwa), 3 (Terisolasi/Evakuasi), 1 (Logistik/Ringan)
     * - levelAkses: 3 (Tak bisa gerak & sendirian), 2 (Ada pendamping, akses putus), 0 (Bisa ke titik kumpul)
     */
    fun hitung(
        adaLansiaBalita: Boolean,
        adaDisabilitas: Boolean,
        levelAncaman: Int,
        levelAkses: Int
    ): HasilTriase {
        var skor = 0
        if (adaLansiaBalita) skor += 3
        if (adaDisabilitas) skor += 4
        skor += levelAncaman
        skor += levelAkses

        val isRentan = adaLansiaBalita || adaDisabilitas

        return when {
            skor >= 7 || (levelAncaman == 5 && isRentan) ->
                HasilTriase(skor, "MERAH_KRITIS", "Tinggi")
            skor in 4..6 ->
                HasilTriase(skor, "KUNING_DARURAT", "Sedang")
            else ->
                HasilTriase(skor, "HIJAU_TERTANGANI", "Rendah")
        }
    }
}
