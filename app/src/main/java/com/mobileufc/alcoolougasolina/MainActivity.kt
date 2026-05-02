package com.mobileufc.alcoolougasolina

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mobileufc.alcoolougasolina.ui.theme.AlcoolOuGasolinaTheme
import com.mobileufc.alcoolougasolina.view.AlcoolouGasolina
import com.mobileufc.alcoolougasolina.view.List

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlcoolOuGasolinaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = "Principal" // Qual tela abre primeiro
                    ) {
                        // Rota da Tela Principal
                        composable("Principal?postoId={postoId}") { backStackEntry ->
                            val postoId = backStackEntry.arguments?.getString("postoId")
                            AlcoolouGasolina(navController = navController, idParaEdicao = postoId)
                        }

                        // Rota da Tela de Listagem (O nome aqui deve ser igual ao do navigate)
                        composable("ListaDePostos") {
                            List(navController = navController)
                        }

                        // Se você estiver passando o ID para editar, precisará desta rota também:
                        composable("AlcoolouGasolina/{postoId}") { backStackEntry ->
                            // Aqui você chamaria a tela de edição passando o ID
                            AlcoolouGasolina(navController = navController)
                        }
                    }
                }
            }
        }
    }
}