package com.hemal.dpdcelectricitybillmonitor.data

import com.hemal.dpdcelectricitybillmonitor.network.BillApiService
import okhttp3.OkHttpClient
import retrofit2.Retrofit

interface AppContainer {
    val billRepository: BillRepository
}

class DefaultAppContainer: AppContainer {
    private val baseUrl = "https://dpdc.org.bd/"

    private val retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(OkHttpClient.Builder().build())
        .build()

    private val retrofitService: BillApiService by lazy {
        retrofit.create(BillApiService::class.java)
    }

    override val billRepository: BillRepository by lazy {
        NetworkBillRepository(retrofitService)
    }
}