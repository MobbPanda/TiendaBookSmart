package org.example
import kotlinx.coroutines.delay

// Se define como object ya que no se necesita crear múltiples instancias
object GestorPrestamo {

    fun inicializarCatalogo(): List<Libro> = listOf(
        LibroFisico("El senior de los anillos", "J.R.R. Tolkien", 11990, 7, esReferencia = false),
        LibroFisico("Harry Potter: Las reliquias de la muerte", "J.K. Rowling", 14990, 0, esReferencia = true),
        LibroDigital("Cien anios de soledad", "Gabriel Garcia Marquez", 8990, 10, drm = true),
        LibroDigital("Don Quijote de la mancha", "Miguel de Cervantes Saveedra", 10990, 10, drm = false)
    )

    // Acá se simula el proceso del prestamo de un libro
    suspend fun procesarPrestamo(libro: Libro): EstadoPrestamo {
        return if (!libro.esPrestable) {
            EstadoPrestamo.Error("El libro '${libro.titulo}' no se puede prestar.")
        } else {
            delay(3000) // espera 3 segundos
            EstadoPrestamo.EnPrestamo
        }
    }

    fun aplicarDescuento(subtotal: Int, tipoUsuario: String): Int {
        val descuento = when (tipoUsuario.lowercase()) {
            "estudiante" -> 0.10
            "docente" -> 0.15
            else -> 0.0
        }
        return (subtotal * (1 - descuento)).toInt()
    }

    fun calcularMulta(libro: Libro, diasRetraso: Int): Int {
        return if (diasRetraso > 0) {
            val multaPorDia = 500
            diasRetraso * multaPorDia
        } else 0
    }

    fun generarReporte(librosPrestados: List<Libro>) {
        println("Reporte de los libros prestados:")
        // Filtra los libros que sí se pueden prestar y muestra la descripción correspondiente
        librosPrestados
            .filter { it.esPrestable }
            .map { it.descripcion() }
            .forEach { println(it) }

        val total = librosPrestados.sumOf { it.costoFinal() }
        println("Total sin descuentos: $total")
    }
}