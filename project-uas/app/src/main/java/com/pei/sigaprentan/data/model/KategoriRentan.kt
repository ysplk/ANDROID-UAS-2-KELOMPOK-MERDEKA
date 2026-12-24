package com.pei.sigaprentan.data.model

import com.google.gson.annotations.SerializedName

data class KategoriRentan(
    @SerializedName("id") val id: Int,
    @SerializedName("nama_kategori") val rawNamaKategori: String? = null,
    @SerializedName("name") val rawName: String? = null,
    @SerializedName("deskripsi") val rawDeskripsi: String? = null,
    @SerializedName("description") val rawDescription: String? = null
) {
    val namaKategori: String
        get() = rawNamaKategori ?: rawName ?: "Umum"

    val deskripsi: String?
        get() = rawDeskripsi ?: rawDescription
}
