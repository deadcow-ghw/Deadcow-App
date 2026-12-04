package com.droid.Deadcow.qr

import com.droid.Deadcow.DeadcowIconButton

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.style.TextAlign
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.droid.Deadcow.R
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.border
import com.droid.Deadcow.M3SegmentedListItem
import com.droid.Deadcow.M3SegmentedListItemSpacing
import com.droid.Deadcow.MaterialBackground
import com.droid.Deadcow.OrangeAccent
import com.droid.Deadcow.SectionTopBar
import com.droid.Deadcow.m3SegmentedItems
import androidx.activity.result.contract.ActivityResultContracts

@Serializable
data class SavedQrCode(
    val id: String,
    val name: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

class QrToolsViewModel(context: Context) : ViewModel() {
    private val prefs = context.getSharedPreferences("DeadcowPrefs", Context.MODE_PRIVATE)
    private val _savedQrs = mutableStateOf<List<SavedQrCode>>(emptyList())
    val savedQrs: State<List<SavedQrCode>> = _savedQrs

    init {
        loadQrs()
    }

    private fun loadQrs() {
        val json = prefs.getString("saved_qrs", null)
        if (json != null) {
            try {
                _savedQrs.value = Json.decodeFromString(json)
            } catch (e: Exception) {
                _savedQrs.value = emptyList()
            }
        }
    }

    fun addQr(name: String, content: String): String {
        val id = java.util.UUID.randomUUID().toString()
        val newQr = SavedQrCode(
            id = id,
            name = name,
            content = content
        )
        _savedQrs.value = _savedQrs.value + newQr
        saveQrs()
        return id
    }

    fun deleteQr(id: String) {
        _savedQrs.value = _savedQrs.value.filter { it.id != id }
        saveQrs()
    }

    private fun saveQrs() {
        val json = Json.encodeToString(_savedQrs.value)
        prefs.edit().putString("saved_qrs", json).apply()
    }
}

@Composable
fun QrToolsScreen(navController: NavController) {
    val context = LocalContext.current
    val viewModel: QrToolsViewModel = viewModel { QrToolsViewModel(context) }
    val accentColor = MaterialTheme.colorScheme.primary

    Box(modifier = Modifier.fillMaxSize()) {
        MaterialBackground(accentColor = accentColor) {
            Column(
                modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SectionTopBar(
                    title = stringResource(R.string.qr_tools),
                    onBack = { navController.popBackStack() }
                )

                val tools = listOf(
                    Triple(
                        Icons.Default.Audiotrack,
                        stringResource(R.string.qr_audio_spoofer),
                        stringResource(R.string.qr_audio_spoofer_desc),
                    ) to "other/qr_audio_spoofer",
                    Triple(
                        Icons.Default.QrCode,
                        stringResource(R.string.qr_generator_title),
                        stringResource(R.string.qr_generator_desc),
                    ) to "other/qr_generator_main",
                )
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(M3SegmentedListItemSpacing),
                    modifier = Modifier.fillMaxSize()
                ) {
                    m3SegmentedItems(tools) { index, count, entry ->
                        val (meta, route) = entry
                        M3SegmentedListItem(
                            index = index,
                            count = count,
                            headline = meta.second,
                            supporting = meta.third,
                            leadingIcon = meta.first,
                            leadingIconTint = accentColor,
                            onClick = { navController.navigate(route) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QrGeneratorMainScreen(navController: NavController) {
    val context = LocalContext.current
    val viewModel: QrToolsViewModel = viewModel { QrToolsViewModel(context) }
    val savedQrs by viewModel.savedQrs
    var showAddDialog by remember { mutableStateOf(false) }
    val accentColor = MaterialTheme.colorScheme.primary

    Box(modifier = Modifier.fillMaxSize()) {
        MaterialBackground(accentColor = accentColor) {
            Column(
                modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SectionTopBar(
                    title = stringResource(R.string.qr_generator_main_title),
                    onBack = { navController.popBackStack() },
                    actions = {
                        DeadcowIconButton(onClick = { showAddDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Add QR", tint = accentColor)
                        }
                    }
                )

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(M3SegmentedListItemSpacing),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (savedQrs.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                                Text(stringResource(R.string.qr_no_saved_qrs), color = Color.Gray)
                            }
                        }
                    } else {
                        m3SegmentedItems(savedQrs, key = { it.id }) { index, count, qr ->
                            M3SegmentedListItem(
                                index = index,
                                count = count,
                                headline = qr.name,
                                supporting = qr.content,
                                leadingIcon = Icons.Default.QrCode,
                                leadingIconTint = accentColor,
                                trailingContent = {
                                    DeadcowIconButton(onClick = { viewModel.deleteQr(qr.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFFF5252))
                                    }
                                },
                                onClick = { navController.navigate("other/qr_detail/${qr.id}") },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var content by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(stringResource(R.string.qr_new_qr), color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(stringResource(R.string.qr_name_label)) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f),
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    TextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text(stringResource(R.string.qr_link_or_text)) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f),
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            },
            confirmButton = {
                com.droid.Deadcow.AccentButton(onClick = {
                    if (name.isNotBlank() && content.isNotBlank()) {
                        val newId = viewModel.addQr(name, content)
                        showAddDialog = false
                navController.navigate("other/qr_detail/$newId")
                    }
                }) {
                    Text(stringResource(R.string.nfc_next), color = accentColor)
                }
            },
            dismissButton = {
                com.droid.Deadcow.AccentButton(onClick = { showAddDialog = false }) {
                    Text(stringResource(R.string.cancel), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
fun QrToolFullCard(title: String, description: String, icon: ImageVector, onClick: () -> Unit) {
    val accentColor = MaterialTheme.colorScheme.primary
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accentColor,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun QrSavedCard(qr: SavedQrCode, onDelete: () -> Unit, onClick: () -> Unit) {
    val accentColor = MaterialTheme.colorScheme.primary
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                val bitmap = remember(qr.content) {
                    QrGenerator.generateQrCode(qr.content, 128)
                }
                bitmap?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = qr.name,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = qr.content,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
            DeadcowIconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
@Composable
fun QrDetailScreen(qrId: String, navController: NavController) {
    val context = LocalContext.current
    val viewModel: QrToolsViewModel = viewModel { QrToolsViewModel(context) }
    val qr = viewModel.savedQrs.value.find { it.id == qrId }
    val accentColor = MaterialTheme.colorScheme.primary

    Box(modifier = Modifier.fillMaxSize()) {
        MaterialBackground(accentColor = accentColor) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SectionTopBar(
                    title = qr?.name ?: "QR Code",
                    onBack = { navController.popBackStack() }
                )

                qr?.let {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .padding(16.dp)
                                .clip(RoundedCornerShape(32.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            val bitmap = remember(qr.content) {
                                QrGenerator.generateQrCode(qr.content, 512)
                            }
                            bitmap?.let {
                                Image(
                                    bitmap = it.asImageBitmap(),
                                    contentDescription = "QR Code",
                                    modifier = Modifier
                                        .fillMaxSize(0.8f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.surface),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = qr.content,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        val clipboardManager = LocalClipboardManager.current
                        com.droid.Deadcow.AccentButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(qr.content))
                                Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, null, tint = MaterialTheme.colorScheme.onPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Copy Content", color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)

@Composable
fun RowScope.SoundButton(label: String, icon: ImageVector?, color: Color, emoji: String? = null, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.height(80.dp).weight(1f),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (emoji != null) {
                Text(emoji, fontSize = 32.sp)
            } else if (icon != null) {
                Icon(icon, null, tint = color, modifier = Modifier.size(36.dp))
            }
            if (label.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

