package com.example.embrya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.embrya.data.AppContainer
import com.example.embrya.ui.navigation.IbuHamilMainScreen
import com.example.embrya.ui.navigation.PakarMainScreen
import com.example.embrya.ui.screens.LoginScreen
import com.example.embrya.ui.screens.RegisterScreen
import com.example.embrya.ui.theme.EmbryaTheme
import com.example.embrya.ui.viewmodel.AuthViewModel
import kotlinx.serialization.Serializable

@Serializable
object Login

@Serializable
object Register

@Serializable
object IbuHamilMain

@Serializable
object PakarMain

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as EmbryaApplication).container
        setContent {
            EmbryaTheme {
                EmbryaApp(appContainer = appContainer)
            }
        }
    }
}

@Composable
fun EmbryaApp(appContainer: AppContainer, modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.provideFactory(appContainer.authRepository, appContainer.sessionManager)
    )

    NavHost(
        navController = navController,
        startDestination = Login,
        modifier = modifier.fillMaxSize()
    ) {
        composable<Login> {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = { role ->
                    if (role == "PAKAR") {
                        navController.navigate(PakarMain) {
                            popUpTo(Login) { inclusive = true }
                        }
                    } else {
                        navController.navigate(IbuHamilMain) {
                            popUpTo(Login) { inclusive = true }
                        }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Register)
                }
            )
        }
        composable<Register> {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = { role ->
                    if (role == "PAKAR") {
                        navController.navigate(PakarMain) {
                            popUpTo(Login) { inclusive = true }
                        }
                    } else {
                        navController.navigate(IbuHamilMain) {
                            popUpTo(Login) { inclusive = true }
                        }
                    }
                },
                onBackToLogin = {
                    navController.popBackStack()
                }
            )
        }
        composable<IbuHamilMain> {
            IbuHamilMainScreen(
                appContainer = appContainer,
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Login) {
                        popUpTo(IbuHamilMain) { inclusive = true }
                    }
                }
            )
        }
        composable<PakarMain> {
            PakarMainScreen(
                appContainer = appContainer,
                onLogout = {
                    authViewModel.logout()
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
        // Preview placeholder
    }
}
