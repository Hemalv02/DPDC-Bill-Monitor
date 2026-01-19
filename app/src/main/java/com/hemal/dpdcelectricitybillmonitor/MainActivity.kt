package com.hemal.dpdcelectricitybillmonitor

import com.hemal.dpdcelectricitybillmonitor.navigation.Screen
import com.hemal.dpdcelectricitybillmonitor.pdf.PdfDisplayScreen
import com.hemal.dpdcelectricitybillmonitor.pdf.PdfViewerScreen
import com.hemal.dpdcelectricitybillmonitor.pdf.PdfViewModel
import com.hemal.dpdcelectricitybillmonitor.pdf.PdfViewModelFactory
import com.hemal.dpdcelectricitybillmonitor.ui.theme.DPDCElectricityBillMonitorTheme
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Get the repository from the application container
        val billRepository = (application as BillApplication).container.billRepository

        setContent {
            DPDCElectricityBillMonitorTheme {
                val navController = rememberNavController()

                // Create a shared ViewModel instance for both screens
                val sharedViewModel: PdfViewModel = viewModel(
                    factory = PdfViewModelFactory(billRepository)
                )

                // Track if we should allow auto-navigation
                var allowAutoNavigation by remember { mutableStateOf(true) }

                    NavHost(
                        navController = navController,
                        startDestination = Screen.Input.route,
                    ) {
                        composable(Screen.Input.route) {
                            PdfViewerScreen(
                                viewModel = sharedViewModel,
                                shouldNavigate = allowAutoNavigation,
                                onNavigateToPdfDisplay = {
                                    allowAutoNavigation = false
                                    navController.navigate(Screen.PdfDisplay.route) {
                                        // Don't create multiple instances
                                        launchSingleTop = true
                                    }
                                },
                                onResetAllowNavigation = {
                                    allowAutoNavigation = true
                                }
                            )
                        }
                        composable(Screen.PdfDisplay.route) {
                            PdfDisplayScreen(
                                viewModel = sharedViewModel,
                                onNavigateBack = {
                                    // Pop back and reset state after delay
                                    navController.popBackStack()
                                    sharedViewModel.resetState()
                                    allowAutoNavigation = true
                                }
                            )
                        }
                }
            }
        }
    }
}
