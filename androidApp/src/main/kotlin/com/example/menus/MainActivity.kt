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
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.menus.helpers.MenuActions
import com.example.menus.helpers.OperationType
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
    var showOverflow by remember { mutableStateOf(false) }
    var operationHandler by remember { mutableStateOf<(OperationType) -> Unit>({}) }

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
                MenuActions.options.forEach { option ->
                    NavigationDrawerItem(
                        label = { Text(option.title) },
                        selected = false,
                        onClick = {
                            operationHandler(option.operation)
                            scope.launch { drawerState.close() }
                        },
                    )
                }
            }
        },
    ) {
        App(
            onExit = onExit,
            topBar = { onOperation, onLogout, onExitAction ->
                SideEffect { operationHandler = onOperation }
                TopAppBar(
                    title = { Text("Menus") },
                    navigationIcon = {
                        TextButton(onClick = { scope.launch { drawerState.open() } }) {
                            Text("☰")
                        }
                    },
                    actions = {
                        Box {
                            TextButton(onClick = { showOverflow = true }) {
                                Text("⋮")
                            }
                            DropdownMenu(
                                expanded = showOverflow,
                                onDismissRequest = { showOverflow = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text(MenuActions.LOGOUT_TITLE) },
                                    onClick = {
                                        showOverflow = false
                                        onLogout()
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text(MenuActions.EXIT_TITLE) },
                                    onClick = {
                                        showOverflow = false
                                        onExitAction()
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
