package com.hemal.dpdcelectricitybillmonitor.network

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Streaming

interface BillApiService {
    @GET("site/service/download")
    @Streaming
    suspend fun downloadPdf(
        @Query("type") type: String,
        @Query("cno") cno: String,
        @Query("year") year: String? = null,
        @Query("month") month: String? = null,
        @Query("download") download: String? = null
    ): Response<ResponseBody>
}