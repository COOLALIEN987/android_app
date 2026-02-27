package com.magicbump.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.OutputStream
import java.net.ServerSocket
import java.security.MessageDigest

class WifiDirectTransferManager {

    suspend fun sendFile(file: File, output: OutputStream, chunkSize: Int = 128 * 1024): String {
        return withContext(Dispatchers.IO) {
            FileInputStream(file).use { input ->
                val buffer = ByteArray(chunkSize)
                var read: Int
                while (input.read(buffer).also { read = it } != -1) {
                    output.write(buffer, 0, read)
                }
                output.flush()
            }
            file.sha256()
        }
    }

    suspend fun listen(port: Int = 8988): ServerSocket = withContext(Dispatchers.IO) {
        ServerSocket(port)
    }

    private fun File.sha256(): String {
        val digest = MessageDigest.getInstance("SHA-256")
        inputStream().use { stream ->
            val buffer = ByteArray(64 * 1024)
            var read: Int
            while (stream.read(buffer).also { read = it } != -1) {
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
