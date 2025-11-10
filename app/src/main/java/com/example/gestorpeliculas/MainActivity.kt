package com.example.gestorpeliculas

import android.os.Bundle
import android.os.CountDownTimer
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gestorpeliculas.databinding.ActivityMainBinding

// 👇 Implementamos la interfaz PeliculaListener para recibir eventos del adapter (eliminar / marcar favorita)
class MainActivity : AppCompatActivity(), PeliculaListener {

    // 🔹 ViewBinding para acceder fácilmente a las vistas del layout
    private lateinit var binding: ActivityMainBinding

    // 🔹 Adaptador que gestionará los elementos del RecyclerView
    private lateinit var adapter: PeliculaAdapter

    // 🔹 Lista principal de películas
    private val listaPeliculas = mutableListOf<Pelicula>()

    // 🔹 Temporizador (para la promoción de cine)
    private var timer: CountDownTimer? = null

    // 🔹 Lista de géneros disponibles
    private val generos = listOf("Acción", "Comedia", "Drama", "Terror", "Ciencia Ficción")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Inicializamos el binding e inflamos el layout
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configuraciones iniciales
        configurarSpinners()
        configurarRecyclerView()
        configurarBotonAgregar()
        iniciarTemporizador()

        // Precargamos algunas películas de ejemplo
        precargarPeliculas()
        actualizarContadorFavoritas()
    }

    // -------------------------------------------------------------------------
    // 🔹 CONFIGURAR LOS SPINNERS (de género y filtro)
    // -------------------------------------------------------------------------
    private fun configurarSpinners() {
        // Adaptador de texto simple con los géneros disponibles
        val adaptadorGenero = ArrayAdapter(this, android.R.layout.simple_spinner_item, generos)
        adaptadorGenero.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        // Spinner para seleccionar género al crear película
        binding.spGenero.adapter = adaptadorGenero

        // Spinner para filtrar películas (añadimos la opción "Todos")
        binding.spFiltro.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            listOf("Todos") + generos
        )

        // Evento cuando el usuario selecciona un género en el filtro
        binding.spFiltro.setOnItemSelectedListener { _, _, _, _ ->
            val generoSeleccionado = binding.spFiltro.selectedItem.toString()
            filtrarPeliculas(generoSeleccionado)
        }
    }

    // 🔹 Extensión práctica para simplificar el uso de setOnItemSelectedListener
    private fun android.widget.Spinner.setOnItemSelectedListener(
        block: (parent: android.widget.AdapterView<*>, view: android.view.View?, position: Int, id: Long) -> Unit
    ) {
        this.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: android.widget.AdapterView<*>,
                view: android.view.View?,
                position: Int,
                id: Long
            ) {
                block(parent, view, position, id)
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>) {}
        }
    }

    // -------------------------------------------------------------------------
    // 🔹 CONFIGURAR RECYCLERVIEW
    // -------------------------------------------------------------------------
    private fun configurarRecyclerView() {
        adapter = PeliculaAdapter(listaPeliculas, this) // Pasamos el listener (MainActivity)
        binding.rvPeliculas.layoutManager = LinearLayoutManager(this)
        binding.rvPeliculas.adapter = adapter
    }

    // -------------------------------------------------------------------------
    // 🔹 CONFIGURAR BOTÓN "AGREGAR PELÍCULA"
    // -------------------------------------------------------------------------
    private fun configurarBotonAgregar() {
        binding.btnAgregar.setOnClickListener {
            val titulo = binding.etTitulo.text.toString().trim()
            val anioStr = binding.etAnio.text.toString().trim()
            val genero = binding.spGenero.selectedItem.toString()

            // Validaciones básicas
            if (titulo.isEmpty() || anioStr.isEmpty()) {
                mostrarToast("Introduce título y año")
                return@setOnClickListener
            }

            val anio = anioStr.toIntOrNull()
            if (anio == null || anio < 1900) {
                mostrarToast("Año no válido")
                return@setOnClickListener
            }

            // Creamos una nueva película y la añadimos al RecyclerView
            val nueva = Pelicula(titulo, anio, genero)
            adapter.agregar(nueva)

            // Limpiamos los campos del formulario
            limpiarCampos()

            // Actualizamos el contador de favoritas
            actualizarContadorFavoritas()
        }
    }

    // 🔹 Limpia los campos de texto y vuelve a enfocar el título
    private fun limpiarCampos() {
        binding.etTitulo.text?.clear()
        binding.etAnio.text?.clear()
        binding.etTitulo.requestFocus()
    }

    // -------------------------------------------------------------------------
    // 🔹 PRE-CARGAR ALGUNAS PELÍCULAS (al iniciar)
    // -------------------------------------------------------------------------
    private fun precargarPeliculas() {
        listaPeliculas.addAll(
            listOf(
                Pelicula("Inception", 2010, "Ciencia Ficción"),
                Pelicula("Titanic", 1997, "Drama"),
                Pelicula("The Batman", 2022, "Acción")
            )
        )
        adapter.notifyDataSetChanged()
    }

    // -------------------------------------------------------------------------
    // 🔹 FILTRAR LAS PELÍCULAS POR GÉNERO
    // -------------------------------------------------------------------------
    private fun filtrarPeliculas(genero: String) {
        // Si se elige "Todos", mostramos toda la lista
        val peliculas = if (genero == "Todos") {
            listaPeliculas
        } else {
            // Filtramos usando una función de orden superior (filter)
            listaPeliculas.filter { it.genero == genero }
        }
        adapter.actualizarLista(peliculas)
        actualizarContadorFavoritas()
    }

    // -------------------------------------------------------------------------
    // 🔹 TEMPORIZADOR DE PROMOCIÓN (CountDownTimer)
    // -------------------------------------------------------------------------
    private fun iniciarTemporizador() {
        // 3 minutos (180000 ms) con actualización cada segundo (1000 ms)
        timer = object : CountDownTimer(3 * 60 * 1000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                // Calculamos minutos y segundos restantes
                val minutos = (millisUntilFinished / 1000) / 60
                val segundos = (millisUntilFinished / 1000) % 60
                // Mostramos el tiempo en formato "m:ss"
                binding.tvTimer.text = "Promoción: %d:%02d".format(minutos, segundos)
            }

            override fun onFinish() {
                // Al terminar, mostramos mensaje final
                binding.tvTimer.text = "🎟️ Promoción finalizada"
                mostrarToast("La promoción ha terminado")
            }
        }.start() // Iniciamos el temporizador
    }

    // -------------------------------------------------------------------------
    // 🔹 IMPLEMENTACIÓN DE LA INTERFAZ PeliculaListener
    // -------------------------------------------------------------------------
    override fun onEliminar(pos: Int) {
        // Eliminamos la película y actualizamos la lista principal
        adapter.eliminar(pos)
        listaPeliculas.removeAt(pos)
        actualizarContadorFavoritas()
        mostrarToast("Película eliminada")
    }

    override fun onMarcarFavorita(pos: Int) {
        // Cada vez que marcamos/desmarcamos una favorita, actualizamos el contador
        actualizarContadorFavoritas()
    }

    // -------------------------------------------------------------------------
    // 🔹 FUNCIONES AUXILIARES
    // -------------------------------------------------------------------------

    // 🧮 Actualiza el número de películas favoritas
    private fun actualizarContadorFavoritas() {
        val totalFavoritas = adapter.obtenerPeliculas().count { it.favorita }
        binding.tvFiltro.text = "Favoritas: $totalFavoritas"
    }

    // 💬 Muestra un Toast (mensaje corto)
    private fun mostrarToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    // 🔹 Cancelar el temporizador si la Activity se destruye
    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }
}
