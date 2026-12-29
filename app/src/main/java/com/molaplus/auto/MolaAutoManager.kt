package com.molaplus.auto

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.car.app.connection.CarConnection
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer

class MolaAutoManager(private val context: Context) {
    private val carConnection = CarConnection(context.applicationContext)
    private var observer: Observer<Int>? = null

    fun observeConnection(
        lifecycleOwner: LifecycleOwner,
        onStateChanged: (isConnected: Boolean, statusLabel: String) -> Unit
    ) {
        val obs = Observer<Int> { connectionState ->
            when (connectionState) {
                CarConnection.CONNECTION_TYPE_PROJECTION ->
                    onStateChanged(true, "Android Auto bağlı")
                CarConnection.CONNECTION_TYPE_NATIVE ->
                    onStateChanged(true, "Araç multimedya ekranı")
                else ->
                    onStateChanged(false, "Telefon modu")
            }
        }
        observer = obs
        carConnection.type.observe(lifecycleOwner, obs)
    }

    fun stopObserving() {
        observer?.let { carConnection.type.removeObserver(it) }
        observer = null
    }

    fun openAndroidAutoSettings() {
        val intent = context.packageManager.getLaunchIntentForPackage("com.google.android.projection.gearhead")
            ?: Intent(android.provider.Settings.ACTION_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun openUnknownSourcesGuide() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://support.google.com/androidauto"))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }
}
