package com.example.leefapp2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.leefapp2.di.appModule
import com.example.leefapp2.ui.navigation.NavigationRoutes
import com.example.leefapp2.ui.screens.CameraScreen
import com.example.leefapp2.ui.screens.HomeScreen
import com.example.leefapp2.ui.screens.ResultsScreen
import com.example.leefapp2.ui.theme.LeafAppTheme
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.compose.KoinAndroidContext
import org.koin.core.context.GlobalContext.startKoin
import org.koin.core.context.KoinContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            KoinAndroidContext {
                LeafAppTheme {
                    LeafAppContent()
                }
            }
        }
    }

    @Composable
    fun LeafAppContent() {
        val navController = rememberNavController()

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            NavHost(
                navController = navController,
                startDestination = NavigationRoutes.HOME
            ) {
                composable(NavigationRoutes.HOME) {
                    HomeScreen(navController)
                }
                composable(NavigationRoutes.CAMERA) {
                    CameraScreen(navController)
                }
                composable(NavigationRoutes.RESULTS) {
                    ResultsScreen(navController)
                }
            }
        }
    }
}