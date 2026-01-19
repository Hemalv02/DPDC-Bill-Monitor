package com.hemal.dpdcelectricitybillmonitor

import com.hemal.dpdcelectricitybillmonitor.data.AppContainer
import com.hemal.dpdcelectricitybillmonitor.data.DefaultAppContainer
import android.app.Application
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader

class BillApplication : Application() {
    /** AppContainer instance used by the rest of classes to obtain dependencies */
    lateinit var container: AppContainer
    override fun onCreate() {
        super.onCreate()
        // Initialize PDFBox
        PDFBoxResourceLoader.init(applicationContext)
        container = DefaultAppContainer()
    }
}