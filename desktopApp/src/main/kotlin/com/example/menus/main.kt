package com.example.menus

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.menus.helpers.AccionesMenu
import com.example.menus.helpers.TextosMenu

fun main() {
    System.setProperty("apple.laf.useScreenMenuBar", "true")
    System.setProperty("apple.awt.application.name", "Menus")

    application {
        var accionesMenuActual = AccionesMenu()

        Window(
            onCloseRequest = ::exitApplication,
            title = "Menus",
        ) {
            MenuBar {
                Menu("Operaciones") {
                    Item(
                        TextosMenu.SUMAR,
                        onClick = {
                            accionesMenuActual.sumar()
                        },
                    )
                    Item(
                        TextosMenu.RESTAR,
                        onClick = {
                            accionesMenuActual.restar()
                        },
                    )
                    Item(
                        TextosMenu.MULTIPLICAR,
                        onClick = {
                            accionesMenuActual.multiplicar()
                        },
                    )
                    Item(
                        TextosMenu.DIVIDIR,
                        onClick = {
                            accionesMenuActual.dividir()
                        },
                    )
                }
                Menu("Archivo") {
                    Item(
                        TextosMenu.CERRAR_SESION,
                        onClick = {
                            accionesMenuActual.cerrarSesion()
                        },
                    )
                    Item(
                        TextosMenu.SALIR,
                        onClick = {
                            accionesMenuActual.salir()
                        },
                    )
                }
            }

            MaterialTheme {
                App(
                    onExit = ::exitApplication,
                    topBar = { accionesMenuRecibidas ->
                        accionesMenuActual = accionesMenuRecibidas
                    },
                )
            }
        }
    }
}
