package com.example.appstequipo2.Vista

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.appstequipo2.Presentador.clsRecuperarPasswordPresentador
import com.example.appstequipo2.R

class RecuperarContrasena : AppCompatActivity() {
    private lateinit var presenter: clsRecuperarPasswordPresentador
    private lateinit var tvTituloRecuperar: TextView
    private lateinit var tvSubtituloRecuperar: TextView
    private lateinit var etCorreoRecuperar: EditText
    private lateinit var btnBuscarCuenta: Button
    private lateinit var layoutPaso2: LinearLayout
    private lateinit var tvPreguntaSecreta: TextView
    private lateinit var etRespuestaRecuperar: EditText
    private lateinit var etPasswordNueva: EditText
    private lateinit var etConfirmarPassword: EditText
    private lateinit var btnCambiarPassword: Button
    private lateinit var tvVolverLogin: TextView

    // true = se abrió desde Mi cuenta para cambiar la contraseña (ya hay sesión)
    private var desdePerfil = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_recuperar_contrasena)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvTituloRecuperar = findViewById(R.id.tvTituloRecuperar)
        tvSubtituloRecuperar = findViewById(R.id.tvSubtituloRecuperar)
        etCorreoRecuperar = findViewById(R.id.etCorreoRecuperar)
        btnBuscarCuenta = findViewById(R.id.btnBuscarCuenta)
        layoutPaso2 = findViewById(R.id.layoutPaso2)
        tvPreguntaSecreta = findViewById(R.id.tvPreguntaSecreta)
        etRespuestaRecuperar = findViewById(R.id.etRespuestaRecuperar)
        etPasswordNueva = findViewById(R.id.etPasswordNueva)
        etConfirmarPassword = findViewById(R.id.etConfirmarPassword)
        btnCambiarPassword = findViewById(R.id.btnCambiarPassword)
        tvVolverLogin = findViewById(R.id.tvVolverLogin)

        // Si ya había escrito su correo (login) o viene de Mi cuenta, aparece aquí
        val correo = intent.getStringExtra("CORREO") ?: ""
        etCorreoRecuperar.setText(correo)

        presenter = clsRecuperarPasswordPresentador(this)
        configurarListeners()

        // Desde Mi cuenta: mismos pasos, otros textos, y busca la pregunta sola
        desdePerfil = intent.getBooleanExtra("DESDE_PERFIL", false)
        if (desdePerfil) {
            tvTituloRecuperar.text = "Cambiar contraseña"
            tvSubtituloRecuperar.text = "Responde tu pregunta secreta y escribe tu contraseña nueva."
            tvVolverLogin.text = "Cancelar"
            presenter.buscarCuenta(correo)
        }
    }

    private fun configurarListeners() {
        btnBuscarCuenta.setOnClickListener {
            presenter.buscarCuenta(etCorreoRecuperar.text.toString().trim())
        }

        btnCambiarPassword.setOnClickListener {
            presenter.cambiarPassword(
                etCorreoRecuperar.text.toString().trim(),
                etRespuestaRecuperar.text.toString().trim(),
                etPasswordNueva.text.toString(),
                etConfirmarPassword.text.toString()
            )
        }

        tvVolverLogin.setOnClickListener {
            if (desdePerfil) {
                finish()   // regresa a Mi cuenta
            } else {
                presenter.irALogin(etCorreoRecuperar.text.toString().trim())
            }
        }
    }

    // Los llama el presentador
    fun mostrarPaso2(pregunta: String) {
        tvPreguntaSecreta.text = pregunta
        layoutPaso2.visibility = View.VISIBLE
        btnBuscarCuenta.visibility = View.GONE
        // Se bloquea el correo para que la respuesta sea de esa misma cuenta
        etCorreoRecuperar.isEnabled = false
        etRespuestaRecuperar.requestFocus()
    }

    fun mostrarCargandoBusqueda(cargando: Boolean) {
        btnBuscarCuenta.isEnabled = !cargando
        btnBuscarCuenta.text = if (cargando) "Buscando..." else "Continuar"
    }

    fun mostrarCargandoCambio(cargando: Boolean) {
        btnCambiarPassword.isEnabled = !cargando
        btnCambiarPassword.text = if (cargando) "Guardando..." else "Cambiar contraseña"
    }

    fun passwordCambiada(mensaje: String, correo: String) {
        AlertDialog.Builder(this)
            .setTitle("Contraseña actualizada")
            .setMessage(mensaje)
            .setCancelable(false)
            .setPositiveButton("Aceptar") { _, _ ->
                // Desde Mi cuenta se queda con su sesión; si la olvidó, va al login
                if (desdePerfil) finish() else abrirLogin(correo)
            }
            .show()
    }

    // Abre el login con el correo ya escrito y cierra esta pantalla
    fun abrirLogin(correo: String) {
        val intent = Intent(this, LoginActivity::class.java)
        intent.putExtra("CORREO", correo)
        startActivity(intent)
        finish()
    }

    fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }
}