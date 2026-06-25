package com.anunciosloc.dam

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.anunciosloc.dam.network.SoapClient
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader

class MapaFragment : Fragment() {

    private lateinit var mapView: MapView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.mapa_fragment, container, false)
        mapView = view.findViewById(R.id.mapView)
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Configurar osmdroid
        Configuration.getInstance().load(requireContext(), androidx.preference.PreferenceManager.getDefaultSharedPreferences(requireContext()))

        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        mapView.controller.setZoom(12.0)

        mapView.controller.setCenter(GeoPoint(-8.8383, 13.2344))

        carregarLocaisNoMapa()
    }

    private fun carregarLocaisNoMapa() {
        SoapClient.callSoapOperation("listarTodosLocais", "",
            callback = { response ->
                val locais = parseLocais(response)
                requireActivity().runOnUiThread {
                    for (local in locais) {
                        val marker = Marker(mapView)
                        marker.position = GeoPoint(local.latitude, local.longitude)
                        marker.title = local.nome
                        marker.subDescription = "Infra: ${local.infraestruturaId}"
                        mapView.overlays.add(marker)
                    }

                    mapView.invalidate()
                }
            },
            error = {
                requireActivity().runOnUiThread {
                    android.widget.Toast.makeText(requireContext(), "Erro ao carregar locais", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun parseLocais(xml: String): List<LocalMarker> {
        val locais = mutableListOf<LocalMarker>()
        try {

            val returnContent = extractReturnContent(xml)
            if (returnContent.isBlank()) return emptyList()


            val unescaped = returnContent
                .replace("&lt;", "<")
                .replace("&gt;", ">")


            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            parser.setInput(StringReader(unescaped))

            var eventType = parser.eventType
            var currentLocal: LocalMarker? = null

            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        when (parser.name) {
                            "local" -> currentLocal = LocalMarker()
                            "nome" -> currentLocal?.nome = parser.nextText()
                            "latitude" -> currentLocal?.latitude = parser.nextText().toDoubleOrNull() ?: 0.0
                            "longitude" -> currentLocal?.longitude = parser.nextText().toDoubleOrNull() ?: 0.0
                            "infraestruturaId" -> currentLocal?.infraestruturaId = parser.nextText()
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        if (parser.name == "local") {
                            currentLocal?.let { locais.add(it) }
                            currentLocal = null
                        }
                    }
                }
                eventType = parser.next()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("MapaFragment", "Erro ao parsear locais: ${e.message}")
        }
        return locais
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

    data class LocalMarker(var nome: String = "", var latitude: Double = 0.0, var longitude: Double = 0.0, var infraestruturaId: String = "")
}