package com.duoc.teqgastos.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.duoc.teqgastos.data.remote.dto.UsuarioDto
import com.duoc.teqgastos.model.Roles
import com.duoc.teqgastos.ui.screen.AprobacionJefaturaScreen
import com.duoc.teqgastos.ui.screen.DashboardScreen
import com.duoc.teqgastos.ui.screen.FinanzasScreen
import com.duoc.teqgastos.ui.screen.ImportarTeqRutaScreen
import com.duoc.teqgastos.ui.screen.LoginScreen
import com.duoc.teqgastos.ui.screen.RegistroGastoScreen
import com.duoc.teqgastos.ui.screen.RendicionesScreen
import com.duoc.teqgastos.ui.viewmodel.GastoViewModel
import com.duoc.teqgastos.ui.viewmodel.SesionViewModel

object Rutas {
    const val DASHBOARD = "dashboard"
    const val REGISTRO = "registro"
    const val TEQRUTA = "teqruta"
    const val APROBACION = "aprobacion"
    const val FINANZAS = "finanzas"
    const val RENDICIONES = "rendiciones"
}

data class Destino(val ruta: String, val titulo: String, val icono: ImageVector)

/** Cada rol ve un menu distinto (RF3.4). El primero es la pantalla de inicio. */
fun destinosPorRol(rol: String): List<Destino> = when (rol) {
    Roles.JEFATURA -> listOf(
        Destino(Rutas.APROBACION, "Aprobación", Icons.Filled.CheckCircle),
        Destino(Rutas.DASHBOARD, "Gastos", Icons.AutoMirrored.Filled.List)
    )
    Roles.FINANZAS -> listOf(
        Destino(Rutas.FINANZAS, "Finanzas", Icons.Filled.AccountBox),
        Destino(Rutas.DASHBOARD, "Gastos", Icons.AutoMirrored.Filled.List)
    )
    else -> listOf(
        Destino(Rutas.DASHBOARD, "Mis gastos", Icons.AutoMirrored.Filled.List),
        Destino(Rutas.REGISTRO, "Nuevo", Icons.Filled.Add),
        Destino(Rutas.RENDICIONES, "Rendiciones", Icons.Filled.DateRange),
        Destino(Rutas.TEQRUTA, "TeqRuta", Icons.Filled.LocationOn)
    )
}

private fun nombreRol(rol: String) = when (rol) {
    Roles.JEFATURA -> "Jefatura"
    Roles.FINANZAS -> "Finanzas"
    else -> "Técnico"
}

/** Raiz de la app: si no hay sesion muestra Login; si hay, el Scaffold con el menu del rol. */
@Composable
fun TeqGastosApp(sesionViewModel: SesionViewModel, gastoViewModel: GastoViewModel) {
    val sesion by sesionViewModel.estado.collectAsStateWithLifecycle()
    val usuario = sesion.usuario

    if (usuario == null) {
        LoginScreen(
            estado = sesion,
            onUsernameChange = sesionViewModel::onUsernameChange,
            onPasswordChange = sesionViewModel::onPasswordChange,
            onIngresar = sesionViewModel::iniciarSesion
        )
    } else {
        LaunchedEffect(usuario.username) { gastoViewModel.iniciarSesion(usuario) }
        PantallaPrincipal(
            usuario = usuario,
            gastoViewModel = gastoViewModel,
            onCerrarSesion = {
                gastoViewModel.cerrarSesion()
                sesionViewModel.cerrarSesion()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PantallaPrincipal(usuario: UsuarioDto, gastoViewModel: GastoViewModel, onCerrarSesion: () -> Unit) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val mensaje by gastoViewModel.mensaje.collectAsStateWithLifecycle()
    val backStack by navController.currentBackStackEntryAsState()
    val rutaActual = backStack?.destination?.route
    val destinos = destinosPorRol(usuario.rol)

    // Muestra los mensajes del ViewModel en un Snackbar
    LaunchedEffect(mensaje) {
        mensaje?.let {
            snackbarHostState.showSnackbar(it)
            gastoViewModel.limpiarMensaje()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("TeqGastos")
                        Text(
                            "${usuario.nombre} · ${nombreRol(usuario.rol)}",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onCerrarSesion) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar sesión")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                destinos.forEach { destino ->
                    NavigationBarItem(
                        selected = rutaActual == destino.ruta,
                        onClick = {
                            if (destino.ruta == Rutas.REGISTRO) gastoViewModel.nuevoGasto()
                            navegar(navController, destino.ruta)
                        },
                        icon = { Icon(destino.icono, contentDescription = destino.titulo) },
                        label = { Text(destino.titulo) }
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = destinos.first().ruta,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Rutas.DASHBOARD) {
                DashboardScreen(
                    viewModel = gastoViewModel,
                    rol = usuario.rol,
                    onNuevoGasto = {
                        gastoViewModel.nuevoGasto()
                        navController.navigate(Rutas.REGISTRO)
                    },
                    onImportarTeqRuta = { navController.navigate(Rutas.TEQRUTA) },
                    onEditarGasto = { gasto ->
                        gastoViewModel.editarGasto(gasto)
                        navController.navigate(Rutas.REGISTRO)
                    }
                )
            }
            composable(Rutas.REGISTRO) {
                RegistroGastoScreen(
                    viewModel = gastoViewModel,
                    onGuardado = { navegar(navController, Rutas.DASHBOARD) }
                )
            }
            composable(Rutas.TEQRUTA) {
                ImportarTeqRutaScreen(
                    viewModel = gastoViewModel,
                    onImportado = { navegar(navController, Rutas.DASHBOARD) }
                )
            }
            composable(Rutas.APROBACION) { AprobacionJefaturaScreen(viewModel = gastoViewModel) }
            composable(Rutas.FINANZAS) { FinanzasScreen(viewModel = gastoViewModel) }
            composable(Rutas.RENDICIONES) { RendicionesScreen(viewModel = gastoViewModel) }
        }
    }
}

/** Navega sin apilar pantallas repetidas (patron recomendado para NavigationBar). */
private fun navegar(navController: NavHostController, ruta: String) {
    navController.navigate(ruta) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
