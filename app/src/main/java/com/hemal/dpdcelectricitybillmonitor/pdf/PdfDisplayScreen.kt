package com.hemal.dpdcelectricitybillmonitor.pdf

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfDisplayScreen(
    viewModel: PdfViewModel,
    onNavigateBack: () -> Unit
) {
    val pdfState by viewModel.pdfState.collectAsState()
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedTab by remember { mutableStateOf(0) }

    BackHandler { onNavigateBack() }

    // Zoom view
    if (selectedBitmap != null) {
        ZoomableImageView(
            bitmap = selectedBitmap,
            onClose = { selectedBitmap = null }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bill PDF") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (val state = pdfState) {
                is PdfState.Success -> {
                    // Show tabs only for e-bills
                    if (state.billType == "ebill") {
                        // Tabs for e-bills
                        TabRow(selectedTabIndex = selectedTab) {
                            Tab(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                text = { Text("PDF View") },
                                icon = { Icon(Icons.Default.Info, "PDF") }
                            )
                            Tab(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                text = { Text("Table View") },
                                icon = { Icon(Icons.Default.List, "Table") },
                                enabled = state.billData != null
                            )
                        }

                        // Content based on selected tab
                        when (selectedTab) {
                            0 -> PdfContent(
                                bitmaps = state.bitmaps,
                                onPageClick = { selectedBitmap = it }
                            )
                            1 -> {
                                state.billData?.let { billData ->
                                    BillTableView(billData = billData)
                                } ?: Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Parsing bill data...")
                                }
                            }
                        }
                    } else {
                        // Show only PDF view for current bills
                        PdfContent(
                            bitmaps = state.bitmaps,
                            onPageClick = { selectedBitmap = it }
                        )
                    }
                }
                else -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No PDF loaded",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PdfContent(
    bitmaps: List<Bitmap>,
    onPageClick: (Bitmap) -> Unit
) {
    val listState = rememberLazyListState()

    if (bitmaps.size == 1) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            PdfPageImage(
                bitmap = bitmaps[0],
                onClick = onPageClick
            )
        }
    } else {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(bitmaps.size) { index ->
                PdfPageImage(
                    bitmap = bitmaps[index],
                    onClick = onPageClick
                )
            }
        }
    }
}

@Composable
private fun PdfPageImage(
    bitmap: Bitmap,
    onClick: (Bitmap) -> Unit
) {
    Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = "PDF Page",
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(bitmap) }
    )
}
