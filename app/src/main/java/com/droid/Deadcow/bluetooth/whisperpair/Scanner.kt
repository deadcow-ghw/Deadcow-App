package com.droid.Deadcow.bluetooth.whisperpair

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.os.ParcelUuid
import android.util.Log

class Scanner(
    private val bluetoothAdapter: BluetoothAdapter?,
    private val onDeviceFound: (FastPairDevice) -> Unit
) {
    companion object {
        private const val TAG = "WhisperPairScanner"
        private const val SCAN_TIMEOUT_MS = 15_000L
        val FAST_PAIR_SERVICE_UUID: ParcelUuid = ParcelUuid.fromString("0000fe2c-0000-1000-8000-00805f9b34fb")
    }

    private var isScanning = false
    private var scanAllDevices = false
    private val scanner get() = bluetoothAdapter?.bluetoothLeScanner
    private val timeoutHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private val timeoutRunnable = Runnable {
        if (isScanning) {
            Log.d(TAG, "Auto-stopping BLE scan after timeout ($SCAN_TIMEOUT_MS ms) to prevent battery drain")
            stopScanning()
        }
    }

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            processScanResult(result)
        }

        override fun onBatchScanResults(results: MutableList<ScanResult>) {
            results.forEach { processScanResult(it) }
        }

        override fun onScanFailed(errorCode: Int) {
            Log.e(TAG, "Scan failed with error code: $errorCode")
            isScanning = false
        }
    }

    /**
     * Extrait le nom le plus précis possible de l'appareil Bluetooth.
     * Priorité : nom du scan record > nom de l'appareil (device.name) > adresse MAC formatée.
     * Ceci évite d'afficher "Apple Inc." ou "Unknown" à la place du vrai nom (ex: Samsung Galaxy A41).
     */
    @SuppressLint("MissingPermission")
    private fun extractDeviceName(result: ScanResult): String {
        val device = result.device
        val scanRecord = result.scanRecord

        // 1. Nom diffusé dans le scan record (le plus fiable pour le nom d'affichage)
        val scanRecordName = scanRecord?.deviceName
        if (scanRecordName != null && scanRecordName.isNotBlank() && scanRecordName != "Unknown") {
            return scanRecordName.trim()
        }

        // 2. Nom de l'appareil Bluetooth (device.name)
        val deviceName = device.name
        if (deviceName != null && deviceName.isNotBlank() && deviceName != "Unknown" && deviceName != "Appareil inconnu") {
            return deviceName.trim()
        }

        // 3. Fallback : adresse MAC formatée pour identifier l'appareil de façon unique
        val address = device.address
        if (address != null && address.isNotBlank()) {
            return "Appareil ${address.takeLast(5).replace(":", "-")}"
        }

        return "Appareil BLE"
    }

    @SuppressLint("MissingPermission")
    private fun processScanResult(result: ScanResult) {
        val device = result.device
        val scanRecord = result.scanRecord ?: return

        val serviceData = scanRecord.getServiceData(FAST_PAIR_SERVICE_UUID)

        // Utilise la fonction robuste d'extraction du nom
        val advertisedName = extractDeviceName(result)

        if (serviceData != null) {
            val fastPairDevice = parseFastPairAdvertisement(
                name = advertisedName,
                address = device.address,
                data = serviceData,
                rssi = result.rssi,
                isFastPair = true
            )
            onDeviceFound(fastPairDevice)
        } else if (scanAllDevices) {
            val genericDevice = FastPairDevice(
                name = advertisedName,
                address = device.address,
                isPairingMode = false,
                hasAccountKeyFilter = false,
                modelId = null,
                rssi = result.rssi,
                lastSeen = System.currentTimeMillis(),
                isFastPair = false
            )
            onDeviceFound(genericDevice)
        }
    }

    private fun parseFastPairAdvertisement(
        name: String?,
        address: String,
        data: ByteArray,
        rssi: Int,
        isFastPair: Boolean = true
    ): FastPairDevice {
        var modelId: String? = null
        var isPairingMode = false
        var hasAccountKeyFilter = false

        if (data.isNotEmpty()) {
            val firstByte = data[0].toInt() and 0xFF

            if (data.size == 3 && (firstByte and 0x80) == 0) {
                modelId = data.joinToString("") { "%02X".format(it) }
                isPairingMode = true
                Log.d(TAG, "Device in PAIRING MODE: $address, Model ID: $modelId")
            } else if ((firstByte and 0x60) != 0) {
                hasAccountKeyFilter = true
                isPairingMode = false
                Log.d(TAG, "Device in IDLE mode (has account key filter): $address")
            } else if (data.size > 3) {
                if ((firstByte and 0x80) == 0) {
                    modelId = data.take(3).joinToString("") { "%02X".format(it) }
                }
                Log.d(TAG, "Device with extended data: $address, size=${data.size}")
            }
        }

        return FastPairDevice(
            name = name,
            address = address,
            isPairingMode = isPairingMode,
            hasAccountKeyFilter = hasAccountKeyFilter,
            modelId = modelId,
            rssi = rssi,
            lastSeen = System.currentTimeMillis(),
            isFastPair = isFastPair
        )
    }

    fun setScanAllDevices(scanAll: Boolean) {
        scanAllDevices = scanAll
    }

    @SuppressLint("MissingPermission")
    fun startScanning(scanAll: Boolean = false): Boolean {
        if (scanner == null) {
            Log.e(TAG, "BluetoothLeScanner is null - Bluetooth may be disabled")
            return false
        }

        if (isScanning) {
            if (scanAllDevices == scanAll) {
                Log.d(TAG, "Already scanning with same filter")
                return true
            }
            Log.d(TAG, "Restarting scan with new filter (scanAll=$scanAll)")
            stopScanning()
        }

        scanAllDevices = scanAll

        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .setReportDelay(0)
            .build()

        return try {
            val activeScanner = scanner ?: return false
            if (scanAll) {
                activeScanner.startScan(null, settings, scanCallback)
                Log.d(TAG, "Scanning ALL BLE devices")
            } else {
                val filter = ScanFilter.Builder()
                    .setServiceData(FAST_PAIR_SERVICE_UUID, byteArrayOf())
                    .build()
                activeScanner.startScan(listOf(filter), settings, scanCallback)
                Log.d(TAG, "Scanning Fast Pair devices only")
            }
            isScanning = true
            timeoutHandler.removeCallbacks(timeoutRunnable)
            timeoutHandler.postDelayed(timeoutRunnable, SCAN_TIMEOUT_MS)
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start scan", e)
            false
        }
    }

    @SuppressLint("MissingPermission")
    fun stopScanning() {
        timeoutHandler.removeCallbacks(timeoutRunnable)
        val activeScanner = scanner
        if (!isScanning || activeScanner == null) {
            isScanning = false
            return
        }

        try {
            activeScanner.stopScan(scanCallback)
            isScanning = false
            Log.d(TAG, "Scanning stopped")
        } catch (e: Exception) {
            isScanning = false
            Log.e(TAG, "Failed to stop scan", e)
        }
    }

    fun isCurrentlyScanning(): Boolean = isScanning
}
