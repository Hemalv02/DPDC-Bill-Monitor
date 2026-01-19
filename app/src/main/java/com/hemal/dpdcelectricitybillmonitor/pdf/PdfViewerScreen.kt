package com.hemal.dpdcelectricitybillmonitor.pdf

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import java.util.Calendar

/**
 * Input screen for entering consumer number and loading the bill
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfViewerScreen(
    viewModel: PdfViewModel,
    shouldNavigate: Boolean,
    onNavigateToPdfDisplay: () -> Unit,
    onResetAllowNavigation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pdfState by viewModel.pdfState.collectAsState()

    var billType by remember { mutableStateOf("ebill") }
    var cnoInput by remember { mutableStateOf("") }
    var selectedYear by remember { mutableStateOf("") }
    var selectedMonth by remember { mutableStateOf("") }

    var yearExpanded by remember { mutableStateOf(false) }
    var monthExpanded by remember { mutableStateOf(false) }

    // Handle back button press - reset state and exit app
    BackHandler {
        if (pdfState is PdfState.Success) {
            // If we have a loaded PDF, reset state first
            viewModel.resetState()
        }
        (context as? android.app.Activity)?.finish()
    }

    // Generate year list (current year and previous years)
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val years = remember { (currentYear downTo currentYear - 5).map { it.toString() } }

    // Month list
    val months = remember {
        listOf(
            "01" to "January",
            "02" to "February",
            "03" to "March",
            "04" to "April",
            "05" to "May",
            "06" to "June",
            "07" to "July",
            "08" to "August",
            "09" to "September",
            "10" to "October",
            "11" to "November",
            "12" to "December"
        )
    }

    // Navigate to display screen when PDF is successfully loaded (only if allowed)
    LaunchedEffect(pdfState, shouldNavigate) {
        if (pdfState is PdfState.Success && shouldNavigate) {
            onNavigateToPdfDisplay()
        }
    }

    // Reset navigation flag when state changes to Idle or Error
    LaunchedEffect(pdfState) {
        if (pdfState is PdfState.Idle || pdfState is PdfState.Error) {
            onResetAllowNavigation()
        }
    }

    // Main content with Scaffold
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("DPDC Bill Viewer") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {

        // Bill Type Selection
        Text(
            text = "Bill Type",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            Modifier
                .fillMaxWidth()
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                Modifier
                    .weight(1f)
                    .selectable(
                        selected = (billType == "ebill"),
                        onClick = {
                            billType = "ebill"
                            selectedYear = ""
                            selectedMonth = ""
                        },
                        role = Role.RadioButton
                    )
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = (billType == "ebill"),
                    onClick = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "E-Bill",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Row(
                Modifier
                    .weight(1f)
                    .selectable(
                        selected = (billType == "current"),
                        onClick = { billType = "current" },
                        role = Role.RadioButton
                    )
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = (billType == "current"),
                    onClick = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Current Bill",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Consumer Number Input
        OutlinedTextField(
            value = cnoInput,
            onValueChange = { cnoInput = it },
            label = { Text("Consumer Number (CNO)") },
            modifier = Modifier.fillMaxWidth(),
            enabled = pdfState !is PdfState.Loading,
            singleLine = true
        )

        // Conditional Year and Month inputs for "current" type
        if (billType == "current") {
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Year Dropdown
                ExposedDropdownMenuBox(
                    expanded = yearExpanded,
                    onExpandedChange = { yearExpanded = !yearExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = selectedYear,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Year") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = yearExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        enabled = pdfState !is PdfState.Loading
                    )
                    ExposedDropdownMenu(
                        expanded = yearExpanded,
                        onDismissRequest = { yearExpanded = false }
                    ) {
                        years.forEach { year ->
                            DropdownMenuItem(
                                text = { Text(year) },
                                onClick = {
                                    selectedYear = year
                                    yearExpanded = false
                                }
                            )
                        }
                    }
                }

                // Month Dropdown
                ExposedDropdownMenuBox(
                    expanded = monthExpanded,
                    onExpandedChange = { monthExpanded = !monthExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = months.find { it.first == selectedMonth }?.second ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Month") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = monthExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        enabled = pdfState !is PdfState.Loading
                    )
                    ExposedDropdownMenu(
                        expanded = monthExpanded,
                        onDismissRequest = { monthExpanded = false }
                    ) {
                        months.forEach { (monthValue, monthName) ->
                            DropdownMenuItem(
                                text = { Text(monthName) },
                                onClick = {
                                    selectedMonth = monthValue
                                    monthExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    viewModel.loadPdf(
                        context = context,
                        type = billType,
                        cno = cnoInput,
                        year = if (billType == "current") selectedYear else null,
                        month = if (billType == "current") selectedMonth else null
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                enabled = pdfState !is PdfState.Loading && cnoInput.isNotBlank(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Load Bill")
            }

            if (pdfState is PdfState.Error) {
                Button(
                    onClick = {
                        viewModel.resetState()
                        cnoInput = ""
                        selectedYear = ""
                        selectedMonth = ""
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Reset")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // State-based content
        when (val state = pdfState) {
            is PdfState.Idle -> {
                IdleState()
            }
            is PdfState.Loading -> {
                LoadingState()
            }
            is PdfState.Error -> {
                ErrorState(message = state.message)
            }
            is PdfState.Success -> {
                // Will navigate automatically via LaunchedEffect
                LoadingState()
            }
        }
        }
    }
}

@Composable
private fun IdleState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Select bill type, enter your consumer number and click 'Load Bill'",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun LoadingState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 4.dp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Loading PDF...",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
private fun ErrorState(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "Error",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}
