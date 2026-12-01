package com.example.menus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.menus.helpers.AccionesMenu
import com.example.menus.helpers.TextosMenu
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                AndroidApp(onExit = { finishAffinity() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AndroidApp(onExit: () -> Unit = {}) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var mostrarMenuOverflow by remember { mutableStateOf(false) }

    val accionesMenuActual = remember { AccionesMenu() }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    text = "Menú",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp),
                )
                HorizontalDivider()

                NavigationDrawerItem(
                    label = { Text(TextosMenu.SUMAR) },
                    selected = false,
                    onClick = {
                        accionesMenuActual.sumar()
                        scope.launch { drawerState.close() }
                    },
                )
                NavigationDrawerItem(
                    label = { Text(TextosMenu.RESTAR) },
                    selected = false,
                    onClick = {
                        accionesMenuActual.restar()
                        scope.launch { drawerState.close() }
                    },
                )
                NavigationDrawerItem(
                    label = { Text(TextosMenu.MULTIPLICAR) },
                    selected = false,
                    onClick = {
                        accionesMenuActual.multiplicar()
                        scope.launch { drawerState.close() }
                    },
                )
                NavigationDrawerItem(
                    label = { Text(TextosMenu.DIVIDIR) },
                    selected = false,
                    onClick = {
                        accionesMenuActual.dividir()
                        scope.launch { drawerState.close() }
                    },
                )
            }
        },
    ) {
        App(
            onExit = onExit,
            topBar = { accionesMenuRecibidas ->
                accionesMenuActual.sumar = accionesMenuRecibidas.sumar
                accionesMenuActual.restar = accionesMenuRecibidas.restar
                accionesMenuActual.multiplicar = accionesMenuRecibidas.multiplicar
                accionesMenuActual.dividir = accionesMenuRecibidas.dividir
                accionesMenuActual.cerrarSesion = accionesMenuRecibidas.cerrarSesion
                accionesMenuActual.salir = accionesMenuRecibidas.salir

                TopAppBar(
                    title = { Text("Menus") },
                    navigationIcon = {
                        TextButton(onClick = { scope.launch { drawerState.open() } }) {
                            Text("☰")
                        }
                    },
                    actions = {
                        Box {
                            TextButton(onClick = { mostrarMenuOverflow = true }) {
                                Text("⋮")
                            }
                            DropdownMenu(
                                expanded = mostrarMenuOverflow,
                                onDismissRequest = { mostrarMenuOverflow = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text(TextosMenu.CERRAR_SESION) },
                                    onClick = {
                                        mostrarMenuOverflow = false
                                        accionesMenuActual.cerrarSesion()
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text(TextosMenu.SALIR) },
                                    onClick = {
                                        mostrarMenuOverflow = false
                                        accionesMenuActual.salir()
                                    },
                                )
                            }
                        }
                    },
                )
            },
        )
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    MaterialTheme {
        AndroidApp()
    }
}
