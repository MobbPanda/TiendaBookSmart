package org.example

import kotlinx.coroutines.runBlocking
import java.text.NumberFormat
import java.util.Locale

// CLP
fun Int.toCLP(): String {
    val cl = Locale.Builder().setLanguage("es").setRegion("CL").build()
    val nf = NumberFormat.getCurrencyInstance(cl)
    return nf.format(this)
}

fun main() = runBlocking {
    val catalogo = GestorPrestamo.inicializarCatalogo()

    while (true) {
        println("\n=== GESTOR DE PRESTAMOS ===")
        println("1) Ver catalogo")
        println("2) Ver detalle de un libro")
        println("3) Prestar un libro")
        println("0) Salir")
        print("Opcion: ")

        val opcion = readlnOrNull()?.trim()

        when (opcion) {
            "1" -> listarCatalogo(catalogo)
            "2" -> verDetalle(catalogo)
            "3" -> prestarLibro(catalogo)
            "0" -> {
                println("Listo")
                break
            }
            null -> {
                println("\n(No hay entrada disponible. Saliendo)")
                break
            }
            else -> println("Opcion invalida")
        }
    }
}

// Acciones
private fun listarCatalogo(catalogo: List<Libro>) {
    println("\nCatalogo:")
    catalogo.forEachIndexed { i, l ->
        println("${i + 1}. ${l.titulo} — ${l.autor} — ${l.precioBase.toCLP()}")
    }
}

private fun verDetalle(catalogo: List<Libro>) {
    val idx = pedirIndice(catalogo) ?: return
    val l = catalogo[idx]
    println("\nDetalle del libro:")
    println("Titulo : ${l.titulo}")
    println("Autor  : ${l.autor}")
    println("Precio : ${l.precioBase.toCLP()}")
    when (l) {
        is LibroFisico -> println("Tipo: Fisico | Dias prestamo: ${l.diasPrestamo}")
        is LibroDigital -> println("Tipo: Digital")
        else -> Unit
    }
}

private suspend fun prestarLibro(catalogo: List<Libro>) {
    val idx = pedirIndice(catalogo) ?: return
    val l = catalogo[idx]
    println("Procesando prestamo de '${l.titulo}'...")
    val estado = GestorPrestamo.procesarPrestamo(l) // usa delay() adentro
    println("Resultado: $estado")
}

// Helpers
private fun pedirIndice(catalogo: List<Libro>): Int? {
    listarCatalogo(catalogo)
    print("Elige N de libro: ")
    val linea = readlnOrNull() ?: run {
        println("(No hay entrada. Cancelado.)")
        return null
    }
    val numero = linea.trim().toIntOrNull()
    val idx = if (numero != null && numero in 1..catalogo.size) numero - 1 else null
    if (idx == null) {
        println("Seleccion invalida")
        return null
    }
    return idx
}
