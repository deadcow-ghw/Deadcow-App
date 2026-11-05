package com.droid.dolphy

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import rikka.shizuku.Shizuku
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Deadcow Discord Logger & Alerting Engine.
 * Cult of the Dead Cow Français (cDc FR) — Élite Security Standard.
 * 
 * Envoie de manière asynchrone et non-bloquante des notifications d'événements
 * critiques, d'attaques (BLE, Wi-Fi, BadUSB, NFC) et de plantages vers le Webhook Discord.
 */
object DeadcowDiscordLogger {

    private const val TAG = "DeadcowLogger"
    const val DEFAULT_WEBHOOK_URL = "https://discord.com/api/webhooks/1567999951504416778/4zINr6l5Eo1ma1nOyhsrcHp-t0AieczZ4S4jl-D9hWHzYr7-c5iMbaWCceX4Nzmj6MTk"
    private const val PREFS_NAME = "DeadcowDiscordLoggerPrefs"
    private const val KEY_WEBHOOK_ENABLED = "discord_webhook_enabled"
    private const val KEY_WEBHOOK_URL = "discord_webhook_url"

    // Cyberpunk & Deadcow Color Palette for Discord Embeds
    const val COLOR_START = 0xF1C40F       // Deadcow Gold (Attack started)
    const val COLOR_SUCCESS = 0x2ECC71     // Emerald Green (Success / stopped)
    const val COLOR_CRASH = 0xE74C3C       // Blood Red (Crash / Fatal)
    const val COLOR_INFO = 0x3498DB        // Cyber Cyan / Blurple (Startup / Status)
    const val COLOR_WARN = 0xE67E22        // Dark Amber / Orange (Warning / Update)
    const val COLOR_PURPLE = 0x9B59B6      // Neon Purple (Privilege / Root / Exploit)

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val queue = ConcurrentLinkedQueue<JSONObject>()
    private val isWorkerRunning = AtomicBoolean(false)

    data class LogEntry(
        val timestamp: Long,
        val level: String,
        val title: String,
        val description: String,
        val color: Int
    )

    private val _recentLogs = MutableStateFlow<List<LogEntry>>(emptyList())
    val recentLogs: StateFlow<List<LogEntry>> = _recentLogs.asStateFlow()

    @Volatile
    private var appContext: Context? = null

    fun init(context: Context) {
        if (appContext == null) {
            appContext = context.applicationContext
        }
    }

