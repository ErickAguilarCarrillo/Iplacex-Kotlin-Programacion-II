package com.example.restaurantpedidos.domain

data class ResumenCuenta(
    val subtotalesPorPlatillo: Map<String, Int>,
    val totalSinPropina: Int,
    val montoPropina: Int,
    val totalFinal: Int
)
