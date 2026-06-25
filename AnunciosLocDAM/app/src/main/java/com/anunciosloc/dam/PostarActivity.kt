package com.anunciosloc.dam

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.anunciosloc.dam.network.SoapClient
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader

class PostarActivity : AppCompatActivity() {

    private lateinit var editConteudo: EditText
    private lateinit var spinnerLocais: Spinner
    private lateinit var btnPublicar: Button

    private lateinit var email: String
    private lateinit var locaisList: List<Pair<String, String>> // nome -> infraId (ou nome do local)
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_postar)

        email = intent.getStringExtra("EMAIL") ?: ""

        editConteudo = findViewById(R.id.editConteudo)
        spinnerLocais = findViewById(R.id.spinnerLocais)
        btnPublicar = findViewById(R.id.btnPublicar)

        carregarLocais()

        btnPublicar.setOnClickListener {
            val conteudo = editConteudo.text.toString().trim()
            if (conteudo.isEmpty()) {
                Toast.makeText(this, "Escreva o anúncio", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val localSelecionado = locaisList[spinnerLocais.selectedItemPosition]
            publicarMensagem(conteudo, localSelecionado.first)
        }
    }

    private fun carregarLocais() {

        locaisList = listOf(
            "Mercado" to "Mercado",
            "Shopping" to "Shopping"
        )
        adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, locaisList.map { it.first })
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerLocais.adapter = adapter
    }

    private fun publicarMensagem(conteudo: String, localNome: String) {
        val xml = """
            <email>${escapeXml(email)}</email>
            <localNome>${escapeXml(localNome)}</localNome>
            <conteudo>${escapeXml(conteudo)}</conteudo>
        """.trimIndent()
        SoapClient.callSoapOperation("postarMensagem", xml,
            callback = {
                runOnUiThread {
                    Toast.makeText(this, "Anúncio publicado!", Toast.LENGTH_SHORT).show()
                    finish()
                }
            },
            error = {
                runOnUiThread {
                    Toast.makeText(this, "Erro: ${it.message}", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun escapeXml(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

    companion object {
        fun newIntent(context: Context, email: String): Intent {
            return Intent(context, PostarActivity::class.java).putExtra("EMAIL", email)
        }
    }
}