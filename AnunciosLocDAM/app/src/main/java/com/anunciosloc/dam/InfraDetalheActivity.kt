package com.anunciosloc.dam

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.anunciosloc.dam.adapters.LocaisInternosAdapter
import com.anunciosloc.dam.models.InfraestruturaItem
import com.anunciosloc.dam.models.LocalItem
import com.anunciosloc.dam.network.SoapClient
import com.google.android.material.imageview.ShapeableImageView
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader

class InfraDetalheActivity : AppCompatActivity() {

    private lateinit var infra: InfraestruturaItem
    private lateinit var rvLocais: RecyclerView
    private val locaisList = mutableListOf<LocalItem>()
    private lateinit var userEmail: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_infra_detalhe)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Detalhes da Infra"

        userEmail = intent.getStringExtra("EMAIL") ?: ""
        infra = intent.getSerializableExtra("infra") as? InfraestruturaItem ?: return

        // Preencher dados estáticos
        findViewById<TextView>(R.id.tvNomeInfra).text = infra.nome
        findViewById<TextView>(R.id.tvCapacidade).text = "${infra.capacidade}"
        findViewById<TextView>(R.id.tvAnuncios).text = "${infra.totalAnuncios} Disponívels"

        val ocupacao = if (infra.capacidade > 0) (infra.conexoesAtuais * 100 / infra.capacidade) else 0
        findViewById<TextView>(R.id.tvRanking).text = "$ocupacao%"

        val ivFoto = findViewById<ShapeableImageView>(R.id.ivFotoInfra)
        ivFoto.setImageResource(infra.fotoResId)

        // Configurar RecyclerView
        rvLocais = findViewById(R.id.rvLocais)
        rvLocais.layoutManager = LinearLayoutManager(this)

        // Carregar locais do backend
        carregarLocais()
    }

    private fun carregarLocais() {
        val xml = "<infraId>${infra.id}</infraId>"
        SoapClient.callSoapOperation("listarLocais", xml,
            callback = { response ->
                val locais = parseLocais(response)
                runOnUiThread {
                    locaisList.clear()
                    locaisList.addAll(locais)
                    rvLocais.adapter = LocaisInternosAdapter(locaisList) { local ->
                        abrirTelaPublicacao(local)
                    }
                }
            },
            error = {
                runOnUiThread {
                    Toast.makeText(this, "Erro ao carregar locais", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun parseLocais(xml: String): List<LocalItem> {
        val lista = mutableListOf<LocalItem>()
        try {
            val returnContent = extractReturnContent(xml)
            if (returnContent.isBlank()) return emptyList()

            // Desescapar o XML (se necessário)
            val unescaped = returnContent
                .replace("&lt;", "<")
                .replace("&gt;", ">")

            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            parser.setInput(StringReader(unescaped))

            var eventType = parser.eventType
            var currentNome = ""
            var currentLat = 0.0
            var currentLon = 0.0
            var currentInfraId = ""
            var insideItem = false

            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        when (parser.name) {
                            "item" -> {
                                insideItem = true
                                currentNome = ""
                                currentLat = 0.0
                                currentLon = 0.0
                                currentInfraId = ""
                            }
                            "nome" -> if (insideItem) currentNome = parser.nextText()
                            "latitude" -> if (insideItem) currentLat = parser.nextText().toDoubleOrNull() ?: 0.0
                            "longitude" -> if (insideItem) currentLon = parser.nextText().toDoubleOrNull() ?: 0.0
                            "infraestruturaId" -> if (insideItem) currentInfraId = parser.nextText()
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        if (parser.name == "item") {
                            val descricao = "Lat: $currentLat, Lon: $currentLon"
                            lista.add(LocalItem(currentNome, descricao, null, emptyList()))
                            insideItem = false
                        }
                    }
                }
                eventType = parser.next()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return lista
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

    private fun abrirTelaPublicacao(local: LocalItem) {
        val intent = Intent(this, PublicarAnuncioActivity::class.java)
        intent.putExtra("infraId", infra.id)
        intent.putExtra("infraNome", infra.nome)
        intent.putExtra("localNome", local.nome)
        intent.putExtra("EMAIL", userEmail)
        startActivity(intent)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}