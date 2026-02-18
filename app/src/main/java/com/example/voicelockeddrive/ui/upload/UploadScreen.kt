package com.example.voicelockeddrive.ui.upload

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.voicelockeddrive.domain.EncryptionManager
import com.example.voicelockeddrive.domain.FileRepository

@Composable
fun UploadScreen(onDone: () -> Unit) {

    val context = LocalContext.current
    val repo = remember { FileRepository(context) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->

        uri?.let {

            val name = queryName(context, it) ?: "file"
            val bytes = context.contentResolver
                .openInputStream(it)
                ?.readBytes()

            if (bytes != null) {

                EncryptionManager.generateSessionKey()

                val encrypted = EncryptionManager.encrypt(bytes)

                // ✅ save with REAL filename
                repo.saveEncryptedFile(name, encrypted)

                EncryptionManager.clearSessionKey()

                onDone()
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Button(onClick = { picker.launch("*/*") }) {
            Text("Pick File")
        }
    }
}


// ✅ REAL filename extractor
fun queryName(context: Context, uri: Uri): String? {

    val cursor = context.contentResolver.query(uri, null, null, null, null)

    cursor?.use {
        val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (nameIndex >= 0 && it.moveToFirst()) {
            return it.getString(nameIndex)
        }
    }

    return null
}