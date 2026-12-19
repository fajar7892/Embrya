package com.example.embrya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.embrya.ui.navigation.IbuHamilMainScreen
import com.example.embrya.ui.navigation.PakarMainScreen
import com.example.embrya.ui.screens.LoginScreen
import com.example.embrya.ui.screens.UserRole
import com.example.embrya.ui.theme.EmbryaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EmbryaTheme {
                EmbryaApp()
            }
        }
    }
}

@Composable
fun EmbryaApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login",
        modifier = modifier.fillMaxSize()
    ) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = { role ->
                    when (role) {
                        UserRole.IBU_HAMIL -> navController.navigate("ibu_hamil_main") {
                            popUpTo("login") { inclusive = true }
                        }
                        UserRole.PAKAR -> navController.navigate("pakar_main") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                }
            )
        }
        composable("ibu_hamil_main") {
            IbuHamilMainScreen(
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("ibu_hamil_main") { inclusive = true }
                    }
                }
            )
        }
        composable("pakar_main") {
            PakarMainScreen(
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("pakar_main") { inclusive = true }
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun EmbryaAppPreview() {
    EmbryaTheme {
        EmbryaApp()
    }
}
