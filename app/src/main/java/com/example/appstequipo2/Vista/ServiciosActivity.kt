package com.example.appstequipo2.Vista

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appstequipo2.Adaptador.CategoriasAdaptador
import com.example.appstequipo2.Adaptador.ServiciosAdaptador
import com.example.appstequipo2.Modelo.dataCategoria
import com.example.appstequipo2.Modelo.dataServicio
import com.example.appstequipo2.Presentador.clsServicioPresentador
import com.example.appstequipo2.R
import android.widget.FrameLayout
import com.google.android.material.card.MaterialCardView

class ServiciosActivity : AppCompatActivity() {

    private lateinit var presenter: clsServicioPresentador
    private lateinit var tvGreeting: TextView
    private lateinit var tvAvatarInitial: TextView
    private lateinit var etSearchServicios: EditText
    private lateinit var tvTotalServicios: TextView
    private lateinit var rvCategoriasServicios: RecyclerView
    private lateinit var rvServicios: RecyclerView
    private lateinit var adapterCategorias: CategoriasAdaptador
    private lateinit var adapterServicios: ServiciosAdaptador

    // Datos de sesión del usuario
    private var idUsuario = 0
    private var nombres = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_servicios)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvGreeting = findViewById(R.id.tvGreeting)
        tvAvatarInitial = findViewById(R.id.tvAvatarInitial)
        etSearchServicios = findViewById(R.id.etSearchServicios)
        tvTotalServicios = findViewById(R.id.tvTotalServicios)
        rvCategoriasServicios = findViewById(R.id.rvCategoriasServicios)
        rvServicios = findViewById(R.id.rvServicios)

        // Saludo con el primer nombre y la inicial
        idUsuario = intent.getIntExtra("ID_USUARIO", 0)
        nombres = intent.getStringExtra("NOMBRES") ?: ""
        val primerNombre = nombres.substringBefore(" ")
        tvGreeting.text = "Hola, $primerNombre"
        tvAvatarInitial.text = primerNombre.take(1).uppercase()

        // Categorías de servicios en fila deslizable
        rvCategoriasServicios.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        adapterCategorias = CategoriasAdaptador(emptyList()) { categoria ->
            seleccionarCategoria(categoria)
        }
        rvCategoriasServicios.adapter = adapterCategorias

        // Servicios en lista hacia abajo
        rvServicios.layoutManager = LinearLayoutManager(this)
        adapterServicios = ServiciosAdaptador(this, emptyList())
        rvServicios.adapter = adapterServicios

        presenter = clsServicioPresentador(this)
        configurarListeners()
        presenter.iniciar()
    }

    private fun configurarListeners() {
        // La lupa del teclado solo oculta el teclado
        etSearchServicios.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                ocultarTeclado()
                true
            } else {
                false
            }
        }

        // Filtra mientras escribe (la lista ya está en la app, no llama a la API)
        etSearchServicios.doAfterTextChanged { texto ->
            presenter.buscar(texto.toString().trim())
        }

        // --- NAVEGACIÓN DEL MENÚ INFERIOR ---
        // Inicio siempre está abajo de esta pantalla: solo cerramos esta
        findViewById<LinearLayout>(R.id.navInicio).setOnClickListener {
            finish()
        }

        findViewById<LinearLayout>(R.id.navSolicitudes).setOnClickListener {
            val intent = Intent(this, SolicitudesActivity::class.java)
            intent.putExtra("ID_USUARIO", idUsuario)
            intent.putExtra("NOMBRES", nombres)
            startActivity(intent)
            finish()   // cerramos esta para no apilar pantallas
        }

        findViewById<LinearLayout>(R.id.navSoporte).setOnClickListener {
            val intent = Intent(this, PreguntasFrecuentesActivity::class.java)
            intent.putExtra("ID_USUARIO", idUsuario)
            intent.putExtra("NOMBRES", nombres)
            startActivity(intent)
            finish()
        }

        findViewById<FrameLayout>(R.id.btnPerfilAvatar).setOnClickListener {
            val intent = Intent(this, MiCuentaActivity::class.java)
            intent.putExtra("ID_USUARIO", idUsuario)
            intent.putExtra("NOMBRES", nombres)
            startActivity(intent)
        }
    }

    private fun ocultarTeclado() {
        val teclado = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        teclado.hideSoftInputFromWindow(etSearchServicios.windowToken, 0)
    }

    // Los llaman los adaptadores
    fun seleccionarCategoria(categoria: dataCategoria) {
        presenter.seleccionarCategoria(categoria)
    }

    fun seleccionarServicio(servicio: dataServicio) {
        presenter.seleccionarServicio(servicio)
    }

    // Los llama el presentador
    fun mostrarCategorias(categorias: List<dataCategoria>) {
        adapterCategorias.actualizarLista(categorias)
    }

    fun mostrarServicios(servicios: List<dataServicio>) {
        adapterServicios.actualizarLista(servicios)
        actualizarTotal(servicios.size)
    }

    fun actualizarTotal(total: Int) {
        tvTotalServicios.text = if (total == 1) "1 servicio" else "$total servicios"
    }

    fun abrirSolicitarServicio(servicio: dataServicio) {
        val intent = Intent(this, SolicitarServicioActivity::class.java)
        intent.putExtra("ID_USUARIO", idUsuario)
        intent.putExtra("ID_SERVICIO", servicio.id_servicio)
        intent.putExtra("NOMBRE_SERVICIO", servicio.nombre)
        intent.putExtra("CATEGORIA_SERVICIO", servicio.categoria)
        startActivity(intent)
    }

    fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }
}