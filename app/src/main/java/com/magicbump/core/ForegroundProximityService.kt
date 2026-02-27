package com.magicbump.core

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.magicbump.MainActivity
import com.magicbump.R
import com.magicbump.TransferActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ForegroundProximityService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var detector: SensorFusionDetector
    private lateinit var ultrasonic: UltrasonicHandshakeManager
    private lateinit var peerDiscovery: PeerDiscoveryManager

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())

        ultrasonic = UltrasonicHandshakeManager()
        peerDiscovery = PeerDiscoveryManager(this)
        detector = SensorFusionDetector(this) { event ->
            handleBumpEvent(event)
        }
        detector.start(highRate = false)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    private fun handleBumpEvent(event: BumpEvent) {
        serviceScope.launch {
            detector.stop()
            detector.start(highRate = true)
            val (result, identity) = ultrasonic.confirmProximityAndExchangeIdentity(android.os.Build.MODEL)
            if (result == HandshakeResult.CONFIRMED && identity != null) {
                peerDiscovery.advertiseIdentity(identity)
                peerDiscovery.connectWifiDirect(
                    onConnected = { launchTransferUi(identity.deviceName) },
                    onFailed = { detector.start(highRate = false) }
                )
            } else {
                detector.start(highRate = false)
            }
        }
    }

    private fun launchTransferUi(peerName: String) {
        val launchIntent = Intent(this, TransferActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra("peerName", peerName)
        }
        startActivity(launchIntent)
    }

    private fun buildNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            42,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.notification_channel_name))
            .setContentText(getString(R.string.notification_text))
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        )
        manager.createNotificationChannel(channel)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "nearby_touch_detection"
        private const val NOTIFICATION_ID = 1001
    }
}
