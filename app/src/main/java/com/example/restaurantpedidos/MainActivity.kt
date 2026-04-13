package com.example.restaurantpedidos

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.example.restaurantpedidos.domain.CalculadoraCuentaRestaurant
import com.example.restaurantpedidos.domain.ResumenCuenta
import java.lang.Integer.max
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val formateadorMoneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"))
    private val calculadoraCuenta = CalculadoraCuentaRestaurant()
    private val menuInicial by lazy { calculadoraCuenta.obtenerMenuInicial() }
    private var ultimoResumen: ResumenCuenta? = null

    private lateinit var layoutPlatosContainer: LinearLayout
    private lateinit var switchPropina: Switch
    private lateinit var txtTotalSinPropina: TextView
    private lateinit var txtMontoPropina: TextView
    private lateinit var txtTotalConPropina: TextView
    private val filaViewsPorPlatilloId = mutableMapOf<String, FilaPlatilloViews>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        inicializarVistas()
        construirTablaDePlatos()
        configurarEventos()
        actualizarMontos()
    }

    private fun inicializarVistas() {
        layoutPlatosContainer = findViewById(R.id.layoutPlatosContainer)
        switchPropina = findViewById(R.id.switchPropina)
        txtTotalSinPropina = findViewById(R.id.textTotalSinPropina)
        txtMontoPropina = findViewById(R.id.textMontoPropina)
        txtTotalConPropina = findViewById(R.id.textTotalConPropina)
    }

    private fun construirTablaDePlatos() {
        layoutPlatosContainer.removeAllViews()
        filaViewsPorPlatilloId.clear()
        for (platillo in menuInicial) {
            val fila = layoutInflater.inflate(R.layout.item_platillo, layoutPlatosContainer, false)
            val imagePlatillo = fila.findViewById<ImageView>(R.id.imagePlatillo)
            val textNombrePlatillo = fila.findViewById<TextView>(R.id.textNombrePlatillo)
            val textCategoriaPlatillo = fila.findViewById<TextView>(R.id.textCategoriaPlatillo)
            val textPrecioPlatillo = fila.findViewById<TextView>(R.id.textPrecioPlatillo)
            val editCantidadPlatillo = fila.findViewById<EditText>(R.id.editCantidadPlatillo)
            val textSubtotalPlatillo = fila.findViewById<TextView>(R.id.textSubtotalPlatillo)

            val imageResId = resources.getIdentifier(platillo.nombreImagen, "drawable", packageName)
            imagePlatillo.setImageResource(if (imageResId == 0) R.drawable.logo else imageResId)
            textNombrePlatillo.text = platillo.nombre
            textCategoriaPlatillo.text = getString(R.string.formato_categoria, platillo.categoria)
            textPrecioPlatillo.text = getString(
                R.string.formato_precio,
                formateadorMoneda.format(platillo.precio)
            )

            editCantidadPlatillo.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                override fun afterTextChanged(s: Editable?) {
                    actualizarMontos()
                }
            })

            filaViewsPorPlatilloId[platillo.id] = FilaPlatilloViews(
                inputCantidad = editCantidadPlatillo,
                txtSubtotal = textSubtotalPlatillo
            )
            layoutPlatosContainer.addView(fila)
        }
    }

    private fun configurarEventos() {
        switchPropina.setOnCheckedChangeListener { _, _ ->
            actualizarMontos()
        }
    }

    private fun actualizarMontos() {
        val cantidadesPorPlatillo = menuInicial.associate { platillo ->
            val cantidadIngresada = filaViewsPorPlatilloId[platillo.id]
                ?.inputCantidad
                ?.text
                ?.toString()
                ?.toIntOrNull() ?: 0
            platillo.id to max(0, cantidadIngresada)
        }
        val resumen = calculadoraCuenta.calcularCuenta(cantidadesPorPlatillo, switchPropina.isChecked)
        if (resumen == ultimoResumen) return
        ultimoResumen = resumen

        actualizarSubtotalesPorFila(resumen)
        txtTotalSinPropina.text = formateadorMoneda.format(resumen.totalSinPropina)
        txtMontoPropina.text = formateadorMoneda.format(resumen.montoPropina)
        txtTotalConPropina.text = formateadorMoneda.format(resumen.totalFinal)
    }

    private fun actualizarSubtotalesPorFila(resumen: ResumenCuenta) {
        for (platillo in menuInicial) {
            val subtotal = resumen.subtotalesPorPlatillo[platillo.id] ?: 0
            filaViewsPorPlatilloId[platillo.id]?.txtSubtotal?.text = formateadorMoneda.format(subtotal)
        }
    }

    private data class FilaPlatilloViews(
        val inputCantidad: EditText,
        val txtSubtotal: TextView
    )
}
