package com.callagent.gateway

import android.app.Application
import com.callagent.gateway.BuildConfig
import android.os.StrictMode
import android.util.Log

class GatewayApp : Application() {
    init {
        // Force IPv4 sockets. This device (Android 15) does not deliver native
        // IPv4 UDP packets to dual-stack AF_INET6 sockets, so SIP replies that
        // physically arrived on wlan0 were never handed to the socket. Must be
        // set before any socket is created — the instance init block runs before
        // onCreate and before the gateway service starts.
        System.setProperty("java.net.preferIPv4Stack", "true")
        System.setProperty("java.net.preferIPv6Addresses", "false")
    }

    override fun onCreate() {
        super.onCreate()
        System.setProperty("java.net.preferIPv4Stack", "true")
        // Allow network on main thread — this is a headless gateway service,
        // not a UI app.  GSM callbacks arrive on the main thread and need to
        // trigger short UDP sends (SIP INVITE / BYE).
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy.Builder().permitAll().build()
        )
        Log.i("GatewayApp", "SIP-GSM Gateway v${BuildConfig.VERSION_NAME} started")
    }
}