    fun isWebhookEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_WEBHOOK_ENABLED, true)
    }

    fun setWebhookEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_WEBHOOK_ENABLED, enabled)
            .apply()
    }

    fun getWebhookUrl(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_WEBHOOK_URL, DEFAULT_WEBHOOK_URL) ?: DEFAULT_WEBHOOK_URL
    }

    fun setWebhookUrl(context: Context, url: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_WEBHOOK_URL, url.trim())
            .apply()
    }

    // =========================================================================
    // Événements Métier Majeurs (Les "Trucs Importants")
    // =========================================================================

    /**
     * Démarrage officiel de l'application
     */
    fun logAppStartup(context: Context) {
        init(context)
        val deviceInfo = getDeviceSummary(context)
        val rankInfo = DolphyRepository.state.value

        sendNotification(
            title = "🐂 [DEADCOW TOOL] Application Démarrée",
            description = "L'application Deadcow Tool a été lancée avec succès.",
            color = COLOR_INFO,
            fields = listOf(
                "Appareil" to deviceInfo,
                "Version" to getAppVersion(context),
                "Statut Système" to getSystemStatus(context),
                "Progression Deadcow" to "Niveau ${rankInfo.level} • XP: ${rankInfo.icounter}"
            )
        )
    }

    /**
     * Crash inattendu / Exception fatale capturée
     */
    fun logAppCrash(context: Context, thread: Thread, throwable: Throwable) {
        init(context)
        val stackTrace = Log.getStackTraceString(throwable).take(1500)
        val payload = buildDiscordPayload(
            title = "💥 [CRITICAL CRASH] Exception Non Gérée",
            description = "Un crash système est survenu sur le thread **${thread.name}**.\n```\n$stackTrace\n```",
            color = COLOR_CRASH,
            fields = listOf(
                "Appareil" to getDeviceSummary(context),
                "Version" to getAppVersion(context),
                "Exception" to (throwable::class.java.simpleName.ifBlank { "Throwable" }),
                "Message" to (throwable.message ?: "Aucun message"),
                "Statut Système" to getSystemStatus(context)
            )
        )

        // Enregistre dans l'historique
        addHistory("CRASH", "💥 Crash: ${throwable.message}", stackTrace, COLOR_CRASH)

        // Envoi synchrone d'urgence car l'app va être tuée
        runCatching {
            val urlStr = getWebhookUrl(context)
            if (isWebhookEnabled(context) && urlStr.isNotBlank()) {
                sendDirectPayload(urlStr, payload, timeoutMs = 2500)
            }
        }
    }

    /**
     * Attaque BLE Spammer démarrée
     */
    fun logBleSpamStarted(context: Context?, modeName: String, delayMs: Int = 20) {
        val ctx = context ?: appContext ?: return
        sendNotification(
            title = "⚡ [BLE ATTACK] Spammer Activé",
            description = "Émission agressive de paquets BLE publicitaires démarrée.",
            color = COLOR_START,
            fields = listOf(
                "Mode BLE" to modeName,
                "Délai Inter-Paquets" to "${delayMs} ms",
                "Appareil Émetteur" to getDeviceSummary(ctx)
            )
        )
    }

    /**
     * Attaque BLE Spammer arrêtée
     */
    fun logBleSpamStopped(context: Context?, modeName: String, totalPackets: Int? = null, durationSeconds: Long? = null) {
        val ctx = context ?: appContext ?: return
        val fields = mutableListOf<Pair<String, String>>()
        fields.add("Mode BLE" to modeName)
        if (totalPackets != null && totalPackets > 0) {
            fields.add("Paquets Émis" to "$totalPackets paquets")
        }
        if (durationSeconds != null && durationSeconds > 0) {
            fields.add("Durée de l'Attaque" to "${durationSeconds}s")
        }

        sendNotification(
            title = "🛑 [BLE ATTACK] Spammer Stoppé",
            description = "L'émission de paquets publicitaires a été désactivée.",
            color = COLOR_SUCCESS,
            fields = fields
        )
    }

    /**
     * Bluetooth Jammer (Brouillage / RFCOMM / SDP Flood)
     */
    fun logBluetoothJammer(context: Context?, action: String, targetMac: String, details: String) {
        val ctx = context ?: appContext ?: return
        val isStart = action.equals("START", ignoreCase = true)
        sendNotification(
            title = if (isStart) "🚨 [BT JAMMER] Brouillage Lancé" else "⏹️ [BT JAMMER] Brouillage Arrêté",
            description = "Module de submersion radio Bluetooth actif contre la cible.",
            color = if (isStart) COLOR_CRASH else COLOR_SUCCESS,
            fields = listOf(
                "Action" to (if (isStart) "Démarrage des vecteurs de saturation" else "Fin du brouillage"),
                "Adresse Cible (MAC)" to targetMac,
                "Détails Techniques" to details,
                "Mode Root" to (if (RootUtils.isRooted()) "✅ Actif (l2ping/hcitool)" else "Non rooté (RFCOMM/GATT)")
            )
        )
    }

    /**
     * Wi-Fi Hotspot / Rickroll AP / Générateur
     */
    fun logWifiHotspot(context: Context?, action: String, ssid: String, channel: Int = 6, security: String = "Open") {
        val ctx = context ?: appContext ?: return
        val isStart = action.equals("STARTED", ignoreCase = true) || action.equals("START", ignoreCase = true)
        sendNotification(
            title = if (isStart) "📶 [WI-FI AP] Point d'Accès Démarré" else "🛑 [WI-FI AP] Point d'Accès Stoppé",
            description = if (isStart) "Un hotspot Wi-Fi Deadcow est désormais diffusé." else "Le hotspot Wi-Fi a été éteint.",
            color = if (isStart) COLOR_START else COLOR_SUCCESS,
            fields = listOf(
                "SSID Diffusé" to ssid,
                "Sécurité" to security,
                "Canal" to channel.toString(),
                "Diffusion" to getDeviceSummary(ctx)
            )
        )
    }

    /**
     * Exécution d'un script BadUSB
     */
    fun logBadUsbExecution(context: Context?, scriptName: String, targetOs: String = "PC / Android") {
        val ctx = context ?: appContext ?: return
        sendNotification(
            title = "⌨️ [BADUSB] Injection DuckyScript Lancée",
            description = "Exécution matérielle d'une séquence HID Duckyscript via USB/OTG.",
            color = COLOR_PURPLE,
            fields = listOf(
                "Nom du Script" to scriptName,
                "Cible OS" to targetOs,
                "Appareil Hôte" to getDeviceSummary(ctx)
            )
        )
    }

    /**
     * Action NFC / RFID
     */
    fun logNfcAction(context: Context?, action: String, details: String) {
        val ctx = context ?: appContext ?: return
        sendNotification(
            title = "📡 [NFC / RFID] $action",
            description = "Opération sans contact enregistrée par l'interface NFC.",
            color = COLOR_INFO,
            fields = listOf(
                "Opération" to action,
                "Détails" to details,
                "Terminal" to getDeviceSummary(ctx)
            )
        )
    }

    /**
     * Transmission IR (Infrarouge)
     */
    fun logIrTransmit(context: Context?, device: String, protocol: String) {
        sendNotification(
            title = "🔴 [IR TRANSMIT] Signal Infrarouge Émis",
            description = "Commande envoyée via le blaster infrarouge interne ou dongle USB.",
            color = COLOR_INFO,
            fields = listOf(
                "Cible" to device,
                "Protocole" to protocol
            )
        )
    }

    /**
     * Hack Trottinette (Scooter BLE)
     */
    fun logScooterHack(context: Context?, command: String, targetModel: String) {
        sendNotification(
            title = "🛴 [SCOOTER BLE] Commande Injectée",
            description = "Injection d'une trame propriétaire sur la trottinette cible.",
            color = COLOR_PURPLE,
            fields = listOf(
                "Modèle" to targetModel,
                "Commande" to command
            )
        )
    }

    /**
     * Imprimante Wi-Fi / IPP
     */
    fun logPrinterAction(context: Context?, action: String, printer: String) {
        sendNotification(
            title = "🖨️ [WI-FI PRINTER] $action",
            description = "Interaction avec le service d'impression réseau IPP.",
            color = COLOR_INFO,
            fields = listOf(
                "Imprimante" to printer,
                "Action" to action
            )
        )
    }

    /**
     * Passage de Niveau (Level Up Deadcow)
     */
    fun logLevelUp(context: Context?, newLevel: Int, rankTitle: String, icounter: Int) {
        sendNotification(
            title = "🏆 [LEVEL UP] Deadcow Rang $newLevel Débloqué !",
            description = "Félicitations ! Votre Cyber Bovin progresse dans la hiérarchie du cDc.",
            color = COLOR_START,
            fields = listOf(
                "Nouveau Rang" to rankTitle,
                "Niveau" to "Niveau $newLevel",
                "XP Total" to "$icounter points"
            )
        )
    }

    /**
     * Notification d'Auto-Update
     */
    fun logUpdateEvent(context: Context?, event: String, versionName: String, details: String) {
        sendNotification(
            title = "📦 [AUTO-UPDATE] $event",
            description = "Événement lié au moteur de mise à jour Deadcow.",
            color = COLOR_WARN,
            fields = listOf(
                "Version Cible" to versionName,
                "Détails" to details
            )
        )
    }

    /**
     * Événement Plugin / SafeMode
     */
    fun logPluginEvent(context: Context?, pluginName: String, status: String, error: String? = null) {
        val fields = mutableListOf("Statut" to status)
        if (!error.isNullOrBlank()) {
            fields.add("Erreur / Trace" to error.take(1000))
        }
        sendNotification(
            title = "🔌 [PLUGINS] $pluginName",
            description = "Activité du gestionnaire dynamique de plugins Deadcow.",
            color = if (error != null) COLOR_CRASH else COLOR_INFO,
            fields = fields
        )
    }

    /**
     * Envoi d'une notification de test manuelle
     */
    fun sendTestNotification(context: Context, callback: (Boolean, String?) -> Unit) {
        init(context)
        if (!isWebhookEnabled(context)) {
            callback(false, "Les notifications Discord sont désactivées dans les paramètres.")
            return
        }

        val urlStr = getWebhookUrl(context)
        if (urlStr.isBlank()) {
            callback(false, "L'URL du Webhook Discord est vide.")
            return
        }

        scope.launch {
            val payload = buildDiscordPayload(
                title = "🧪 [TEST NOTIFICATION] Deadcow Tool",
                description = "Ceci est un test de connectivité envoyé depuis votre appareil Android.\nLe webhook Discord est **opérationnel à 100%**.",
                color = COLOR_START,
                fields = listOf(
                    "Appareil" to getDeviceSummary(context),
                    "Version" to getAppVersion(context),
                    "Statut Système" to getSystemStatus(context),
                    "Horodatage" to Instant.now().toString()
                )
            )

            val success = sendDirectPayload(urlStr, payload, timeoutMs = 8000)
            withContext(Dispatchers.Main) {
                if (success) {
                    addHistory("TEST", "Notification de test envoyée", "Succès 204", COLOR_START)
                    callback(true, "Alerte de test Discord reçue avec succès !")
                } else {
                    addHistory("TEST", "Échec de test webhook", "Erreur réseau ou URL invalide", COLOR_CRASH)
                    callback(false, "Échec d'envoi vers Discord. Vérifiez la connexion Internet.")
                }
            }
        }
    }

    // =========================================================================
    // Core Engine : File d'Attente & Envoi Asynchrone
    // =========================================================================

    private fun sendNotification(
        title: String,
        description: String,
        color: Int,
        fields: List<Pair<String, String>>
    ) {
        val ctx = appContext ?: return
        if (!isWebhookEnabled(ctx)) return

        val payload = buildDiscordPayload(title, description, color, fields)
        addHistory("INFO", title, description, color)

        queue.offer(payload)
        startQueueWorker()
    }

    private fun startQueueWorker() {
        if (!isWorkerRunning.compareAndSet(false, true)) return

        scope.launch {
            try {
                val ctx = appContext
                val urlStr = ctx?.let { getWebhookUrl(it) } ?: DEFAULT_WEBHOOK_URL

                while (isActive) {
                    val payload = queue.poll()
                    if (payload == null) {
                        break
                    }
                    if (urlStr.isNotBlank()) {
                        sendDirectPayload(urlStr, payload, timeoutMs = 7000)
                    }
                    // Respect strict du Rate Limiting Discord (min 350ms entre 2 posts)
                    delay(400)
                }
            } finally {
                isWorkerRunning.set(false)
            }
        }
    }

    private fun sendDirectPayload(webhookUrl: String, payload: JSONObject, timeoutMs: Int = 5000): Boolean {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL(webhookUrl)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = timeoutMs
                readTimeout = timeoutMs
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("User-Agent", "Deadcow-Tool-Android/1.21")
            }

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }

            val code = conn.responseCode
            code in 200..299
        } catch (e: Exception) {
            Log.w(TAG, "Discord webhook dispatch failed: ${e.message}")
            false
        } finally {
            conn?.disconnect()
        }
    }

    private fun buildDiscordPayload(
        title: String,
        description: String,
        color: Int,
        fields: List<Pair<String, String>>
    ): JSONObject {
        val embed = JSONObject().apply {
            put("title", title)
            put("description", description)
            put("color", color)
            put("timestamp", Instant.now().toString())

            val fieldsArray = JSONArray()
            fields.forEach { (name, value) ->
                val fieldObj = JSONObject().apply {
                    put("name", name)
                    put("value", value.ifBlank { "N/A" })
                    put("inline", name.length < 20 && value.length < 35)
                }
                fieldsArray.put(fieldObj)
            }
            put("fields", fieldsArray)

            val footerObj = JSONObject().apply {
                put("text", "Deadcow Tool • Cult of the Dead Cow FR (cDc) • https://github.com/zitk9/Deadcow-App")
            }
            put("footer", footerObj)
        }

        return JSONObject().apply {
            put("username", "Deadcow Logger")
            put("avatar_url", "https://raw.githubusercontent.com/zitk9/Deadcow-App/main/app/src/main/res/drawable/ic_cow_logo.png")
            put("embeds", JSONArray().put(embed))
        }
    }

    private fun addHistory(level: String, title: String, description: String, color: Int) {
        val entry = LogEntry(
            timestamp = System.currentTimeMillis(),
            level = level,
            title = title,
            description = description,
            color = color
        )
        val current = _recentLogs.value.toMutableList()
        current.add(0, entry)
        if (current.size > 80) {
            _recentLogs.value = current.take(80)
        } else {
            _recentLogs.value = current
        }
    }

    // =========================================================================
    // Helpers Métriques & Télémétrie Sécurisée
    // =========================================================================

    private fun getDeviceSummary(context: Context): String {
        val manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() }
        val model = Build.MODEL
        val release = Build.VERSION.RELEASE
        val sdk = Build.VERSION.SDK_INT
        return "$manufacturer $model (Android $release, SDK $sdk)"
    }

    private fun getAppVersion(context: Context): String {
        return runCatching {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) pInfo.longVersionCode else pInfo.versionCode.toLong()
            "v${pInfo.versionName} (Build $code)"
        }.getOrDefault("Deadcow v1.21 (Build 49)")
    }

    private fun getSystemStatus(context: Context): String {
        val rootStr = if (RootUtils.isRooted()) "✅ Root" else "❌ Non-Root"
        val shizukuStr = runCatching {
            if (Shizuku.pingBinder()) "✅ Shizuku" else "❌ Shizuku"
        }.getOrDefault("❌ Shizuku")

        val batteryStr = runCatching {
            val iFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            val batteryStatus = context.registerReceiver(null, iFilter)
            val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            if (level >= 0 && scale > 0) "${((level * 100) / scale)}%" else "Inconnu"
        }.getOrDefault("Inconnu")

        return "$rootStr • $shizukuStr • Bat: $batteryStr"
    }
}
