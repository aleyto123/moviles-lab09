package com.tecsup.lab09

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.room.Room
import com.tecsup.lab09.data.local.GameDatabase
import com.tecsup.lab09.data.repository.GameRepository
import com.tecsup.lab09.data.network.PlayStationApiService
import com.tecsup.lab09.ui.view.ScreenGameDetail
import com.tecsup.lab09.ui.view.ScreenGames
import com.tecsup.lab09.ui.viewmodel.GameViewModel
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializar Room
        val db = Room.databaseBuilder(applicationContext, GameDatabase::class.java, "games_db").build()

        // Inicializar Retrofit
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.sampleapis.com/playstation/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(PlayStationApiService::class.java)
        val repository = GameRepository(apiService, db.gameDao())

        setContent {
            // Factoría básica para inyectar el repositorio en el ViewModel sin librerías externas de DI
            val factory = object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return GameViewModel(repository) as T
                }
            }
            val gameViewModel: GameViewModel = viewModel(factory = factory)
            AppNavigation(viewModel = gameViewModel)
        }
    }
}

@Composable
fun AppNavigation(viewModel: GameViewModel) {
    val navController = rememberNavController()
    Scaffold { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "games",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("games") { ScreenGames(navController, viewModel) }
            composable(
                "gameVer/{id}",
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: 0
                ScreenGameDetail(navController, viewModel, id)
            }
        }
    }
}
