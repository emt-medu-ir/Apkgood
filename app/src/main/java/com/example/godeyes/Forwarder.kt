package com.example.godeyes

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object Forwarder {
    fun send(text: String) {
        var lastErr: Exception? = null
        repeat(3) { attempt ->
            try {
                post(text)
                return
            } catch (e: Exception) {
                lastErr = e
                Thread.sleep(5000)
            }
        }
        lastErr?.printStackTrace()
    }

    private fun post(text: String) {
        val body = "chat_id=" + URLEncoder.encode(Config.TG_CHAT, "UTF-8") +
            "&text=" + URLEncoder.encode(text.take(4000), "UTF-8")
        val conn = URL("https://api.telegram.org/bot${Config.TG_TOKEN}/sendMessage")
            .openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.connectTimeout = 8000
        conn.readTimeout = 8000
        conn.doOutput = true
        conn.outputStream.use { it.write(body.toByteArray()) }
        val code = conn.responseCode
        if (code != 200) throw Exception("HTTP $code")
    }
}
