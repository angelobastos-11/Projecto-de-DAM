package com.anunciosloc.dam

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.anunciosloc.dam.network.SoapClient
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader

class LoginActivity : AppCompatActivity() {

    private lateinit var editEmail: EditText
    private lateinit var btnLogin: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        try {
            super.onCreate(savedInstanceState)
            setContentView(R.layout.activity_login)

            editEmail = findViewById(R.id.editEmail)
            btnLogin = findViewById(R.id.btnLogin)

            btnLogin.setOnClickListener {
                val email = editEmail.text.toString().trim()
                if (email.isEmpty()) {
                    Toast.makeText(this, "Introduza o seu e-mail", Toast.LENGTH_SHORT).show()
                } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(this, "E-mail inválido", Toast.LENGTH_SHORT).show()
                } else {
                    ativarUtilizador(email)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Erro: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun ativarUtilizador(email: String) {
        btnLogin.isEnabled = false
        val xml = "<email>${escapeXml(email)}</email>"

        SoapClient.callSoapOperation("ativarUtilizador", xml,
            callback = { response ->
                val mensagem = extractReturnMessage(response)
                runOnUiThread {
                    btnLogin.isEnabled = true
                    Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show()
                    if (mensagem.contains("sucesso", ignoreCase = true)
                        || mensagem.contains("activado", ignoreCase = true)
                        || mensagem.contains("ativado", ignoreCase = true)) {
                        startActivity(DashboardActivity.newIntent(this, email))
                        finish()
                    }
                }
            },
            error = {
                runOnUiThread {
                    btnLogin.isEnabled = true
                    Toast.makeText(this, "Erro: ${it.message}", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun extractReturnMessage(xml: String): String {
        return try {
            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            parser.setInput(StringReader(xml))
            var eventType = parser.eventType
            while (eventType != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
                if (eventType == org.xmlpull.v1.XmlPullParser.START_TAG && parser.name == "return") {
                    return parser.nextText()
                }
                eventType = parser.next()
            }
            "Resposta desconhecida"
        } catch (e: Exception) {
            "Erro ao processar resposta"
        }
    }

    private fun escapeXml(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
}
