package com.droid.Deadcow.scooter

import java.util.UUID

object ScooterProtocol {

    // ── Services & caractéristiques BLE universels (UART / Nordic) ──
    val SERVICE_UUID: UUID = UUID.fromString("6e400001-b5a3-f393-e0a9-e50e24dcca9e")
    val WRITE_UUID: UUID = UUID.fromString("6e400002-b5a3-f393-e0a9-e50e24dcca9e")
    val NOTIFY_UUID: UUID = UUID.fromString("6e400003-b5a3-f393-e0a9-e50e24dcca9e")

    // ── Identifiants constructeurs ──
    const val NINEBOT_MANUFACTURER_ID = 0x424E
    const val XIAOMI_MANUFACTURER_ID = 0x006C

    // ── Protocoles supportés ──
    enum class Protocol {
        XIAOMI_M365_PRO,   // Xiaomi M365 / Pro / 1S / Essential
        NINEBOT_MAX_G30,   // Ninebot Max G30 / G30P / G30LP
        SEGWAY_NAINBOT,    // Segway Ninebot série E / F
        GENERIC_UART,      // UART générique 0x55 0xAA
        UNKNOWN
    }

    // ── État du véhicule ──
    var detectedProtocol: Protocol = Protocol.UNKNOWN

    // ── Commandes directes Ninebot / Xiaomi UART (0x55 0xAA) ──
    val COMMAND_LOCK = byteArrayOf(0x55, 0xAA.toByte(), 0x03, 0x20, 0x01, 0x71, 0x01, 0x69.toByte(), 0xFF.toByte())
    val COMMAND_UNLOCK = byteArrayOf(0x55, 0xAA.toByte(), 0x03, 0x20, 0x01, 0x71, 0x00, 0x6A.toByte(), 0xFF.toByte())
    val COMMAND_BEEP = byteArrayOf(0x55, 0xAA.toByte(), 0x03, 0x20, 0x01, 0x72, 0x01, 0x68.toByte(), 0xFF.toByte())
    val COMMAND_LIGHTS_TOGGLE = byteArrayOf(0x55, 0xAA.toByte(), 0x03, 0x20, 0x01, 0x7D, 0x02, 0x5C.toByte(), 0xFF.toByte())
    val COMMAND_QUERY_STATUS = byteArrayOf(0x55, 0xAA.toByte(), 0x01, 0x20, 0x01, 0x1A, 0xC3.toByte(), 0xFF.toByte())
    val COMMAND_QUERY_BATTERY = byteArrayOf(0x55, 0xAA.toByte(), 0x01, 0x20, 0x01, 0x1B, 0xC2.toByte(), 0xFF.toByte())
    val COMMAND_QUERY_SPEED = byteArrayOf(0x55, 0xAA.toByte(), 0x01, 0x20, 0x01, 0x1C, 0xC1.toByte(), 0xFF.toByte())

    // ── Vitesse prédéfinies ──
    val COMMAND_SPEED_15 = buildSpeedCommand(15)   // Éco
    val COMMAND_SPEED_25 = buildSpeedCommand(25)   // Standard
    val COMMAND_SPEED_30 = buildSpeedCommand(30)   // Sport
    val COMMAND_SPEED_45 = buildSpeedCommand(45)   // Boost
    val COMMAND_SPEED_60 = buildSpeedCommand(60)   // Hyper
    val COMMAND_SPEED_100 = buildSpeedCommand(100) // Débridage max

    // ── Firmware Tuning Payloads ──
    val PAYLOAD_MAX_2G = byteArrayOf(0x55, 0xAB.toByte(), 0x4D, 0x41, 0x58, 0x32, 0x53, 0x63, 0x6F, 0x6F, 0x74, 0x65, 0x72, 0x5F, 0x31)
    val PAYLOAD_F2 = byteArrayOf(0x55, 0xAB.toByte(), 0x46, 0x32, 0x53, 0x63, 0x6F, 0x6F, 0x74, 0x65, 0x72, 0x5F, 0x31)
    val PAYLOAD_GEN_1 = byteArrayOf(0x5A, 0xA5.toByte(), 0x00, 0x4B, 0x48, 0x94.toByte(), 0xE3.toByte(), 0x3A, 0x91.toByte(), 0xE0.toByte(), 0x32, 0x7E, 0xC2.toByte())
    val PAYLOAD_GEN_2 = byteArrayOf(0x5A, 0xA5.toByte(), 0x00, 0x4B, 0x48, 0x94.toByte(), 0xE3.toByte(), 0x3A, 0x91.toByte(), 0xE0.toByte(), 0x43, 0x3E, 0xC2.toByte())
    val PAYLOAD_GEN_3 = byteArrayOf(0x5A, 0xA5.toByte(), 0x00, 0x4B, 0x48, 0x94.toByte(), 0xE3.toByte(), 0x3A, 0x91.toByte(), 0xE0.toByte(), 0x42, 0x7E, 0xC4.toByte())

