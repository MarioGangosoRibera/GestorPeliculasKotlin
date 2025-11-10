package com.example.gestorpeliculas

interface PeliculaListener {
    fun onEliminar(pos: Int)
    fun onMarcarFavorita(pos: Int)
}