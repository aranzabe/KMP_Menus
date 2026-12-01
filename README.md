# Sistema de menús en KMP (Android + Desktop)

Apuntes sobre cómo está implementado el sistema de menús en este proyecto Kotlin Multiplatform con Compose Multiplatform.

## 1. Estructura relevante

```text
shared/src/commonMain/kotlin/com/example/menus/
  App.kt                         # UI compartida, navegación y lógica de acciones
  helpers/MenuModels.kt          # Modelo compartido de opciones de menú
  helpers/Rutas.kt               # Rutas de navegación
  screens/CalculatorViewModel.kt # Estado/lógica de calculadora compartida

androidApp/src/main/kotlin/com/example/menus/MainActivity.kt
  # Menú Android: Navigation Drawer + TopAppBar + DropdownMenu

desktopApp/src/main/kotlin/com/example/menus/main.kt
  # Menú Desktop: MenuBar nativa de ventana Compose Desktop
```

## 2. Capa compartida (`commonMain`)

### 2.1. Modelo de menú compartido

Archivo: `shared/src/commonMain/kotlin/com/example/menus/helpers/MenuModels.kt`

```kotlin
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
```

- `OperationType`: define las operaciones que pueden disparar los menús.
- `MenuOption`: representa una opción reutilizable con id, título y operación.
- `MenuActions`: fuente única de opciones y textos comunes. Ambas plataformas lo usan para no duplicar menú.

### 2.2. Punto de entrada UI compartido: `App`

Archivo: `shared/src/commonMain/kotlin/com/example/menus/App.kt`

`App` recibe la API que conecta el menú de cada plataforma con la lógica compartida:

```kotlin
@Composable
fun App(
    selectedOperation: OperationType? = null,
    onOperationConsumed: () -> Unit = {},
    onExit: () -> Unit = {},
    topBar: @Composable (
        onOperation: (OperationType) -> Unit,
        onLogout: () -> Unit,
        onExit: () -> Unit
    ) -> Unit = { _, _, _ -> },
)
```

Responsabilidades de `App`:

- Crea `NavController` y `CalculatorViewModel` compartidos.
- Define la navegación entre `calculadora` y `resultado`.
- Implementa acciones comunes:
  - `performOperation(operation)`: navega a calculadora y ejecuta la operación en el `CalculatorViewModel`.
  - `logout()`: limpia inputs, vuelve a calculadora y muestra `AlertDialog` "Sesión cerrada".
- Expone esas acciones a la plataforma mediante `topBar(...)`.
- También soporta `selectedOperation` + `onOperationConsumed` como mecanismo alternativo por estado.

### 2.3. Estado y lógica compartidos

Archivo: `shared/src/commonMain/kotlin/com/example/menus/screens/CalculatorViewModel.kt`

- El ViewModel contiene números, resultado, error y flag de navegación.
- Los menús no calculan directamente: disparan operaciones del ViewModel (`sumar`, `restar`, `multiplicar`, `dividir`).
- La UI de pantallas (`PantallaCalculadora`, `PantallaResultado`) observa `StateFlow`.

## 3. Android: cómo se crea el menú paso a paso

Archivo: `androidApp/src/main/kotlin/com/example/menus/MainActivity.kt`

### Paso 1. Activity y Compose

`MainActivity` configura edge-to-edge y carga Compose:

```kotlin
setContent {
    MaterialTheme {
        AndroidApp(onExit = { finishAffinity() })
    }
}
```

- `onExit` se implementa con `finishAffinity()` para cerrar la app Android.

### Paso 2. Estado del drawer, overflow y handler

En `AndroidApp()` se crea el estado de UI:

```kotlin
val drawerState = rememberDrawerState(DrawerValue.Closed)
val scope = rememberCoroutineScope()
var showOverflow by remember { mutableStateOf(false) }
var operationHandler by remember { mutableStateOf<(OperationType) -> Unit>({}) }
```

- `drawerState`: abre/cierra el menú lateral.
- `showOverflow`: controla el menú desplegable de acciones.
- `operationHandler`: guarda la función `onOperation` que entrega `App`.

### Paso 3. Crear Navigation Drawer con opciones compartidas

Se usa `ModalNavigationDrawer`:

```kotlin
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
```

- Las opciones salen de `MenuActions.options` (compartido).
- Al pulsar, se ejecuta la operación y se cierra el drawer.

### Paso 4. Crear TopAppBar con menú overflow

Dentro de `App(... topBar = { ... })` se define la barra superior Android:

- Botón `☰`: abre el drawer.
- Botón `⋮`: abre `DropdownMenu`.
- `DropdownMenuItem` usa `MenuActions.LOGOUT_TITLE` y `MenuActions.EXIT_TITLE`.
- "Cerrar sesión" llama a `onLogout()`; "Salir" llama a `onExitAction()`.

