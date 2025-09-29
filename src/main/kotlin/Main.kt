package org.example

import kotlinx.coroutines.runBlocking
import java.text.NumberFormat
import java.util.Locale

// Funcion para formatear a CLP
fun Int.toCLP(): String {
    val formato = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
    return formato.format(this)
}

fun main() = runBlocking {
    println("= SISTEMA BOOKSMART =")

    // Inicializar catalogo desde GestorPrestamo
    val catalogo = GestorPrestamo.inicializarCatalogo()

    println("\nCatalogo disponible:")
    catalogo.forEachIndexed { i, libro ->
        println("${i + 1}. ${libro.descripcion()} (${libro.costoFinal().toCLP()})")
    }

    // Seleccion de libros del usuario
    val seleccionados: List<Libro> = try {
        listOf(catalogo[0], catalogo[2])
    } catch (e: Exception) {
        println("Error al seleccionar los libros: ${e.message}")
        emptyList()
    }
    println("\nSeleccion de libros para prestamo: 1,3")

    // Tipo de usuario
    val tipoUsuario = "docente"
    println("Tipo de usuario: $tipoUsuario")

    // Validaciones de los prestamos de los libros
    println("\nValidando solicitud")
    seleccionados.forEachIndexed { i, libro ->
        if (!libro.esPrestable) {
            println("Libro #${i + 1} (${libro.titulo}) no se puede prestar")
        } else {
            println("Libro #${i + 1} (${libro.titulo}) Ok")
        }
    }

    // Se procesa prestamo con GestorPrestamo
    println("\nProcesando prestamo")
    val estado = try {
        if (seleccionados.isNotEmpty()) {
            GestorPrestamo.procesarPrestamo(seleccionados[0])
        } else {
            EstadoPrestamo.Error("No se selecciono ningun libro")
        }
    } catch (e: Exception) {
        println("Error al procesar el prestamo: ${e.message}")
        EstadoPrestamo.Error("Fallo en el prestamo")
    }

    // Se calcula el subtotal y aplica descuentos con GestorPrestamo
    val subtotal = seleccionados.sumOf { it.costoFinal() }
    val totalConDescuento = GestorPrestamo.aplicarDescuento(subtotal, tipoUsuario)

    // Se calcula multa con GestorPrestamo
    val diasRetraso = 0
    val multa = try {
        if (seleccionados.isNotEmpty()) {
            GestorPrestamo.calcularMulta(seleccionados[0], diasRetraso)
        } else 0
    } catch (e: Exception) {
        println("Error al calcular la multa: ${e.message}")
        0
    }

    // Se genera el reporte con GestorPrestamo
    println("\n= RESUMEN DEL PRESTAMO =")
    GestorPrestamo.generarReporte(seleccionados)
    println("Subtotal: ${subtotal.toCLP()}")
    println("Total con descuento ($tipoUsuario): ${totalConDescuento.toCLP()}")
    println("Multa por retraso ($diasRetraso dias): +${multa.toCLP()}")
    println("Total final: ${(totalConDescuento + multa).toCLP()}")

    println("\nEstado final: $estado")
    println("Tiempo estimado para retiro/activacion digital: 3 s.")
}