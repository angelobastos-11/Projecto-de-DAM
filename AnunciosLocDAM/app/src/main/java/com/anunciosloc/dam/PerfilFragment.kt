package com.anunciosloc.dam

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.anunciosloc.dam.adapters.TransacoesAdapter
import com.anunciosloc.dam.models.TransacaoItem
import com.anunciosloc.dam.network.SoapClient
import de.hdodenhof.circleimageview.CircleImageView
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader

class PerfilFragment : Fragment() {

    private lateinit var tvNome: TextView
    private lateinit var tvCurso: TextView
    private lateinit var tvSaldo: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvProgressoPercent: TextView
    private lateinit var btnRegistrar: Button
    private lateinit var btnConfiguracoes: Button
    private lateinit var btnSair: Button
    private lateinit var rvTransacoes: RecyclerView
    private lateinit var ivAvatar: CircleImageView

    private val transacoesList = mutableListOf<TransacaoItem>()
    private var saldoAtual = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return try {
            inflater.inflate(R.layout.fragment_perfil, container, false)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Erro ao carregar perfil: ${e.message}", Toast.LENGTH_LONG).show()
            View(requireContext()) // retorna uma view vazia para evitar crash
        }
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
        tvNome = view.findViewById(R.id.tvNome)
        tvCurso = view.findViewById(R.id.tvCurso)
        tvSaldo = view.findViewById(R.id.tvSaldo)
        progressBar = view.findViewById(R.id.progressBar)
        tvProgressoPercent = view.findViewById(R.id.tvProgressoPercent)
        btnRegistrar = view.findViewById(R.id.btnRegistrar)
        btnConfiguracoes = view.findViewById(R.id.btnConfiguracoes)
        btnSair = view.findViewById(R.id.btnSair)
        rvTransacoes = view.findViewById(R.id.rvTransacoes)
        ivAvatar = view.findViewById(R.id.ivAvatar)

        rvTransacoes.layoutManager = LinearLayoutManager(requireContext())

        val email = (activity as? DashboardActivity)?.getEmail() ?: ""
        val nome = email.substringBefore("@")
        tvNome.text = capitalizarNome(nome)
        tvCurso.text = "Estudante de Engenharia Informática"

        carregarSaldo()
        carregarExtrato()

        // Sair
        btnSair.setOnClickListener {
            // Limpar sessão usando SharedPreferences
            val sessionManager = SessionManager(requireContext())
            sessionManager.limparSessao()

            // Navegar para o Login
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        btnRegistrar.setOnClickListener {
            Toast.makeText(requireContext(), "Registo de ponto (simulado)", Toast.LENGTH_SHORT).show()
        }

        btnConfiguracoes.setOnClickListener {
            Toast.makeText(requireContext(), "Configurações (em breve)", Toast.LENGTH_SHORT).show()
        }

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Erro: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun carregarSaldo() {
        val email = (activity as? DashboardActivity)?.getEmail() ?: return
        val xml = "<email>$email</email>"
        SoapClient.callSoapOperation("consultarSaldo", xml,
            callback = { response ->
                val saldo = extractSaldo(response).toIntOrNull() ?: 0
                saldoAtual = saldo
                requireActivity().runOnUiThread {
                    tvSaldo.text = "$saldo"
                    val progresso = (saldo % 1000).coerceAtMost(1000)
                    progressBar.progress = progresso
                    tvProgressoPercent.text = "$progresso%"
                }
            },
            error = {
                requireActivity().runOnUiThread {
                    tvSaldo.text = "0"
                }
            }
        )
    }

    private fun carregarExtrato() {
        // Simulação de transações (depois pode vir do backend)
        transacoesList.addAll(listOf(
            TransacaoItem("Voucher Refatório Central", "Outros, às 12:30", -500, "12:30"),
            TransacaoItem("Assistência Virtualizada", "15 Out 2023", 48, "15 Out 2023"),
            TransacaoItem("Cota de Imprensa (50g)", "12 Out 2023", -360, "12 Out 2023")
        ))
        rvTransacoes.adapter = TransacoesAdapter(transacoesList)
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

    private fun capitalizarNome(nome: String): String {
        if (nome.isBlank()) return nome
        return nome.split(" ").joinToString(" ") { palavra ->
            if (palavra.isNotEmpty()) {
                palavra.substring(0, 1).uppercase() + palavra.substring(1).lowercase()
            } else {
                palavra
            }
        }
    }
}