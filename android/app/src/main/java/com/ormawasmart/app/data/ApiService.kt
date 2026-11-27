package com.ormawasmart.app.data

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ---- Auth ----
    @POST("login") suspend fun login(@Body body: LoginRequest): Response<ApiResponse<AuthData>>
    @POST("register") suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<AuthData>>
    @GET("organisasi") suspend fun organisasi(): Response<ApiResponse<List<Organisasi>>>
    @POST("logout") suspend fun logout(): Response<ApiResponse<Any>>

    // ---- Dashboard & riwayat ----
    @GET("dashboard") suspend fun dashboard(): Response<ApiResponse<DashboardData>>
    @GET("riwayat") suspend fun riwayat(@Query("search") search: String?): Response<ApiResponse<List<Aktivitas>>>

    // ---- Kegiatan (CRUD) ----
    @GET("kegiatan") suspend fun kegiatan(
        @Query("search") search: String?, @Query("status") status: String?
    ): Response<ApiResponse<List<Kegiatan>>>
    @GET("kegiatan/{id}") suspend fun kegiatanDetail(@Path("id") id: Int): Response<ApiResponse<Kegiatan>>
    @POST("kegiatan") suspend fun createKegiatan(@Body body: KegiatanRequest): Response<ApiResponse<Kegiatan>>
    @PUT("kegiatan/{id}") suspend fun updateKegiatan(@Path("id") id: Int, @Body body: KegiatanRequest): Response<ApiResponse<Kegiatan>>
    @DELETE("kegiatan/{id}") suspend fun deleteKegiatan(@Path("id") id: Int): Response<ApiResponse<Any>>
    @POST("kegiatan/bulk-delete") suspend fun bulkDelete(@Body body: BulkDeleteRequest): Response<ApiResponse<BulkResult>>

    // ---- Alur persetujuan & LPJ ----
    @POST("kegiatan/{id}/ajukan") suspend fun ajukan(@Path("id") id: Int): Response<ApiResponse<Kegiatan>>
    @POST("kegiatan/{id}/setujui") suspend fun setujui(@Path("id") id: Int, @Body body: CatatanRequest): Response<ApiResponse<Kegiatan>>
    @POST("kegiatan/{id}/tolak") suspend fun tolak(@Path("id") id: Int, @Body body: CatatanRequest): Response<ApiResponse<Kegiatan>>
    @GET("kegiatan/{id}/lpj") suspend fun lpj(@Path("id") id: Int): Response<ApiResponse<Lpj>>
    @POST("kegiatan/{id}/ajukan-lpj") suspend fun ajukanLpj(@Path("id") id: Int): Response<ApiResponse<Kegiatan>>
    @POST("kegiatan/{id}/validasi-lpj") suspend fun validasiLpj(@Path("id") id: Int, @Body body: KeputusanLpjRequest): Response<ApiResponse<Kegiatan>>

    // ---- Rencana anggaran ----
    @POST("kegiatan/{id}/anggaran") suspend fun addAnggaran(@Path("id") id: Int, @Body body: AnggaranRequest): Response<ApiResponse<Anggaran>>
    @PUT("anggaran/{id}") suspend fun updateAnggaran(@Path("id") id: Int, @Body body: AnggaranRequest): Response<ApiResponse<Anggaran>>
    @DELETE("anggaran/{id}") suspend fun deleteAnggaran(@Path("id") id: Int): Response<ApiResponse<Any>>

    // ---- Realisasi & dokumentasi (upload gambar) ----
    @Multipart
    @POST("anggaran/{id}/realisasi")
    suspend fun addRealisasi(
        @Path("id") anggaranId: Int,
        @Part("tanggal") tanggal: RequestBody,
        @Part("jumlah") jumlah: RequestBody,
        @Part("keterangan") keterangan: RequestBody,
        @Part bukti: MultipartBody.Part
    ): Response<ApiResponse<Realisasi>>
    @DELETE("realisasi/{id}") suspend fun deleteRealisasi(@Path("id") id: Int): Response<ApiResponse<Any>>

    @Multipart
    @POST("kegiatan/{id}/dokumentasi")
    suspend fun addDokumentasi(
        @Path("id") kegiatanId: Int,
        @Part("keterangan") keterangan: RequestBody,
        @Part foto: MultipartBody.Part
    ): Response<ApiResponse<Dokumentasi>>
    @DELETE("dokumentasi/{id}") suspend fun deleteDokumentasi(@Path("id") id: Int): Response<ApiResponse<Any>>
}
