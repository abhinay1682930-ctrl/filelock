package com.example.voicelockeddrive.ui.files

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.voicelockeddrive.domain.FileRepository
import com.example.voicelockeddrive.domain.VoiceAuthManager
import java.io.File
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider

@Composable
fun FilesScreen(
    onGoToUpload: () -> Unit,
    onLock: () -> Unit
) {
    val context = LocalContext.current
    val repo = remember { FileRepository(context) }

    var files by remember { mutableStateOf<List<File>>(emptyList()) }

    // ✅ start voice monitor again for relock
    val voiceManager = remember {
        VoiceAuthManager(
            onVoiceDetected = { /* ignore */ },
            onVoiceLost = {
                onLock()   // 🔐 immediate lock
            }
        )
    }

    LaunchedEffect(Unit) {
        files = repo.getSecureFiles()
        voiceManager.startListening()
    }

    DisposableEffect(Unit) {
        onDispose {
            voiceManager.stopListening()
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onGoToUpload) {
                Text("+")
            }
        }
    ) { padding ->

        LazyColumn(modifier = Modifier.padding(padding)) {

            if (files.isEmpty()) {
                item {
                    Text("No files yet — tap + to add", modifier = Modifier.padding(16.dp))
                }
            } else {

                items(files) { file ->

                    Text(
                        text = file.name.removeSuffix(".enc"),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {

                                try {
                                    val encrypted = repo.readEncryptedFile(file)
                                    val decrypted = com.example.voicelockeddrive.domain.EncryptionManager.decrypt(encrypted)

                                    val fileName = file.name.removeSuffix(".enc")

                                    if (!fileName.endsWith(".pdf", true)) {
                                        Toast.makeText(
                                            context,
                                            "Only PDF open supported",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        return@clickable
                                    }

                                    val temp = File(context.cacheDir, fileName)
                                    temp.writeBytes(decrypted)

                                    val uri = FileProvider.getUriForFile(
                                        context,
                                        context.packageName + ".provider",
                                        temp
                                    )

                                    val intent = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(uri, "application/pdf")
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }

                                    context.startActivity(
                                        Intent.createChooser(intent, "Open PDF with")
                                    )

                                } catch (e: Exception) {
                                    Toast.makeText(
                                        context,
                                        "Open failed",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                            }
                            .padding(16.dp)
                    )
                }
            }
        }
    }
}