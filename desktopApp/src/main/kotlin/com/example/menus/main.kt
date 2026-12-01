package com.example.menus

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.menus.helpers.MenuActions
import com.example.menus.helpers.OperationType

fun main() {
    System.setProperty("apple.laf.useScreenMenuBar", "true")
    System.setProperty("apple.awt.application.name", "Menus")

    application {
        var operationHandler: (OperationType) -> Unit = {}
        var logoutHandler: () -> Unit = {}
        var exitHandler: () -> Unit = { exitApplication() }

        Window(
            onCloseRequest = ::exitApplication,
            title = "Menus",
        ) {
            MenuBar {
                Menu("Operaciones") {
                    MenuActions.options.forEach { option ->
                        Item(
                            option.title,
                            onClick = { operationHandler(option.operation) },
                        )
                    }
                }
                Menu("Archivo") {
                    Item(
                        MenuActions.LOGOUT_TITLE,
                        onClick = { logoutHandler() },
                    )
                    Item(
                        MenuActions.EXIT_TITLE,
                        onClick = { exitHandler() },
                    )
                }
            }

            MaterialTheme {
                App(
                    onExit = ::exitApplication,
                    topBar = { onOperation, onLogout, onExit ->
                        operationHandler = onOperation
                        logoutHandler = onLogout
                        exitHandler = onExit
                    },
                )
            }
        }
    }
}
