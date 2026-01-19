package com.hemal.dpdcelectricitybillmonitor.pdf

/**
 * Data class representing customer information
 */
data class CustomerInfo(
    val nocs: String = "",
    val sanctionLoad: String = "",
    val customerNo: String = "",
    val meterNo: String = "",
    val customerName: String = "",
    val tariff: String = "",
    val type: String = "",
    val omf: String = "",
    val address: String = ""
)

/**
 * Data class representing a single bill entry
 */
data class BillEntry(
    val billMonth: String,
    val closingReading: String,
    val consumption: String,
    val monthlyBill: String,
    val totalAdjusted: String,
    val totalArear: String,
    val totalBill: String,
    val dueDate: String,
    val paidAmount: String,
    val payDate: String
)

/**
 * Data class representing complete bill data
 */
data class BillData(
    val customerInfo: CustomerInfo = CustomerInfo(),
    val paymentHistory: List<BillEntry> = emptyList()
)
