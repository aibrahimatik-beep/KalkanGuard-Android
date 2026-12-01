package com.kalkanguard.app
import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor
class KalkanVpnService : VpnService() {
    private var vpnInterface: ParcelFileDescriptor? = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (vpnInterface == null) {
            vpnInterface = Builder().setSession("KalkanGuard").addAddress("10.0.0.2", 32).addDnsServer("94.140.14.14").establish()
        }
        return START_STICKY
    }
    override fun onDestroy() { vpnInterface?.close(); super.onDestroy() }
}
