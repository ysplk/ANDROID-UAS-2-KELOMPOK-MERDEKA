package com.pei.sigaprentan.data.remote

import com.pei.sigaprentan.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("api/auth/login")
    suspend fun login(@Body body: Map<String, String>): Response<ApiResponse<AuthResponse>>

    @POST("api/auth/register")
    suspend fun register(@Body body: Map<String, String>): Response<ApiResponse<AuthResponse>>

    @GET("api/laporan")
    suspend fun getLaporanList(
        @Query("q") query: String?,
        @Query("filter") filter: String?,
        @Query("sort") sort: String?
    ): Response<ApiResponse<List<LaporanDarurat>>>

    @GET("api/laporan/{id}")
    suspend fun getLaporanDetail(@Path("id") id: Int): Response<ApiResponse<LaporanDarurat>>

    @POST("api/laporan")
    suspend fun createLaporan(@Body body: @JvmSuppressWildcards Map<String, Any>): Response<ApiResponse<LaporanDarurat>>

    @PUT("api/laporan/{id}")
    suspend fun updateLaporan(@Path("id") id: Int, @Body body: @JvmSuppressWildcards Map<String, Any>): Response<ApiResponse<LaporanDarurat>>

    @DELETE("api/laporan/{id}")
    suspend fun deleteLaporan(@Path("id") id: Int): Response<ApiResponse<Any>>

    @GET("api/kategori")
    suspend fun getKategoriList(): Response<ApiResponse<List<KategoriRentan>>>
}
