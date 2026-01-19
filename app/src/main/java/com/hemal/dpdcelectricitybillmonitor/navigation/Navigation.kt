package com.hemal.dpdcelectricitybillmonitor.navigation

/**
 * Navigation routes for the app
 */
sealed class Screen(val route: String) {
    data object Input : Screen("input")
    data object PdfDisplay : Screen("pdf_display")
}
