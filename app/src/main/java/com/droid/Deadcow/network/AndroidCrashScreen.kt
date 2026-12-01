package com.droid.Deadcow.network

import android.os.Process
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.droid.Deadcow.R

@Composable
fun AndroidCrashScreen(navController: NavController) {
    val context = LocalContext.current
    var statusMessage by remember { mutableStateOf("") }

    fun crashHard() {
        // Crash dur : terminaison immediate du processus courant (simulation de crash)
        statusMessage = "AndroidCrash: hard crash injected"
        Process.killProcess(Process.myPid())
    }

    fun crashSoft() {
        // Crash soft : exception non recuperee -> crash du processus
        statusMessage = "AndroidCrash: soft crash injected"
        Thread {
            throw RuntimeException("Deadcow Android Crash Injection")
        }.start()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.android_crash_title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = stringResource(R.string.android_crash_desc),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { crashHard() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.android_crash_hard))
        }
        OutlinedButton(
            onClick = { crashSoft() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.android_crash_soft))
        }
        if (statusMessage.isNotBlank()) {
            Text(
                text = statusMessage,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
