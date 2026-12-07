package com.example.ucp2pam_0188

import android.app.Application
import com.example.ucp2pam_0188.di.AppContainer

class TernakApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
