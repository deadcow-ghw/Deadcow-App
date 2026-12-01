package com.droid.Deadcow.network

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.wifi.WifiConfiguration
import android.net.wifi.WifiManager
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.droid.Deadcow.MaterialBackground
import com.droid.Deadcow.MaterialCard
import com.droid.Deadcow.R
import com.droid.Deadcow.SectionTopBar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WifiConnectScreen(navController: NavController) {
    val context = LocalContext.current
    val accent: Color = MaterialTheme.colorScheme.primary
    val scope = rememberCoroutineScope()

    val wifiManager = remember {
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
    }

    val defaultSsid = remember { mutableStateOf("MonReseau_WiFi") }
    val defaultPassword = remember { mutableStateOf("MonMotDePasse123") }
    val connecting = remember { mutableStateOf(false) }
    val connectStatus = remember { mutableStateOf<String?>(null) }
    val permsGranted = remember { mutableStateOf(false) }
    val savedNetworks = remember { mutableStateOf(mutableListOf<String>()) }

    fun requiredPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.NEARBY_WIFI_DEVICES,
                Manifest.permission.CHANGE_WIFI_STATE,
                Manifest.permission.ACCESS_WIFI_STATE
            )
        } else {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.CHANGE_WIFI_STATE,
                Manifest.permission.ACCESS_WIFI_STATE
            )
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        permsGranted.value = grants.values.all { it }
    }

    fun connectToConfiguredWifi(targetSsid: String, targetPassword: String) {
        if (!permsGranted.value) {
            permLauncher.launch(requiredPermissions())
            return
        }
        if (targetSsid.isBlank()) {
            connectStatus.value = "Veuillez entrer un SSID"
            return
        }
        connecting.value = true
        connectStatus.value = "Connexion à $targetSsid en cours..."

        scope.launch {
            withContext(Dispatchers.IO) {
                try {
                    val configured = wifiManager.configuredNetworks.orEmpty()
                    configured.forEach { net ->
                        if (net.SSID == "\"$targetSsid\"") {
                            wifiManager.removeNetwork(net.networkId)
                        }
                    }

                    val config = WifiConfiguration().apply {
                        this.SSID = "\"$targetSsid\""
                        this.preSharedKey = if (targetPassword.isBlank()) null else "\"$targetPassword\""
                        this.allowedAuthAlgorithms.clear()
                        this.allowedAuthAlgorithms.get(WifiConfiguration.AuthAlgorithm.OPEN)
                        this.allowedAuthAlgorithms.get(WifiConfiguration.AuthAlgorithm.SHARED)
                        this.allowedProtocols.clear()
                        this.allowedProtocols.get(WifiConfiguration.Protocol.RSN)
                        this.allowedProtocols.get(WifiConfiguration.Protocol.WPA)
                        this.allowedKeyManagement.clear()
                        this.allowedKeyManagement.get(WifiConfiguration.KeyMgmt.WPA_PSK)
                        this.allowedKeyManagement.get(WifiConfiguration.KeyMgmt.WPA_EAP)
                        this.allowedKeyManagement.get(WifiConfiguration.KeyMgmt.IEEE8021X)
                        this.allowedKeyManagement.get(WifiConfiguration.KeyMgmt.NONE)
                        this.allowedPairwiseCiphers.clear()
                        this.allowedPairwiseCiphers.get(WifiConfiguration.PairwiseCipher.CCMP)
                        this.allowedPairwiseCiphers.get(WifiConfiguration.PairwiseCipher.TKIP)
                        this.allowedPairwiseCiphers.get(WifiConfiguration.PairwiseCipher.NONE)
                        this.allowedGroupCiphers.clear()
                        this.allowedGroupCiphers.get(WifiConfiguration.GroupCipher.WEP40)
                        this.allowedGroupCiphers.get(WifiConfiguration.GroupCipher.WEP104)
                        this.allowedGroupCiphers.get(WifiConfiguration.GroupCipher.CCMP)
                        this.allowedGroupCiphers.get(WifiConfiguration.GroupCipher.TKIP)
                    }

                    val netId = wifiManager.addNetwork(config)
                    if (netId != -1) {
                        wifiManager.disconnect()
                        val success = wifiManager.enableNetwork(netId, true)
                        wifiManager.reassociate()
                        withContext(Dispatchers.Main) {
                            connecting.value = false
                            connectStatus.value = if (success) {
                                savedNetworks.value.add(targetSsid)
                                "✅ Connecté à $targetSsid"
                            } else {
                                "❌ Échec de la connexion à $targetSsid"
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            connecting.value = false
                            connectStatus.value = "❌ Impossible d'ajouter le réseau $targetSsid"
                        }
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        connecting.value = false
                        connectStatus.value = "❌ Erreur : ${e.message}"
                    }
                }
            }
        }
    }

    MaterialBackground(accentColor = accent) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionTopBar(
                title = "Connexion Wi-Fi",
                onBack = { navController.popBackStack() }
            )

            // Porte d'autorisation
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "⚠️ AUTORISATION REQUISE",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    Text(
                        text = "Connectez-vous uniquement à des réseaux dont vous êtes propriétaire ou pour lesquels vous avez une autorisation explicite.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            if (!permsGranted.value) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Autorisations Wi-Fi requises",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Deadcow a besoin d'accéder au Wi-Fi et de modifier l'état du réseau pour se connecter.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = { permLauncher.launch(requiredPermissions()) },
                            colors = ButtonDefaults.buttonColors(containerColor = accent)
                        ) {
                            Text("Accorder les autorisations")
                        }
                    }
                }
            }

            Text(
                text = "CONFIGURATION DU RÉSEAU (éditer dans le code source)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = accent
            )

            MaterialCard(
                modifier = Modifier.fillMaxWidth(),
                containerType = "outlined"
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "SSID : ${defaultSsid.value}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Mot de passe : ${if (defaultPassword.value.isBlank()) "(aucun)" else defaultPassword.value.replace("*", "*")}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "⚠️ Pour changer, éditez defaultSsid et defaultPassword dans WifiConnectScreen.kt puis recompilez.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = { connectToConfiguredWifi(defaultSsid.value, defaultPassword.value) },
                enabled = !connecting.value && permsGranted.value && defaultSsid.value.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) {
                if (connecting.value) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(6.dp))
                    Text("Connexion...")
                } else {
                    Icon(
                        imageVector = Icons.Default.Wifi,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Se connecter")
                }
            }

            connectStatus.value?.let { status ->
                val statusColor = if (status.startsWith("✅")) Color.Green else if (status.startsWith("❌")) Color.Red else MaterialTheme.colorScheme.onSurface
                MaterialCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerType = "low"
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "STATUT DE CONNEXION",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                        Text(
                            text = status,
                            style = MaterialTheme.typography.bodyMedium,
                            color = statusColor
                        )
                    }
                }
            }

            Text(
                text = "RÉSEAUX DANS CETTE SESSION",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            if (savedNetworks.value.isEmpty()) {
                Text(
                    text = "Aucun réseau enregistré cette session.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(savedNetworks.value) { savedSsid ->
                        MaterialCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerType = "outlined"
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Wifi,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = savedSsid,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
