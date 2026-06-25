package com.anunciosloc.dam

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.anunciosloc.dam.adapters.AnunciosAdapter
import com.anunciosloc.dam.models.AnuncioItem
import com.anunciosloc.dam.network.SoapClient
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader

class AnunciosFragment : Fragment() {

    private lateinit var rvAnuncios: RecyclerView
    private lateinit var tvSaldo: TextView
    private lateinit var etBusca: EditText
    private val anunciosList = mutableListOf<AnuncioItem>()
    private val anunciosFiltrados = mutableListOf<AnuncioItem>()
    private lateinit var adapter: AnunciosAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.anuncios_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvAnuncios = view.findViewById(R.id.rvAnuncios)
        tvSaldo = view.findViewById(R.id.tvSaldo)
        etBusca = view.findViewById(R.id.etBusca)

        rvAnuncios.layoutManager = LinearLayoutManager(requireContext())
        adapter = AnunciosAdapter(anunciosFiltrados)
        rvAnuncios.adapter = adapter

        carregarSaldo()
        carregarAnuncios()

        // Configurar filtro de pesquisa
        etBusca.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                filtrarAnuncios(s?.toString() ?: "")
            }
        })
    }

    private fun carregarSaldo() {
        val email = (activity as? DashboardActivity)?.getEmail() ?: return
        val xml = "<email>$email</email>"
        SoapClient.callSoapOperation("consultarSaldo", xml,
            callback = { response ->
                val saldo = extractSaldo(response)
                requireActivity().runOnUiThread {
                    tvSaldo.text = "$saldo pts"
                }
            },
            error = {
                requireActivity().runOnUiThread {
                    tvSaldo.text = "0 pts"
                }
            }
        )
    }

    private fun carregarAnuncios() {
        SoapClient.callSoapOperation("listarTodasMensagens", "",
            callback = { response ->
                val anuncios = parseAnuncios(response)
                requireActivity().runOnUiThread {
                    anunciosList.clear()
                    anunciosList.addAll(anuncios)
                    anunciosFiltrados.clear()
                    anunciosFiltrados.addAll(anunciosList)
                    adapter.notifyDataSetChanged()
                }
            },
            error = {
                requireActivity().runOnUiThread {
                    Toast.makeText(requireContext(), "Erro ao carregar anúncios", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun filtrarAnuncios(texto: String) {
        anunciosFiltrados.clear()
        if (texto.isEmpty()) {
            anunciosFiltrados.addAll(anunciosList)
        } else {
            val filtro = texto.lowercase()
            for (anuncio in anunciosList) {
                if (anuncio.conteudo.lowercase().contains(filtro) ||
                    anuncio.autorEmail.lowercase().contains(filtro) ||
                    anuncio.localNome.lowercase().contains(filtro)) {
                    anunciosFiltrados.add(anuncio)
                }
            }
        }
        adapter.notifyDataSetChanged()
    }

    private fun parseAnuncios(xml: String): List<AnuncioItem> {
        val lista = mutableListOf<AnuncioItem>()
        try {
            val returnContent = extractReturnContent(xml)
            if (returnContent.isBlank()) return emptyList()
            val unescaped = returnContent.replace("&lt;", "<").replace("&gt;", ">")

            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            parser.setInput(StringReader(unescaped))

            var eventType = parser.eventType
            var currentConteudo = ""
            var currentAutor = ""
            var currentLocal = ""
            var currentData = ""
            var currentPontos = 0
            var insideMensagem = false

            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        when (parser.name) {
                            "mensagem" -> insideMensagem = true
                            "conteudo" -> if (insideMensagem) currentConteudo = parser.nextText()
                            "autorEmail" -> if (insideMensagem) currentAutor = parser.nextText()
                            "localNome" -> if (insideMensagem) currentLocal = parser.nextText()
                            "dataPublicacao" -> if (insideMensagem) currentData = parser.nextText()
                            "pontosPremio" -> if (insideMensagem) currentPontos = parser.nextText().toIntOrNull() ?: 0
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        if (parser.name == "mensagem") {
                            lista.add(AnuncioItem(currentConteudo, currentAutor, currentLocal, currentData, currentPontos))
                            insideMensagem = false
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

    private fun extractSaldo(xml: String): String {
        return try {
            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            parser.setInput(StringReader(xml))
            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG && parser.name == "return") {
                    return parser.nextText()
                }
                eventType = parser.next()
            }
            "0"
        } catch (e: Exception) {
            "0"
        }
    }
}