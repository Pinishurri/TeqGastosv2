package com.duoc.teqgastos.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream

// Lee la foto de la boleta y la achica para no mandar archivos de 5MB al servidor
object ImagenUtil {

    fun leerComprimida(context: Context, uri: String): ByteArray? {
        return try {
            val opciones = BitmapFactory.Options()
            opciones.inSampleSize = 4   // 4 veces mas chica de ancho y alto
            val entrada = context.contentResolver.openInputStream(Uri.parse(uri)) ?: return null
            val bitmap = entrada.use { BitmapFactory.decodeStream(it, null, opciones) } ?: return null
            val salida = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, salida)
            salida.toByteArray()
        } catch (e: Exception) {
            null
        }
    }
}
