package dev.samuelmacena.devbox

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.samuelmacena.devbox.ui.Tool
import dev.samuelmacena.devbox.ui.screens.Base64Screen
import dev.samuelmacena.devbox.ui.screens.HashScreen
import dev.samuelmacena.devbox.ui.screens.HomeScreen
import dev.samuelmacena.devbox.ui.screens.JsonScreen
import dev.samuelmacena.devbox.ui.screens.JwtScreen
import dev.samuelmacena.devbox.ui.screens.TimestampScreen
import dev.samuelmacena.devbox.ui.screens.UuidScreen
import dev.samuelmacena.devbox.ui.theme.DevBoxTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DevBoxTheme {
                DevBoxApp()
            }
        }
    }
}

private const val HOME_ROUTE = "home"

@Composable
fun DevBoxApp() {
    val navController = rememberNavController()
    val back: () -> Unit = { navController.popBackStack() }

    NavHost(navController = navController, startDestination = HOME_ROUTE) {
        composable(HOME_ROUTE) { HomeScreen(onOpen = { navController.navigate(it.route) }) }
        composable(Tool.JWT.route) { JwtScreen(onBack = back) }
        composable(Tool.JSON.route) { JsonScreen(onBack = back) }
        composable(Tool.BASE64.route) { Base64Screen(onBack = back) }
        composable(Tool.HASH.route) { HashScreen(onBack = back) }
        composable(Tool.UUID.route) { UuidScreen(onBack = back) }
        composable(Tool.TIMESTAMP.route) { TimestampScreen(onBack = back) }
    }
}
