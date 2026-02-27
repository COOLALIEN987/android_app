package com.magicbump.core

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.bluetooth.le.BluetoothLeAdvertiser
import android.content.Context
import android.net.wifi.p2p.WifiP2pConfig
import android.net.wifi.p2p.WifiP2pManager

class PeerDiscoveryManager(context: Context) {

    private val wifiP2pManager = context.getSystemService(Context.WIFI_P2P_SERVICE) as WifiP2pManager
    private val channel = wifiP2pManager.initialize(context, context.mainLooper, null)

    private val advertiser: BluetoothLeAdvertiser? = BluetoothAdapter.getDefaultAdapter()?.bluetoothLeAdvertiser

    @SuppressLint("MissingPermission")
    fun advertiseIdentity(identity: SessionIdentity) {
        val data = AdvertiseData.Builder()
            .addServiceUuid(android.os.ParcelUuid(java.util.UUID.nameUUIDFromBytes(identity.sessionId.toByteArray())))
            .setIncludeDeviceName(true)
            .build()

        advertiser?.startAdvertising(
            AdvertiseSettings.Builder()
                .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_POWER)
                .setConnectable(false)
                .build(),
            data,
            object : AdvertiseCallback() {}
        )
    }

    @SuppressLint("MissingPermission")
    fun connectWifiDirect(onConnected: () -> Unit, onFailed: () -> Unit) {
        wifiP2pManager.discoverPeers(channel, object : WifiP2pManager.ActionListener {
            override fun onSuccess() {
                val config = WifiP2pConfig.Builder()
                    .setNetworkName("DIRECT-MagicBump")
                    .setPassphrase("magicbump-temp")
                    .build()
                wifiP2pManager.createGroup(channel, object : WifiP2pManager.ActionListener {
                    override fun onSuccess() = onConnected()
                    override fun onFailure(reason: Int) = onFailed()
                })
            }

            override fun onFailure(reason: Int) = onFailed()
        })
    }
}
