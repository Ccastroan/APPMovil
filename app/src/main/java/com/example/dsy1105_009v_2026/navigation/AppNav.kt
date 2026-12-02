package com.example.dsy1105_009v_2026.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.dsy1105_009v_2026.model.Rol
import com.example.dsy1105_009v_2026.ui.theme.HomeScreen
import com.example.dsy1105_009v_2026.view.DetalleSolicitudScreen
import com.example.dsy1105_009v_2026.view.ListaSolicitudesScreen
import com.example.dsy1105_009v_2026.view.NuevaSolicitudScreen
import com.example.dsy1105_009v_2026.view.QrScannerScreen
import com.example.dsy1105_009v_2026.view.ResumenSolicitudScreen
import com.example.dsy1105_009v_2026.viewmodel.GestionViewModel
import com.example.dsy1105_009v_2026.viewmodel.QrViewModel
import com.example.dsy1105_009v_2026.viewmodel.SolicitudViewModel

@Composable
fun AppNav(
    hasCameraPermission: Boolean, onRequestPermission: () -> Unit
) {
    val navController = rememberNavController()

    val solicitudViewModel: SolicitudViewModel = viewModel()
    val gestionViewModel: GestionViewModel = viewModel()

    NavHost(navController = navController, startDestination = "login") {

        composable("login") {
            HomeScreen(navController = navController)
        }

        composable(
            route = "solicitudes/{rol}/{username}", arguments = listOf(
                navArgument("rol") { type = NavType.StringType },
                navArgument("username") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val rol = Rol.valueOf(backStackEntry.arguments?.getString("rol") ?: Rol.CLIENTE.name)
            val username = backStackEntry.arguments?.getString("username").orEmpty()
            ListaSolicitudesScreen(
                username = username,
                rol = rol,
                navController = navController,
                viewModel = solicitudViewModel,
                gestion = gestionViewModel
            )
        }

        composable(
            route = "detalle/{id}/{rol}/{username}", arguments = listOf(
                navArgument("id") { type = NavType.IntType },
                navArgument("rol") { type = NavType.StringType },
                navArgument("username") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            val rol = Rol.valueOf(backStackEntry.arguments?.getString("rol") ?: Rol.CLIENTE.name)
            val username = backStackEntry.arguments?.getString("username").orEmpty()
            DetalleSolicitudScreen(
                id = id,
                rol = rol,
                username = username,
                navController = navController,
                viewModel = gestionViewModel
            )
        }

        composable(
            route = "nueva/{username}", arguments = listOf(
                navArgument("username") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val username = backStackEntry.arguments?.getString("username").orEmpty()
            NuevaSolicitudScreen(
                username = username, navController = navController, viewModel = solicitudViewModel
            )
        }

        composable(
            route = "resumen/{username}", arguments = listOf(
                navArgument("username") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val username = backStackEntry.arguments?.getString("username").orEmpty()
            ResumenSolicitudScreen(
                username = username, navController = navController, viewModel = solicitudViewModel
            )
        }

        composable(
            route = "qr/{username}", arguments = listOf(
                navArgument("username") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val username = backStackEntry.arguments?.getString("username").orEmpty()
            val qrViewModel: QrViewModel = viewModel()

            QrScannerScreen(
                username = username,
                navController = navController,
                viewModel = qrViewModel,
                hasCameraPermission = hasCameraPermission,
                onRequestPermission = onRequestPermission
            )
        }
    }
}
