package com.hemal.dpdcelectricitybillmonitor.pdf

import com.hemal.dpdcelectricitybillmonitor.data.BillRepository
import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/**
 * Sealed class representing the different states of PDF loading
 */
sealed class PdfState {
    data object Idle : PdfState()
    data object Loading : PdfState()
    data class Success(
        val bitmaps: List<Bitmap>,
        val pdfFile: File,
        val billData: BillData? = null,
        val billType: String = ""
    ) : PdfState()
    data class Error(val message: String) : PdfState()
}

/**
 * ViewModel for managing PDF download and rendering state
 */
class PdfViewModel(
    private val billRepository: BillRepository
) : ViewModel() {
    private val _pdfState = MutableStateFlow<PdfState>(PdfState.Idle)
    val pdfState: StateFlow<PdfState> = _pdfState.asStateFlow()

    /**
     * Downloads and renders a PDF for the given consumer number.
     * Handles network errors and API failures.
     *
     * @param context Android context for file operations
     * @param type Bill type ("ebill" or "current")
     * @param cno Consumer number to fetch the bill for
     * @param year Year (required for "current" type)
     * @param month Month (required for "current" type)
     */
    fun loadPdf(
        context: Context,
        type: String,
        cno: String,
        year: String? = null,
        month: String? = null
    ) {
        // Validate CNO
        if (cno.isBlank()) {
            _pdfState.value = PdfState.Error("Please enter a valid consumer number")
            return
        }

        // Validate year and month for current type
        if (type == "current") {
            if (year.isNullOrBlank() || month.isNullOrBlank()) {
                _pdfState.value = PdfState.Error("Please select year and month for current bill")
                return
            }
        }

        // Set loading state
        _pdfState.value = PdfState.Loading

        viewModelScope.launch {
            try {
                // Download PDF using repository
                val pdfFile = billRepository.downloadBillPdf(context, type, cno, year, month)

                // Render PDF to bitmaps
                val bitmaps = renderPdfToBitmaps(context, pdfFile)

                if (bitmaps.isEmpty()) {
                    _pdfState.value = PdfState.Error("Failed to render PDF. The file may be corrupted or invalid.")
                    pdfFile.delete()
                    return@launch
                }

                // Success
                _pdfState.value = PdfState.Success(bitmaps, pdfFile, billType = type)

                // Extract text from PDF in background (only for e-bills)
                if (type == "ebill") {
                    extractTextFromPdf(pdfFile)
                }
            } catch (e: IOException) {
                // Handle network/API errors
                _pdfState.value = PdfState.Error("Failed to download PDF. Please check your internet connection and try again.")
                e.printStackTrace()
            } catch (e: Exception) {
                // Handle any unexpected errors
                _pdfState.value = PdfState.Error("An error occurred: ${e.message ?: "Unknown error"}")
                e.printStackTrace()
            }
        }
    }

    /**
     * Extracts text from PDF file in background thread and logs to Logcat
     */
    private fun extractTextFromPdf(pdfFile: File) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                PDDocument.load(pdfFile).use { document ->
                    val stripper = PDFTextStripper()
                    val fullText = stripper.getText(document)

                    Log.d("PdfViewModel", "=== PDF Text Extraction Started ===")
                    Log.d("PdfViewModel", "Total pages: ${document.numberOfPages}")
                    Log.d("PdfViewModel", fullText)
                    Log.d("PdfViewModel", "=== PDF Text Extraction Completed ===")

                    // Parse the text into structured data
                    val billData = parseBillData(fullText)

                    // Update state with parsed data
                    val currentState = _pdfState.value
                    if (currentState is PdfState.Success) {
                        _pdfState.value = currentState.copy(billData = billData)
                        Log.d("PdfViewModel", "Bill data parsed: ${billData.paymentHistory.size} entries")
                    }
                }
            } catch (e: Exception) {
                Log.e("PdfViewModel", "Failed to extract text from PDF", e)
            }
        }
    }

    /**
     * Parses extracted text into structured bill data
     */
    private fun parseBillData(text: String): BillData {
        val lines = text.lines()
        val customerInfo = parseCustomerInfo(lines)
        val paymentHistory = parsePaymentHistory(lines)

        return BillData(customerInfo, paymentHistory)
    }

    private fun parseCustomerInfo(lines: List<String>): CustomerInfo {
        val infoMap = mutableMapOf<String, String>()

        for (line in lines) {
            when {
                line.contains("NOCS:") -> {
                    val parts = line.split("Sanction Load:")
                    infoMap["nocs"] = parts[0].substringAfter("NOCS:").trim()
                    infoMap["sanctionLoad"] = parts.getOrNull(1)?.trim() ?: ""
                }
                line.contains("Customer No:") -> {
                    val parts = line.split("Meter No:")
                    infoMap["customerNo"] = parts[0].substringAfter("Customer No:").trim()
                    infoMap["meterNo"] = parts.getOrNull(1)?.trim() ?: ""
                }
                line.contains("Customer Name:") -> {
                    val parts = line.split("Tariff:")
                    infoMap["customerName"] = parts[0].substringAfter("Customer Name:").trim()
                    infoMap["tariff"] = parts.getOrNull(1)?.trim() ?: ""
                }
                line.contains("Type:") && line.contains("OMF:") -> {
                    val parts = line.split("OMF:")
                    infoMap["type"] = parts[0].substringAfter("Type:").trim()
                    infoMap["omf"] = parts.getOrNull(1)?.trim() ?: ""
                }
                line.contains("Address:") -> {
                    infoMap["address"] = line.substringAfter("Address:").trim()
                }
            }
        }

        return CustomerInfo(
            nocs = infoMap["nocs"] ?: "",
            sanctionLoad = infoMap["sanctionLoad"] ?: "",
            customerNo = infoMap["customerNo"] ?: "",
            meterNo = infoMap["meterNo"] ?: "",
            customerName = infoMap["customerName"] ?: "",
            tariff = infoMap["tariff"] ?: "",
            type = infoMap["type"] ?: "",
            omf = infoMap["omf"] ?: "",
            address = infoMap["address"] ?: ""
        )
    }

    private fun parsePaymentHistory(lines: List<String>): List<BillEntry> {
        val entries = mutableListOf<BillEntry>()
        val monthPattern = Regex("^(JAN|FEB|MAR|APR|MAY|JUN|JUL|AUG|SEP|OCT|NOV|DEC)-\\d{2}")

        for (line in lines) {
            if (monthPattern.find(line) != null) {
                try {
                    val parts = line.trim().split(Regex("\\s+"))
                    if (parts.size >= 9) {
                        entries.add(BillEntry(
                            billMonth = parts[0],
                            closingReading = parts[1],
                            consumption = parts[2],
                            monthlyBill = parts[3],
                            totalAdjusted = parts[4],
                            totalArear = parts[5],
                            totalBill = parts[6],
                            dueDate = parts[7],
                            paidAmount = parts[8],
                            payDate = parts.getOrNull(9) ?: ""
                        ))
                    }
                } catch (e: Exception) {
                    Log.w("PdfViewModel", "Failed to parse line: $line", e)
                }
            }
        }

        return entries
    }

    /**
     * Resets the state to Idle (without recycling bitmaps)
     * Bitmaps will be recycled in onCleared() to avoid crashes during navigation
     */
    fun resetState() {
        // Clean up file if in success state
        val currentState = _pdfState.value
        if (currentState is PdfState.Success) {
            // Delete the PDF file
            currentState.pdfFile.delete()
            // DON'T recycle bitmaps here - they might still be rendering during navigation
        }
        _pdfState.value = PdfState.Idle
    }

    /**
     * Clean up resources when ViewModel is cleared
     */
    override fun onCleared() {
        super.onCleared()
        // Clean up resources if in success state
        val currentState = _pdfState.value
        if (currentState is PdfState.Success) {
            // Recycle bitmaps to free memory immediately
            currentState.bitmaps.forEach { bitmap ->
                if (!bitmap.isRecycled) {
                    bitmap.recycle()
                }
            }
            // Delete the PDF file
            currentState.pdfFile.delete()
        }
    }
}

/**
 * Factory for creating PdfViewModel with BillRepository dependency
 */
class PdfViewModelFactory(
    private val billRepository: BillRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PdfViewModel::class.java)) {
            return PdfViewModel(billRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
