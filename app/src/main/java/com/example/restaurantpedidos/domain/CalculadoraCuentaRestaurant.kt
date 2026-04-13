package com.example.restaurantpedidos.domain

class CalculadoraCuentaRestaurant {
    private val menuInicial = listOf(
        Platillo(
            id = "pastel_choclo",
            nombre = "Pastel de Choclo",
            categoria = "Pastel de Choclo",
            precio = 12000,
            nombreImagen = "pastel_de_choclo"
        ),
        Platillo(
            id = "cazuela_vacuno",
            nombre = "Cazuela de Vacuno",
            categoria = "cazuela de vacuno",
            precio = 10000,
            nombreImagen = "cazuela_de_vacuno"
        ),
        Platillo(
            id = "empanadas_pino",
            nombre = "Empanadas de Pino",
            categoria = "Empanadas Pino",
            precio = 9500,
            nombreImagen = "empanadas_pino"
        ),
        Platillo(
            id = "carne_mechada_pure",
            nombre = "Carne Mechada con Pure",
            categoria = "carnemechadaconpure",
            precio = 13500,
            nombreImagen = "carne_mechada_con_pure"
        ),
        Platillo(
            id = "humita",
            nombre = "Humita",
            categoria = "humita",
            precio = 9900,
            nombreImagen = "humita"
        ),
        Platillo(
            id = "pescado_frito_romero",
            nombre = "Pescado Frito con Papas al Romero",
            categoria = "pescadofritoconpapasalromero",
            precio = 14500,
            nombreImagen = "pescado_frito_con_papas_al_romero"
        )
    )
    private val porcentajePropina = 0.10
    private data class ConsumoPlatillo(val platillo: Platillo, val cantidad: Int)

    fun obtenerMenuInicial(): List<Platillo> = menuInicial

    fun calcularCuenta(cantidadesPorPlatillo: Map<String, Int>, incluirPropina: Boolean): ResumenCuenta {
        val consumosMesa = menuInicial.map { platillo ->
            ConsumoPlatillo(
                platillo = platillo,
                cantidad = (cantidadesPorPlatillo[platillo.id] ?: 0).coerceAtLeast(0)
            )
        }

        val subtotalesPorPlatillo = consumosMesa.associate { consumo ->
            consumo.platillo.id to (consumo.cantidad * consumo.platillo.precio)
        }
        val totalSinPropina = consumosMesa.sumOf { consumo ->
            consumo.cantidad * consumo.platillo.precio
        }
        val montoPropina = if (incluirPropina) {
            (totalSinPropina * porcentajePropina).toInt()
        } else {
            0
        }
        val totalFinal = totalSinPropina + montoPropina

        return ResumenCuenta(
            subtotalesPorPlatillo = subtotalesPorPlatillo,
            totalSinPropina = totalSinPropina,
            montoPropina = montoPropina,
            totalFinal = totalFinal
        )
    }
}
