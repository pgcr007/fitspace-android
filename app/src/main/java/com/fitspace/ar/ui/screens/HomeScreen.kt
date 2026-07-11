package com.fitspace.ar.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.fitspace.ar.ar.ArAvailability
import com.fitspace.ar.ar.ArCheckResult

@Composable
fun HomeScreen(onLaunchArScan: () -> Unit = {}) {
    val context = LocalContext.current
    var resultText by remember { mutableStateOf("Not checked yet") }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "FitSpace AR", style = MaterialTheme.typography.headlineMedium)
        Text(text = "Phase 1 scaffold — you're in", modifier = Modifier.padding(top = 8.dp, bottom = 24.dp))

        Button(onClick = {
            resultText = when (ArAvailability.check(context)) {
                ArCheckResult.Supported -> "✅ ARCore supported and installed"
                ArCheckResult.NeedsInstallOrUpdate -> "⚠️ ARCore needs install/update"
                ArCheckResult.Unsupported -> "❌ Device does not support ARCore"
                ArCheckResult.Unknown -> "❓ Could not determine (try again)"
            }
            Toast.makeText(context, resultText, Toast.LENGTH_LONG).show()
        }) {
            Text("Check ARCore availability")
        }
        Text(text = resultText, modifier = Modifier.padding(top = 16.dp))

        Button(onClick = onLaunchArScan, modifier = Modifier.padding(top = 24.dp)) {
            Text("Scan My Room (AR)")
        }
    }
}