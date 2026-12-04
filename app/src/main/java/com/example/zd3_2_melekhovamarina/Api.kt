package com.example.zd3_2_melekhovamarina

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object Api {
    const val KEY = "b5e64481"
    private const val BASE = "https://www.omdbapi.com/"

    fun get(params: String): JSONObject {
        val url = URL("$BASE?apikey=$KEY&$params")
        val connection = url.openConnection() as HttpURLConnection
        connection.connectTimeout = 10000
        connection.readTimeout = 10000
        try {
            val text = connection.inputStream.bufferedReader().readText()
            return JSONObject(text)
        } finally {
            connection.disconnect()
        }
    }
}