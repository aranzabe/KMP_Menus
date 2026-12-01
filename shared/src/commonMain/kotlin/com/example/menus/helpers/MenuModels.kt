package com.example.menus.helpers

enum class OperationType {
    SUMA, RESTA, MULTIPLICACION, DIVISION
}

data class MenuOption(val id: String, val title: String, val operation: OperationType)

object MenuActions {
    val options = listOf(
        MenuOption("sumar", "Sumar", OperationType.SUMA),
        MenuOption("restar", "Restar", OperationType.RESTA),
        MenuOption("multiplicar", "Multiplicar", OperationType.MULTIPLICACION),
        MenuOption("dividir", "Dividir", OperationType.DIVISION),
    )
    const val LOGOUT_TITLE = "Cerrar sesión"
    const val EXIT_TITLE = "Salir"
}