package com.example.gestorpeliculas

data class Pelicula (
    var titulo: String,
    var anio: Int,
    var genero: String,
    var favorita: Boolean = false
)