package com.example.dsy1105_009v_2026.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.dsy1105_009v_2026.model.SolicitudEntity

object WhatsApp {

    fun mensaje(solicitud: SolicitudEntity): String =
        "Hola, registré la solicitud ${solicitud.codigo}.\n" +
                "Título: ${solicitud.titulo}\n" +
                "Categoría: ${solicitud.categoria.etiqueta}\n" +
                "Estado: ${solicitud.estado.etiqueta}\n" +
                "Referencia de seguimiento: ${solicitud.codigo}"

    fun compartir(context: Context, solicitud: SolicitudEntity) {
        val texto = mensaje(solicitud)
        val intentApp = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, texto)
            setPackage("com.whatsapp")
        }
        try {
            context.startActivity(intentApp)
        } catch (e: ActivityNotFoundException) {
            val intentWeb = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://wa.me/?text=" + Uri.encode(texto))
            )
            context.startActivity(intentWeb)
        }
    }
}
