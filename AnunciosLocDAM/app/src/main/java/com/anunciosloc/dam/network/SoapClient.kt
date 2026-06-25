package com.anunciosloc.dam.network

import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import java.io.IOException

object SoapClient {
   // private const val BASE_URL = "http://10.0.2.2:8086/anunciosloc"   // emulador
   private const val BASE_URL = "http://192.168.239.9:8087/anunciosloc"   // dispositivo

    private val client = OkHttpClient()

    fun callSoapOperation(operation: String, xmlBody: String = "", callback: (String) -> Unit, error: (Exception) -> Unit) {
        try {
            val envelope = """<?xml version="1.0" encoding="UTF-8"?>
                <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/"
                               xmlns:tns="http://server.anunciosloc.com/">
                    <soap:Body>
                        <tns:$operation>
                            $xmlBody
                        </tns:$operation>
                    </soap:Body>
                </soap:Envelope>"""

            val mediaType = "text/xml".toMediaType()
            val request = Request.Builder()
                .url(BASE_URL)
                .addHeader("Content-Type", "text/xml")
                .post(RequestBody.create(mediaType, envelope))
                .build()

            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    error(e)
                }

                override fun onResponse(call: Call, response: Response) {
                    response.body?.let {
                        callback(it.string())
                    } ?: error(IOException("Resposta vazia"))
                }
            })
        } catch (e: Exception) {
            error(e)
        }
    }
}