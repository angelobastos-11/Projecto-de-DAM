package com.anunciosloc.dam

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.anunciosloc.dam.network.SoapClient
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader

class PublicarAnuncioActivity : AppCompatActivity() {

    private lateinit var tvInfraLocal: TextView
    private lateinit var editConteudo: EditText
    private lateinit var btnPublicar: Button
    private lateinit var tvBadgePontos: TextView

    private lateinit var infraId: String
    private lateinit var infraNome: String
    private lateinit var localNome: String
    private lateinit var userEmail: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_publicar_anuncio)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        userEmail = intent.getStringExtra("EMAIL") ?: ""
        infraId = intent.getStringExtra("infraId") ?: ""
        infraNome = intent.getStringExtra("infraNome") ?: ""
        localNome = intent.getStringExtra("localNome") ?: ""

        tvInfraLocal = findViewById(R.id.tvInfraLocal)
        editConteudo = findViewById(R.id.editConteudo)
        btnPublicar = findViewById(R.id.btnPublicar)
        tvBadgePontos = findViewById(R.id.tvBadgePontos)

        tvInfraLocal.text = "Publicar em: $infraNome - $localNome"

        // Carregar o prémio da infraestrutura
        carregarPremioEntrega()

        btnPublicar.setOnClickListener {
            val conteudo = editConteudo.text.toString().trim()
            if (conteudo.isNotEmpty()) {
                publicarAnuncio(conteudo)
            } else {
                Toast.makeText(this, "Digite o conteúdo do anúncio", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun carregarPremioEntrega() {
        val xml = "<lat>0</lat><lon>0</lon><k>10</k>"
        SoapClient.callSoapOperation("listarInfraestruturas", xml,
            callback = { response ->
                val premio = buscarPremioPorId(response, infraId)
                runOnUiThread {
                    tvBadgePontos.text = "+$premio PTS"
                }
            },
            error = {
                runOnUiThread {
                    tvBadgePontos.text = "+5 PTS" // valor padrão
                }
            }
        )
    }

    private fun buscarPremioPorId(xml: String, infraId: String): Int {
        try {
            val returnContent = extractReturnContent(xml)
            if (returnContent.isBlank()) return 5
            val unescaped = returnContent.replace("&lt;", "<").replace("&gt;", ">")

            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            parser.setInput(StringReader(unescaped))

            var eventType = parser.eventType
            var currentId = ""
            var currentPremio = 5
            var insideItem = false

            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        when (parser.name) {
                            "item", "infra" -> insideItem = true
                            "id" -> if (insideItem) currentId = parser.nextText()
                            "premioEntrega" -> if (insideItem) currentPremio = parser.nextText().toIntOrNull() ?: 5
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        if ((parser.name == "item" || parser.name == "infra") && currentId == infraId) {
                            return currentPremio
                        }
                    }
                }
                eventType = parser.next()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return 5
    }

    private fun extractReturnContent(xml: String): String {
        val startTag = "<return>"
        val endTag = "</return>"
        val startIndex = xml.indexOf(startTag)
        if (startIndex == -1) return ""
        val endIndex = xml.indexOf(endTag, startIndex)
        if (endIndex == -1) return ""
        return xml.substring(startIndex + startTag.length, endIndex)
    }

    private fun publicarAnuncio(conteudo: String) {
        val xml = """
            <email>${userEmail}</email>
            <localNome>${localNome}</localNome>
            <conteudo>${conteudo}</conteudo>
        """.trimIndent()

        SoapClient.callSoapOperation("postarMensagem", xml,
            callback = {
                runOnUiThread {
                    Toast.makeText(this, "Anúncio publicado com sucesso!", Toast.LENGTH_LONG).show()
                    finish()
                }
            },
            error = {
                runOnUiThread {
                    Toast.makeText(this, "Erro ao publicar: ${it.message}", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}