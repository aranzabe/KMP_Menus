package com.example.menus.helpers

class AccionesMenu {
    var sumar: () -> Unit = {}
    var restar: () -> Unit = {}
    var multiplicar: () -> Unit = {}
    var dividir: () -> Unit = {}
    var cerrarSesion: () -> Unit = {}
    var salir: () -> Unit = {}
}

object TextosMenu {
    const val SUMAR = "Sumar"
    const val RESTAR = "Restar"
    const val MULTIPLICAR = "Multiplicar"
    const val DIVIDIR = "Dividir"
    const val CERRAR_SESION = "Cerrar sesión"
    const val SALIR = "Salir"
}