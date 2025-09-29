package org.example

// Estados de los prestamos
sealed class EstadoPrestamo {
    object Pendiente : EstadoPrestamo()
    object EnPrestamo : EstadoPrestamo()
    object Devuelto : EstadoPrestamo()
    data class Error(val msg: String) : EstadoPrestamo() // Para el manejo de errores
}