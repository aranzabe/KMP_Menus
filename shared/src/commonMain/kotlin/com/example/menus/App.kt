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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.menus.helpers.OperationType
import com.example.menus.helpers.Rutas
import com.example.menus.screens.CalculatorViewModel
import com.example.menus.screens.PantallaCalculadora
import com.example.menus.screens.PantallaResultado

@Composable
fun App(
    selectedOperation: OperationType? = null,
    onOperationConsumed: () -> Unit = {},
    onExit: () -> Unit = {},
    topBar: @Composable (onOperation: (OperationType) -> Unit, onLogout: () -> Unit, onExit: () -> Unit) -> Unit = { _, _, _ -> },
) {
    val navController = rememberNavController()
    val calculadoraViewModel: CalculatorViewModel = viewModel { CalculatorViewModel() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    var showLogoutMessage by remember { mutableStateOf(false) }

    fun goToCalculator() {
        if (navController.currentBackStackEntry?.destination?.route != Rutas.pantallaCalculadora) {
            navController.popBackStack(Rutas.pantallaCalculadora, inclusive = false)
        }
    }

    fun performOperation(operation: OperationType) {
        showLogoutMessage = false
        goToCalculator()
        when (operation) {
            OperationType.SUMA -> calculadoraViewModel.sumar()
            OperationType.RESTA -> calculadoraViewModel.restar()
            OperationType.MULTIPLICACION -> calculadoraViewModel.multiplicar()
            OperationType.DIVISION -> calculadoraViewModel.dividir()
        }
    }

    fun logout() {
        calculadoraViewModel.onNumero1Change("")
        calculadoraViewModel.onNumero2Change("")
        showLogoutMessage = true
        goToCalculator()
    }

    LaunchedEffect(selectedOperation) {
        selectedOperation?.let {
            performOperation(it)
            onOperationConsumed()
        }
    }

    MaterialTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = { topBar(::performOperation, ::logout, onExit) },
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
                                showLogoutMessage = false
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

                if (showLogoutMessage) {
                    AlertDialog(
                        onDismissRequest = { showLogoutMessage = false },
                        confirmButton = {
                            TextButton(onClick = { showLogoutMessage = false }) {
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