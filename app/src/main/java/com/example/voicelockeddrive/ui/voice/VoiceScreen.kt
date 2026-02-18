package com.example.voicelockeddrive.ui.voice

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.voicelockeddrive.R
import com.example.voicelockeddrive.domain.EncryptionManager
import com.example.voicelockeddrive.domain.VoiceAuthManager

@Composable
fun VoiceScreen(onUnlocked: () -> Unit) {
    val context = LocalContext.current

    val manager = remember {
        VoiceAuthManager(
            onVoiceDetected = {
                onUnlocked()
            },
            onVoiceLost = {
                EncryptionManager.clearSessionKey()
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) manager.startListening()
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            manager.startListening()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // ✅ IMPORTANT: stop mic when leaving this screen
    DisposableEffect(Unit) {
        onDispose {
            manager.stopListening()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_mic),
            contentDescription = "Mic",
            tint = Color.White,
            modifier = Modifier.size(120.dp)
        )
    }
}