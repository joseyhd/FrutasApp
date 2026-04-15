package com.example.frutasapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.frutasapp.ui.screens.FormularioFrutaScreen
import com.example.frutasapp.ui.screens.ListaFrutasScreen
import com.example.frutasapp.ui.theme.FrutasAppTheme
import com.example.frutasapp.viewmodel.FrutaViewModel

// Rutas de navegación
object Routes {
    const val LISTA = "lista"
    const val AGREGAR = "formulario"
    const val EDITAR = "formulario/{frutaId}"

    fun editar(frutaId: Int) = "formulario/$frutaId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FrutasAppTheme {
                val navController = rememberNavController()
                val viewModel: FrutaViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsState()

                NavHost(
                    navController = navController,
                    startDestination = Routes.LISTA
                ) {
                    composable(Routes.LISTA) {
                        ListaFrutasScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            onAgregarClick = { navController.navigate(Routes.AGREGAR) },
                            onEditarClick = { id -> navController.navigate(Routes.editar(id)) }
                        )
                    }

                    composable(Routes.AGREGAR) {
                        FormularioFrutaScreen(
                            frutaId = null,
                            viewModel = viewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = Routes.EDITAR,
                        arguments = listOf(
                            navArgument("frutaId") { type = NavType.IntType }
                        )
                    ) { backStackEntry ->
                        val frutaId = backStackEntry.arguments?.getInt("frutaId")
                        FormularioFrutaScreen(
                            frutaId = frutaId,
                            viewModel = viewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