### Paso 5. Conectar handlers de `App` con el menú Android

```kotlin
topBar = { onOperation, onLogout, onExitAction ->
    SideEffect { operationHandler = onOperation }
    TopAppBar(...)
}
```

- `App` pasa sus funciones reales (`performOperation`, `logout`, `onExit`).
- Android las usa en sus componentes de menú.
- `SideEffect` actualiza `operationHandler` para que el drawer pueda invocarlo.

## 4. Desktop: cómo se crea el menú paso a paso

Archivo: `desktopApp/src/main/kotlin/com/example/menus/main.kt`

### Paso 1. Configuración de aplicación de escritorio

```kotlin
System.setProperty("apple.laf.useScreenMenuBar", "true")
System.setProperty("apple.awt.application.name", "Menus")

application {
    Window(onCloseRequest = ::exitApplication, title = "Menus") { ... }
}
```

- Se integra el menú en la barra del sistema en macOS.
- La ventana usa Compose Desktop.

### Paso 2. Variables para recibir handlers compartidos

```kotlin
var operationHandler: (OperationType) -> Unit = {}
var logoutHandler: () -> Unit = {}
var exitHandler: () -> Unit = { exitApplication() }
```

- Estas variables se rellenan cuando `App` entrega sus callbacks.

### Paso 3. Crear `MenuBar` de ventana

```kotlin
MenuBar {
    Menu("Operaciones") {
        MenuActions.options.forEach { option ->
            Item(option.title, onClick = { operationHandler(option.operation) })
        }
    }
    Menu("Archivo") {
        Item(MenuActions.LOGOUT_TITLE, onClick = { logoutHandler() })
        Item(MenuActions.EXIT_TITLE, onClick = { exitHandler() })
    }
}
```

- Usa la misma fuente compartida: `MenuActions`.
- "Operaciones" genera items desde la lista común.
- "Archivo" reutiliza títulos comunes y ejecuta logout/salir.

### Paso 4. Renderizar `App` y capturar callbacks

```kotlin
App(
    onExit = ::exitApplication,
    topBar = { onOperation, onLogout, onExit ->
        operationHandler = onOperation
        logoutHandler = onLogout
        exitHandler = onExit
    },
)
```

- Desktop no dibuja un TopAppBar propio; usa `MenuBar` nativo.
- El parámetro `topBar` se aprovecha como punto de conexión para obtener los handlers de `App`.

## 5. Cómo comparten información ambas plataformas

### 5.1. Modelo común

- **Qué se comparte**: `OperationType`, `MenuOption`, `MenuActions`, rutas y lógica.
- **Dónde**: `shared/commonMain`.
- **Efecto**: Android y Desktop muestran las mismas operaciones y textos base sin duplicarlos.

### 5.2. Contrato de UI compartida

`App` expone un contrato simple a las plataformas:

- Entrada: `onExit`, `selectedOperation` opcional.
- Salida hacia la plataforma: `topBar(onOperation, onLogout, onExit)`.
- La plataforma decide **cómo** se ve el menú; `App` decide **qué** hace cada acción.

### 5.3. Flujo de datos/acciones

1. El usuario pulsa una opción en Android (Drawer/Dropdown) o Desktop (MenuBar).
2. La plataforma llama a `onOperation(OperationType)` recibido desde `App`.
3. `App.performOperation()` navega a `PantallaCalculadora` y ejecuta el método del `CalculatorViewModel`.
4. El ViewModel actualiza `StateFlow`; la UI compartida reacciona y navega a resultado cuando corresponde.
5. "Cerrar sesión" ejecuta `logout()` en `App`: limpia estado y muestra diálogo compartido.
6. "Salir" delega en `onExit()`, implementado por cada plataforma (`finishAffinity()` en Android, `exitApplication()` en Desktop).

### 5.4. Qué es específico de plataforma

| Parte | Android | Desktop | Compartido |
|---|---|---|---|
| Contenedor de menú | `ModalNavigationDrawer`, `TopAppBar`, `DropdownMenu` | `Window`, `MenuBar`, `Menu`, `Item` | Opciones y acciones |
| Disparo de salir | `finishAffinity()` | `exitApplication()` | Callback `onExit` |
| Estilo/UX | Material3 móvil | Menú nativo de escritorio | Navegación, ViewModel, pantallas |

## 6. Resumen rápido

- **Fuente única de opciones**: `MenuActions`.
- **Fuente única de comportamiento**: `App` + `CalculatorViewModel`.
- **Implementación visual del menú**: específica por plataforma.
- **Comunicación**: la plataforma captura callbacks de `App` y los invoca desde sus componentes de menú.
