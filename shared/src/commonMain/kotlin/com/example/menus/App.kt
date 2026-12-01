package com.example.menus

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.menus.helpers.AccionesMenu
import com.example.menus.helpers.Rutas
import com.example.menus.screens.CalculatorViewModel
import com.example.menus.screens.PantallaCalculadora
import com.example.menus.screens.PantallaResultado

@Composable
fun App(
    onExit: () -> Unit = {},
    topBar: @Composable (accionesMenu: AccionesMenu) -> Unit = {},
) {
    val navController = rememberNavController()
    val calculadoraViewModel: CalculatorViewModel = viewModel { CalculatorViewModel() }
    var mostrarMensajeLogout by remember { mutableStateOf(false) }

    fun irAPantallaCalculadora() {
        val rutaActual = navController.currentBackStackEntry?.destination?.route
        if (rutaActual != Rutas.pantallaCalculadora) {
            navController.popBackStack(Rutas.pantallaCalculadora, inclusive = false)
        }
    }

    fun pulsarSumar() {
        mostrarMensajeLogout = false
        irAPantallaCalculadora()
        calculadoraViewModel.sumar()
    }

    fun pulsarRestar() {
        mostrarMensajeLogout = false
        irAPantallaCalculadora()
        calculadoraViewModel.restar()
    }

    fun pulsarMultiplicar() {
        mostrarMensajeLogout = false
        irAPantallaCalculadora()
        calculadoraViewModel.multiplicar()
    }

    fun pulsarDividir() {
        mostrarMensajeLogout = false
        irAPantallaCalculadora()
        calculadoraViewModel.dividir()
    }

    fun pulsarCerrarSesion() {
        calculadoraViewModel.onNumero1Change("")
        calculadoraViewModel.onNumero2Change("")
        mostrarMensajeLogout = true
        irAPantallaCalculadora()
    }

    fun pulsarSalir() {
        onExit()
    }

    val accionesMenu = remember { AccionesMenu() }
    accionesMenu.sumar = ::pulsarSumar
    accionesMenu.restar = ::pulsarRestar
    accionesMenu.multiplicar = ::pulsarMultiplicar
    accionesMenu.dividir = ::pulsarDividir
    accionesMenu.cerrarSesion = ::pulsarCerrarSesion
    accionesMenu.salir = ::pulsarSalir

    MaterialTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                topBar(accionesMenu)
            },
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                NavHost(
                    navController = navController,
                    startDestination = Rutas.pantallaCalculadora,
                ) {
                    composable(Rutas.pantallaCalculadora) {
                        PantallaCalculadora(
                            viewModel = calculadoraViewModel,
                            onNavigateToResult = {
                                mostrarMensajeLogout = false
                                navController.navigate(Rutas.pantallaResultado)
                            },
                        )
                    }
                    composable(Rutas.pantallaResultado) {
                        PantallaResultado(
                            viewModel = calculadoraViewModel,
                            onBack = { navController.popBackStack() },
                        )
                    }
                }

                if (mostrarMensajeLogout) {
                    AlertDialog(
                        onDismissRequest = { mostrarMensajeLogout = false },
                        confirmButton = {
                            TextButton(onClick = { mostrarMensajeLogout = false }) {
                                Text("Aceptar")
                            }
                        },
                        title = { Text("Sesión") },
                        text = { Text("Sesión cerrada") },
                    )
                }
            }
        }
    }
}