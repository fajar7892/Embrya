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
import kotlinx.serialization.Serializable

@Serializable
object Login

@Serializable
object IbuHamilMain

@Serializable
object PakarMain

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
        startDestination = Login,
        modifier = modifier.fillMaxSize()
    ) {
        composable<Login> {
            LoginScreen(
                onLoginSuccess = { role ->
                    when (role) {
                        UserRole.IBU_HAMIL -> navController.navigate(IbuHamilMain) {
                            popUpTo(Login) { inclusive = true }
                        }
                        UserRole.PAKAR -> navController.navigate(PakarMain) {
                            popUpTo(Login) { inclusive = true }
                        }
                    }
                }
            )
        }
        composable<IbuHamilMain> {
            IbuHamilMainScreen(
                onLogout = {
                    navController.navigate(Login) {
                        popUpTo(IbuHamilMain) { inclusive = true }
                    }
                }
            )
        }
        composable<PakarMain> {
            PakarMainScreen(
                onLogout = {
                    navController.navigate(Login) {
                        popUpTo(PakarMain) { inclusive = true }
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
