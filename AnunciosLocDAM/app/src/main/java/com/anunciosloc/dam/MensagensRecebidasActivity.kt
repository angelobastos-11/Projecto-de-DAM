package com.anunciosloc.dam

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.anunciosloc.dam.models.Mensagem
import com.anunciosloc.dam.network.SoapClient
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.util.Date

class MensagensRecebidasActivity : AppCompatActivity() {

    private lateinit var listViewMensagens: ListView
    private lateinit var adapter: ArrayAdapter<String>
    private val mensagens = mutableListOf<String>()
    private var email: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mensagens_recebidas)

        email = intent.getStringExtra("EMAIL") ?: ""

        listViewMensagens = findViewById(R.id.listViewMensagens)
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mensagens)
        listViewMensagens.adapter = adapter

        carregarMensagens()
    }

    private fun carregarMensagens() {
        // Para obter mensagens, precisamos de um localNome. Vamos listar locais primeiro?
        // Simplificando: vamos chamar receberMensagem para um local específico (ex: "Mercado").
        // Mas o ideal seria o utilizador escolher um local. Por agora, usamos um local fixo se existir.
        val localNome = "Mercado" // ou pode vir de um Spinner
        val xml = """
            <email>${escapeXml(email)}</email>
            <localNome>${escapeXml(localNome)}</localNome>
        """.trimIndent()

        SoapClient.callSoapOperation("receberMensagem", xml,
            callback = { response ->
                val msgs = extrairMensagens(response)
                runOnUiThread {
                    mensagens.clear()
                    mensagens.addAll(msgs)
                    adapter.notifyDataSetChanged()
                    if (msgs.isEmpty()) {
                        Toast.makeText(this, "Nenhuma mensagem recebida", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            error = {
                runOnUiThread {
                    Toast.makeText(this, "Erro ao carregar mensagens: ${it.message}", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun extrairMensagens(xml: String): List<String> {
        val lista = mutableListOf<String>()
        val factory = XmlPullParserFactory.newInstance()
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))
        var eventType = parser.eventType
        var insideReturn = false
        while (eventType != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                org.xmlpull.v1.XmlPullParser.START_TAG -> {
                    if (parser.name == "return") insideReturn = true
                    if (insideReturn && parser.name == "conteudo") {
                        lista.add(parser.nextText())
                    }
                }
                org.xmlpull.v1.XmlPullParser.END_TAG -> {
                    if (parser.name == "return") insideReturn = false
                }
            }
            eventType = parser.next()
        }
        return lista
    }

    private fun escapeXml(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

    companion object {
        fun newIntent(context: Context, email: String): Intent {
            return Intent(context, MensagensRecebidasActivity::class.java).putExtra("EMAIL", email)
        }
    }
}