package com.sgdev.argenticommercemobile.data.network

import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

fun Throwable.toUserMessage(): String {
    return when (this) {
        is HttpException -> httpBodyMessage(response()?.errorBody())
        is IOException -> "No se pudo conectar con el backend. Verifica API_URL y que el servidor este levantado."
        else -> message?.takeIf { it.isNotBlank() } ?: "Ocurrio un error inesperado"
    }
}

private fun httpBodyMessage(body: ResponseBody?): String {
    val raw = body?.string()?.trim().orEmpty()
    if (raw.isBlank()) {
        return "Request fallida"
    }

    return runCatching {
        val json = JSONObject(raw)
        val title = json.optString("title")
        val detail = json.optString("detail")
        when {
            detail.isNotBlank() -> detail
            title.isNotBlank() -> title
            else -> raw
        }
    }.getOrElse {
        raw
    }
}