    // ── Commandes spécifiques protocoles ──
    // Xiaomi M365 : désactivation limitation de vitesse (CRC inclus)
    val PAYLOAD_XIAOMI_UNLOCK_20KM = byteArrayOf(0xA5.toByte(), 0x5A.toByte(), 0x04.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xA9.toByte())
    val PAYLOAD_XIAOMI_UNLOCK_25KM = byteArrayOf(0xA5.toByte(), 0x5A.toByte(), 0x05.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xAA.toByte())
    val PAYLOAD_XIAOMI_UNLOCK_30KM = byteArrayOf(0xA5.toByte(), 0x5A.toByte(), 0x06.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xAB.toByte())
    val PAYLOAD_XIAOMI_CRUISE_ON = byteArrayOf(0xA5.toByte(), 0x5A.toByte(), 0x02.toByte(), 0x01.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xA8.toByte())
    val PAYLOAD_XIAOMI_CRUISE_OFF = byteArrayOf(0xA5.toByte(), 0x5A.toByte(), 0x02.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xA7.toByte())

    // Ninebot G30 : débridage via manufacturer data
    val PAYLOAD_NINEBOT_DEBRIDGE = byteArrayOf(0x55, 0xAA.toByte(), 0x07, 0x20, 0x01, 0x7E, 0x00, 0x00, 0x00, 0x41.toByte(), 0xFF.toByte())
    val PAYLOAD_NINEBOT_SPEED_40 = byteArrayOf(0x55, 0xAA.toByte(), 0x04, 0x20, 0x01, 0x7C, 0x28, 0x00, 0x36.toByte(), 0xFF.toByte())

    // ── Construction commande de vitesse générique ──
    fun buildSpeedCommand(speedKmh: Int): ByteArray {
        val clamped = speedKmh.coerceIn(10, 100)
        val len = 0x04
        val target = 0x20
        val source = 0x01
        val cmd = 0x7C
        val spLow = clamped and 0xFF
        val spHigh = (clamped shr 8) and 0xFF
        val sum = len + target + source + cmd + spLow + spHigh
        val checksum = (0xFFFF - sum) and 0xFFFF
        val csLow = checksum and 0xFF
        val csHigh = (checksum shr 8) and 0xFF
        return byteArrayOf(
            0x55,
            0xAA.toByte(),
            len.toByte(),
            target.toByte(),
            source.toByte(),
            cmd.toByte(),
            spLow.toByte(),
            spHigh.toByte(),
            csLow.toByte(),
            csHigh.toByte()
        )
    }

    // ── Détection automatique du protocole à partir d'un résultat de scan ──
    fun detectProtocol(name: String?, manufacturerId: Int?, serviceUuids: List<UUID>?): Protocol {
        val lc = (name ?: "").lowercase()
        when {
            lc.contains("xiaomi") || lc.contains("mijia") || lc.contains("m365") ||
                lc.contains("1s") || lc.contains("essential") || lc.contains("pro") ->
                detectedProtocol = Protocol.XIAOMI_M365_PRO
            lc.contains("ninebot") || lc.contains("max") || lc.contains("g30") ||
                lc.contains("segway") || manufacturerId == NINEBOT_MANUFACTURER_ID ->
                detectedProtocol = Protocol.NINEBOT_MAX_G30
            manufacturerId == XIAOMI_MANUFACTURER_ID -> detectedProtocol = Protocol.XIAOMI_M365_PRO
            else -> detectedProtocol = Protocol.GENERIC_UART
        }
        return detectedProtocol
    }

    // ── Sélection du payload de vitesse optimal selon le protocole ──
    fun speedPayload(speedKmh: Int, protocol: Protocol): ByteArray {
        return when (protocol) {
            Protocol.XIAOMI_M365_PRO -> when {
                speedKmh <= 20 -> PAYLOAD_XIAOMI_UNLOCK_20KM
                speedKmh <= 25 -> PAYLOAD_XIAOMI_UNLOCK_25KM
                else -> PAYLOAD_XIAOMI_UNLOCK_30KM
            }
            Protocol.NINEBOT_MAX_G30 -> when {
                speedKmh <= 40 -> PAYLOAD_NINEBOT_SPEED_40
                else -> buildSpeedCommand(speedKmh)
            }
            else -> buildSpeedCommand(speedKmh)
        }
    }
}
