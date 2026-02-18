package com.example.voicelockeddrive.domain

import android.content.Context
import java.io.File

class FileRepository(private val context: Context) {

    private val dir = File(context.filesDir, "encrypted_files")

    init {
        if (!dir.exists()) dir.mkdirs()
    }

    // ✅ save with original name
    fun saveEncryptedFile(originalName: String, bytes: ByteArray) {
        val file = File(dir, originalName + ".enc")
        file.writeBytes(bytes)
    }

    fun getSecureFiles(): List<File> {
        return dir.listFiles()?.toList() ?: emptyList()
    }

    fun readEncryptedFile(file: File): ByteArray {
        return file.readBytes()
    }
}