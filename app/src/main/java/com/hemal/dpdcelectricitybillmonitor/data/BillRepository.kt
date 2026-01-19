package com.hemal.dpdcelectricitybillmonitor.data

import com.hemal.dpdcelectricitybillmonitor.network.BillApiService
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

interface BillRepository {
    /** Downloads bill PDF and returns the saved File */
    suspend fun downloadBillPdf(
        context: Context,
        type: String,
        cno: String,
        year: String? = null,
        month: String? = null
    ): File
}


class NetworkBillRepository(
    private val billApiService: BillApiService
) : BillRepository {

    override suspend fun downloadBillPdf(
        context: Context,
        type: String,
        cno: String,
        year: String?,
        month: String?
    ): File = withContext(Dispatchers.IO) {

        val response = billApiService.downloadPdf(
            type = type,
            cno = cno,
            year = year,
            month = month,
            download = if (type == "current") "true" else null
        )

        if (!response.isSuccessful || response.body() == null) {
            throw IOException("PDF download failed: ${response.code()}")
        }

        val fileName = if (type == "current" && year != null && month != null) {
            "current_${cno}_${year}_${month}.pdf"
        } else {
            "ebill_$cno.pdf"
        }

        val file = File(
            context.getExternalFilesDir(null),
            fileName
        )

        response.body()!!.byteStream().use { input ->
            file.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        return@withContext file
    }
}
