package com.example.gestorpeliculas

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.gestorpeliculas.databinding.ItemPeliculaBinding

class PeliculaAdapter(
    private var peliculas: MutableList<Pelicula>, // Lista de películas a mostrar
    private val listener: PeliculaListener         // Listener para manejar los clics (favorito / eliminar)
) : RecyclerView.Adapter<PeliculaAdapter.PeliculaViewHolder>() {

    // 🔹 Clase interna ViewHolder: contiene la referencia a los elementos de la vista (layout item_pelicula.xml)
    inner class PeliculaViewHolder(val binding: ItemPeliculaBinding) :
        RecyclerView.ViewHolder(binding.root)

    // 🔹 Se ejecuta cuando el RecyclerView necesita crear un nuevo "item" visual
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PeliculaViewHolder {
        // Inflamos (convertimos) el XML del ítem en una vista real usando ViewBinding
        val binding = ItemPeliculaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        // Devolvemos un nuevo ViewHolder con ese binding
        return PeliculaViewHolder(binding)
    }

    // 🔹 Se ejecuta cada vez que un elemento (película) debe mostrarse o actualizarse
    override fun onBindViewHolder(holder: PeliculaViewHolder, position: Int) {
        val pelicula = peliculas[position] // Obtenemos la película actual según su posición

        // Con el binding accedemos directamente a las vistas del layout item_pelicula.xml
        with(holder.binding) {
            tvTituloPelicula.text = pelicula.titulo
            tvAnio.text = pelicula.anio.toString()
            tvGenero.text = pelicula.genero

            // ✅ Mostrar icono de estrella según si es favorita o no
            if (pelicula.favorita) {
                btnFav.setImageResource(android.R.drawable.btn_star_big_on)  // Estrella llena (favorita)
            } else {
                btnFav.setImageResource(android.R.drawable.btn_star_big_off) // Estrella vacía (no favorita)
            }

            // ❤️ Al pulsar el botón de favorito, cambia el estado (de on/off)
            btnFav.setOnClickListener {
                pelicula.favorita = !pelicula.favorita               // Invertir el estado actual
                listener.onMarcarFavorita(position)                 // Notificamos el cambio a la Activity
                notifyItemChanged(position)                         // Actualizamos solo ese ítem visualmente
            }

            // 🗑️ Al pulsar el botón de eliminar, avisamos al listener (MainActivity)
            btnEliminar.setOnClickListener {
                listener.onEliminar(position)
            }
        }
    }

    // 🔹 Devuelve el número total de películas en la lista (cuántos ítems mostrar)
    override fun getItemCount(): Int = peliculas.size

    // -------------------------------------------------------------------------
    // 🔧 FUNCIONES AUXILIARES
    // -------------------------------------------------------------------------

    // ➕ Añadir una nueva película a la lista y actualizar la vista
    fun agregar(pelicula: Pelicula) {
        peliculas.add(pelicula)
        notifyItemInserted(peliculas.size - 1) // Notificar al RecyclerView que hay un nuevo elemento
    }

    // ➖ Eliminar una película de la lista según su posición
    fun eliminar(pos: Int) {
        if (pos in peliculas.indices) { // Comprobamos que la posición existe
            peliculas.removeAt(pos)
            notifyItemRemoved(pos)                     // Notificamos que se eliminó un ítem
            notifyItemRangeChanged(pos, peliculas.size) // Actualizamos las posiciones siguientes
        }
    }

    // 🔄 Reemplazar la lista completa (por ejemplo, al aplicar un filtro)
    fun actualizarLista(nuevaLista: List<Pelicula>) {
        peliculas = nuevaLista.toMutableList() // Reemplazamos por la nueva lista filtrada
        notifyDataSetChanged()                 // Indicamos que toda la lista ha cambiado
    }

    // 📋 Obtener la lista actual (por ejemplo, para contar favoritas)
    fun obtenerPeliculas(): MutableList<Pelicula> = peliculas
}
