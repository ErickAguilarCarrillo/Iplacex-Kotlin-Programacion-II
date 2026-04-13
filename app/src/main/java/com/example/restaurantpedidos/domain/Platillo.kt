package com.example.restaurantpedidos.domain

data class Platillo(
    val id: String,
    val nombre: String,
    val categoria: String,
    val precio: Int,
    val nombreImagen: String
)
