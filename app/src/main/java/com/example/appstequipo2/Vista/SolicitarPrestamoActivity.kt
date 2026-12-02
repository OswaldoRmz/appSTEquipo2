package com.example.appstequipo2.Vista

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.example.appstequipo2.Adaptador.IconosAdaptador
import com.example.appstequipo2.Presentador.clsSolicitarPrestamoPresenter
import com.example.appstequipo2.R

class SolicitarPrestamoActivity : AppCompatActivity() {
    private lateinit var presenter: clsSolicitarPrestamoPresenter
    private lateinit var btnBack: ImageButton
    private lateinit var ivSelectedEquipment: ImageView
    private lateinit var ivFotoSeleccionado: ImageView
    private lateinit var tvSelectedName: TextView
    private lateinit var tvSelectedStatus: TextView
    private lateinit var tvSelectedDescription: TextView
    private lateinit var tvChangeEquipment: TextView
    private lateinit var etLoanReason: EditText
    private lateinit var btnContinue: Button

    // Datos que manda Inicio
    private var idUsuario = 0
    private var idEquipo = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_solicitar_prestamo)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnBack = findViewById(R.id.btnBack)
        ivSelectedEquipment = findViewById(R.id.ivSelectedEquipment)
        ivFotoSeleccionado = findViewById(R.id.ivFotoSeleccionado)
        tvSelectedName = findViewById(R.id.tvSelectedName)
        tvSelectedStatus = findViewById(R.id.tvSelectedStatus)
        tvSelectedDescription = findViewById(R.id.tvSelectedDescription)
        tvChangeEquipment = findViewById(R.id.tvChangeEquipment)
        etLoanReason = findViewById(R.id.etLoanReason)
        btnContinue = findViewById(R.id.btnContinue)

        idUsuario = intent.getIntExtra("ID_USUARIO", 0)
        idEquipo = intent.getIntExtra("ID_EQUIPO", 0)
        val nombre = intent.getStringExtra("NOMBRE_EQUIPO") ?: ""
        val codigo = intent.getStringExtra("CODIGO_EQUIPO") ?: ""
        val descripcion = intent.getStringExtra("DESCRIPCION_EQUIPO") ?: ""
        val imagenUrl = intent.getStringExtra("IMAGEN_EQUIPO") ?: ""
        val categoria = intent.getStringExtra("CATEGORIA_EQUIPO") ?: ""

        // Equipo seleccionado en Inicio
        tvSelectedName.text = nombre
        tvSelectedStatus.text = "$codigo · Disponible"
        tvSelectedDescription.text = descripcion.ifEmpty { "Sin descripción" }

        // Ícono de su categoría abajo y, encima, la foto que se subió en la web (si tiene)
        ivSelectedEquipment.setImageResource(IconosAdaptador.obtenerIcono(categoria))
        if (imagenUrl.isNotEmpty()) {
            Glide.with(this)
                .load(imagenUrl)
                .into(ivFotoSeleccionado)
        }

        presenter = clsSolicitarPrestamoPresenter(this)
        configurarListeners()
    }

    private fun configurarListeners() {
        // Regresar a Inicio para elegir otro equipo
        btnBack.setOnClickListener { finish() }
        tvChangeEquipment.setOnClickListener { finish() }

        // El cliente solo manda el motivo; la fecha y hora de devolución las asigna el administrador
        btnContinue.setOnClickListener {
            presenter.enviarSolicitud(
                idUsuario,
                idEquipo,
                etLoanReason.text.toString().trim()
            )
        }
    }

    // Los llama el presentador
    fun mostrarCargando(cargando: Boolean) {
        btnContinue.isEnabled = !cargando
        btnContinue.text = if (cargando) "Enviando..." else "Continuar"
    }

    fun solicitudEnviada(mensaje: String, folio: String) {
        // Aviso con el folio; al aceptar regresa a Inicio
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