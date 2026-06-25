package com.anunciosloc.dam

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import com.anunciosloc.dam.network.SoapClient
import com.google.android.material.navigation.NavigationView
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader

class DashboardActivity : AppCompatActivity() {

    private lateinit var tvEmail: TextView
    private lateinit var sidebarNav: NavigationView
    private var drawerLayout: DrawerLayout? = null
    private var drawerToggle: ActionBarDrawerToggle? = null

    private var email: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        email = intent.getStringExtra("EMAIL") ?: ""

        drawerLayout = findViewById(R.id.drawerLayout)
        sidebarNav = findViewById(R.id.sidebarNav)
        tvEmail = sidebarNav.getHeaderView(0).findViewById(R.id.tvEmail)

        tvEmail.text = "Bem-vindo(a), $email"

        setupDrawerIfNeeded()
        setupBackPressHandler()

        if (savedInstanceState == null) {
            loadFragment(MapaFragment())
            sidebarNav.menu.findItem(R.id.nav_mapa)?.isChecked = true
            updateToolbarTitle(R.id.nav_mapa)
        }

        sidebarNav.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_mapa -> {
                    Log.d("Dashboard", "Carregando MapaFragment")
                    loadFragment(MapaFragment())
                }
                R.id.nav_locais -> {
                    Log.d("Dashboard", "Carregando InfraFragment")
                    loadFragment(InfraFragment())
                }
                R.id.nav_publicar -> {
                    Log.d("Dashboard", "Carregando AnunciosFragment")
                    loadFragment(AnunciosFragment())
                }
                R.id.nav_perfil -> {
                    Log.d("Dashboard", "Carregando PerfilFragment")
                    loadFragment(PerfilFragment())
                }
                else -> return@setNavigationItemSelectedListener false
            }
            updateToolbarTitle(item.itemId)
            drawerLayout?.closeDrawer(GravityCompat.START)
            true
        }
    }

    private fun setupDrawerIfNeeded() {
        val toolbar = findViewById<Toolbar?>(R.id.toolbar) ?: return
        val drawer = drawerLayout ?: return

        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(true)

        drawerToggle = ActionBarDrawerToggle(
            this,
            drawer,
            toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        ).also { toggle ->
            drawer.addDrawerListener(toggle)
            toggle.syncState()
        }
    }

    private fun updateToolbarTitle(itemId: Int) {
        val toolbar = findViewById<Toolbar?>(R.id.toolbar) ?: return
        toolbar.title = when (itemId) {
            R.id.nav_mapa -> "Mapa"
            R.id.nav_locais -> "Infraestruturas"
            R.id.nav_publicar -> "Anúncios"
            R.id.nav_perfil -> "Perfil"
            else -> "AnunciosLoc"
        }
    }

    private fun setupBackPressHandler() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val drawer = drawerLayout
                if (drawer != null && drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START)
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    fun getEmail(): String = email

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, fragment)
            .commit()
    }

    private fun carregarSaldo() {
        val xml = "<email>${escapeXml(email)}</email>"
        SoapClient.callSoapOperation("consultarSaldo", xml,
            callback = { response ->
                val saldo = extractSaldo(response)
                runOnUiThread { /* saldo atualizado nos fragments */ }
            },
            error = { /* erro silencioso */ }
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
                    return parser.nextText().trim()
                }
                eventType = parser.next()
            }
            "0"
        } catch (e: Exception) {
            e.printStackTrace()
            "0"
        }
    }

    private fun escapeXml(s: String) = s.replace("&", "&amp;")

    companion object {
        fun newIntent(context: Context, email: String): Intent {
            return Intent(context, DashboardActivity::class.java).putExtra("EMAIL", email)
        }
    }
}
