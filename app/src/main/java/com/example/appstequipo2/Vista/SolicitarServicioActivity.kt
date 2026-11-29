package com.example.appstequipo2.Vista

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.appstequipo2.Presentador.clsSolicitarServicioPresentador
import com.example.appstequipo2.R
import com.google.android.material.button.MaterialButton

class SolicitarServicioActivity : AppCompatActivity() {
    private lateinit var presenter: clsSolicitarServicioPresentador
    private lateinit var btnRegresarServicio: ImageButton
    private lateinit var tvCategoriaSeleccionada: TextView
    private lateinit var tvServicioSeleccionado: TextView
    private lateinit var etEquipoReceptor: EditText
    private lateinit var etFallaReportada: EditText
    private lateinit var btnEnviarServicio: MaterialButton

    // Datos que manda la pantalla de Servicios
    private var idUsuario = 0
    private var idServicio = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_solicitar_servicio)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnRegresarServicio = findViewById(R.id.btnRegresarServicio)
        tvCategoriaSeleccionada = findViewById(R.id.tvCategoriaSeleccionada)
        tvServicioSeleccionado = findViewById(R.id.tvServicioSeleccionado)
        etEquipoReceptor = findViewById(R.id.etEquipoReceptor)
        etFallaReportada = findViewById(R.id.etFallaReportada)
        btnEnviarServicio = findViewById(R.id.btnEnviarServicio)

        // Servicio elegido en la pantalla anterior
        idUsuario = intent.getIntExtra("ID_USUARIO", 0)
        idServicio = intent.getIntExtra("ID_SERVICIO", 0)
        val nombreServicio = intent.getStringExtra("NOMBRE_SERVICIO") ?: "Servicio técnico"
        val categoriaServicio = intent.getStringExtra("CATEGORIA_SERVICIO") ?: "SOPORTE"
        tvCategoriaSeleccionada.text = categoriaServicio.uppercase()
        tvServicioSeleccionado.text = nombreServicio

        presenter = clsSolicitarServicioPresentador(this)
        configurarListeners()
    }

    private fun configurarListeners() {
        // Flecha de regresar
        btnRegresarServicio.setOnClickListener { finish() }

        // Botón verde de enviar
        btnEnviarServicio.setOnClickListener {
            presenter.enviarSolicitud(
                idUsuario,
                idServicio,
                etEquipoReceptor.text.toString().trim(),
                etFallaReportada.text.toString().trim()
            )
        }
    }

    // Los llama el presentador
    fun mostrarCargando(cargando: Boolean) {
        btnEnviarServicio.isEnabled = !cargando
        btnEnviarServicio.text = if (cargando) "Enviando..." else "Enviar solicitud de servicio"
    }

    fun ordenCreadaConExito(mensaje: String, folio: String) {
        // Aviso con el folio; al aceptar regresa a Servicios
        AlertDialog.Builder(this)
            .setTitle("Solicitud enviada")
            .setMessage("$mensaje\n\nTu folio es: $folio")
            .setCancelable(false)
            .setPositiveButton("Aceptar") { _, _ -> finish() }
            .show()
    }

    fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

}