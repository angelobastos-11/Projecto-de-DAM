package com.anunciosloc.dam

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.anunciosloc.dam.adapters.InfraestruturasAdapter
import com.anunciosloc.dam.models.InfraestruturaItem
import com.anunciosloc.dam.network.SoapClient
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader

class InfraFragment : Fragment() {

    private lateinit var rvInfraestruturas: RecyclerView
    private lateinit var tvSaldo: TextView
    private lateinit var adapter: InfraestruturasAdapter
    private val infraItems = mutableListOf<InfraestruturaItem>()
    private var currentLocation: Location? = null
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.infra_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvSaldo = view.findViewById(R.id.tvSaldo)
        rvInfraestruturas = view.findViewById(R.id.rvInfraestruturas)
        rvInfraestruturas.layoutManager = LinearLayoutManager(requireContext())

        adapter = InfraestruturasAdapter(
            infraItems,
            onConnectClick = { item -> conectar(item.id) },
            onDisconnectClick = { item -> desconectar(item.id) },
            onItemClick = { item ->
                val intent = Intent(requireContext(), InfraDetalheActivity::class.java)
                intent.putExtra("infra", item)
                intent.putExtra("EMAIL", (activity as? DashboardActivity)?.getEmail() ?: "")
                startActivity(intent)
            }
        )
        rvInfraestruturas.adapter = adapter

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        carregarSaldo()
        obterLocalizacaoEInfraestruturas()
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
                    tvSaldo.text = "Erro"
                }
            }
        )
    }

    private fun obterLocalizacaoEInfraestruturas() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 100)
            return
        }
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            currentLocation = location
            carregarInfraestruturas()
        }
    }

    private fun carregarInfraestruturas() {
        val lat = currentLocation?.latitude ?: -8.8383
        val lon = currentLocation?.longitude ?: 13.2344
        val xml = "<lat>$lat</lat><lon>$lon</lon><k>10</k>"
        SoapClient.callSoapOperation("listarInfraestruturas", xml,
            callback = { response ->
                val infraList = parseInfraestruturas(response)
                requireActivity().runOnUiThread {
                    infraItems.clear()
                    infraItems.addAll(infraList)
                    adapter.notifyDataSetChanged()
                }
            },
            error = {
                requireActivity().runOnUiThread {
                    Toast.makeText(requireContext(), "Erro ao carregar infraestruturas", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun parseInfraestruturas(xml: String): List<InfraestruturaItem> {
        val lista = mutableListOf<InfraestruturaItem>()
        try {
            val returnContent = extractReturnContent(xml)
            if (returnContent.isBlank()) return emptyList()
            val unescaped = returnContent.replace("&lt;", "<").replace("&gt;", ">")

            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            parser.setInput(StringReader(unescaped))

            var eventType = parser.eventType
            var currentId = ""
            var currentNome = ""
            var currentCapacidade = 0
            var currentConexoes = 0
            var currentAnuncios = 0
            var currentPremio = 0
            var insideItem = false

            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        when (parser.name) {
                            "item", "infra" -> insideItem = true
                            "id" -> if (insideItem) currentId = parser.nextText()
                            "nome" -> if (insideItem) currentNome = parser.nextText()
                            "capacidade" -> if (insideItem) currentCapacidade = parser.nextText().toIntOrNull() ?: 0
                            "conexoesAtuais" -> if (insideItem) currentConexoes = parser.nextText().toIntOrNull() ?: 0
                            "totalAnuncios" -> if (insideItem) currentAnuncios = parser.nextText().toIntOrNull() ?: 0
                            "premioEntrega" -> if (insideItem) currentPremio = parser.nextText().toIntOrNull() ?: 0
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        if (parser.name == "item" || parser.name == "infra") {
                            val item = InfraestruturaItem(
                                id = currentId,
                                nome = currentNome,
                                capacidade = currentCapacidade,
                                conexoesAtuais = currentConexoes,
                                totalAnuncios = currentAnuncios,
                                fotoResId = getFotoResId(currentNome),
                                premioEntrega = currentPremio,
                                conectado = false
                            )
                            lista.add(item)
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

    private fun getFotoResId(nome: String): Int {
        return when {
            nome.contains("Largo", ignoreCase = true) -> R.drawable.largo_independencia
            nome.contains("Belas", ignoreCase = true) -> R.drawable.belas_shopping
            nome.contains("Ginásio", ignoreCase = true) -> R.drawable.ginasio
            else -> R.drawable.logo_app
        }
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

  /*  private fun conectar(infraId: String) {
        val email = (activity as? DashboardActivity)?.getEmail() ?: return
        val xml = "<email>$email</email><infraId>$infraId</infraId>"
        SoapClient.callSoapOperation("conectarUtilizador", xml,
            callback = {
                carregarInfraestruturas()
                carregarSaldo()
            },
            error = { /* tratar erro */ }
        )
    }*/

    private fun conectar(infraId: String) {
        val email = (activity as? DashboardActivity)?.getEmail() ?: return
        val xml = "<email>$email</email><infraId>$infraId</infraId>"
        SoapClient.callSoapOperation("conectarUtilizador", xml,
            callback = {
                carregarInfraestruturas()
                carregarSaldo()
            },
            error = {
                requireActivity().runOnUiThread {
                    Toast.makeText(requireContext(), "Erro ao conectar: ${it.message}", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun desconectar(infraId: String) {
        val email = (activity as? DashboardActivity)?.getEmail() ?: return
        val xml = "<email>$email</email><infraId>$infraId</infraId>"
        SoapClient.callSoapOperation("desconectarUtilizador", xml,
            callback = {
                carregarInfraestruturas()
                carregarSaldo()
            },
            error = { /* tratar erro */ }
        )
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