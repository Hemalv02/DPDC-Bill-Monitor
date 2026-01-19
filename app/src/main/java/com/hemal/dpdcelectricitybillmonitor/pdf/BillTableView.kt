package com.hemal.dpdcelectricitybillmonitor.pdf

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BillTableView(billData: BillData, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Customer Information Section
        CustomerInfoSection(billData.customerInfo)

        // Payment History Section
        PaymentHistorySection(billData.paymentHistory)
    }
}

@Composable
private fun CustomerInfoSection(customerInfo: CustomerInfo) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Customer Information",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        HorizontalDivider()

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoRow("NOCS", customerInfo.nocs)
            InfoRow("Sanction Load", customerInfo.sanctionLoad)
            InfoRow("Customer No", customerInfo.customerNo)
            InfoRow("Meter No", customerInfo.meterNo)
            InfoRow("Customer Name", customerInfo.customerName)
            InfoRow("Tariff", customerInfo.tariff)
            InfoRow("Type", customerInfo.type)
            InfoRow("OMF", customerInfo.omf)
            InfoRow("Address", customerInfo.address)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1.5f)
        )
    }
}

@Composable
private fun PaymentHistorySection(paymentHistory: List<BillEntry>) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Payment History",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        HorizontalDivider()

        // Horizontally scrollable table
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            // Table Header
            Row(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(vertical = 12.dp, horizontal = 8.dp)
            ) {
                HeaderCell("Month", 90.dp)
                HeaderCell("Reading", 75.dp)
                HeaderCell("Cons.", 70.dp)
                HeaderCell("Bill", 75.dp)
                HeaderCell("Adj.", 70.dp)
                HeaderCell("Arear", 70.dp)
                HeaderCell("Total", 75.dp)
                HeaderCell("Due Date", 95.dp)
                HeaderCell("Paid", 75.dp)
                HeaderCell("Pay Date", 95.dp)
            }

            HorizontalDivider()

            // Table Rows
            paymentHistory.forEachIndexed { index, entry ->
                Row(
                    modifier = Modifier
                        .background(
                            if (index % 2 == 0) MaterialTheme.colorScheme.surface
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        )
                        .padding(vertical = 10.dp, horizontal = 8.dp)
                ) {
                    DataCell(entry.billMonth, 90.dp, fontWeight = FontWeight.SemiBold)
                    DataCell(entry.closingReading, 75.dp)
                    DataCell(entry.consumption, 70.dp)
                    DataCell(entry.monthlyBill, 75.dp)
                    DataCell(entry.totalAdjusted, 70.dp)
                    DataCell(entry.totalArear, 70.dp)
                    DataCell(entry.totalBill, 75.dp, fontWeight = FontWeight.Medium)
                    DataCell(entry.dueDate, 95.dp)
                    DataCell(
                        entry.paidAmount,
                        75.dp,
                        color = if (entry.paidAmount != "0") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                    DataCell(entry.payDate, 95.dp)
                }

                if (index < paymentHistory.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            }
        }
    }
}

@Composable
private fun HeaderCell(text: String, width: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier
            .width(width)
            .padding(horizontal = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DataCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    fontWeight: FontWeight = FontWeight.Normal,
    color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Box(
        modifier = Modifier
            .width(width)
            .padding(horizontal = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = fontWeight,
            fontSize = 13.sp,
            color = color
        )
    }
}
