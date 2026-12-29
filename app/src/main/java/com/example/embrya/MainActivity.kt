package com.example.embrya

import androidx.navigation.toRoute
import android.os.Bundle
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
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
data class Register(val role: String)

@Serializable
object IbuHamilMain

@Serializable
object PakarMain

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // A process restart has no in-memory Auth token. Never restore a protected route then.
        super.onCreate(if ((application as EmbryaApplication).container.cloud.authenticated) savedInstanceState else null)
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

    val auth = authViewModel.uiState.collectAsState().value
    val lifecycle = (androidx.compose.ui.platform.LocalContext.current as ComponentActivity).lifecycle
    LaunchedEffect(auth) {
        if (auth is com.example.embrya.ui.viewmodel.AuthUiState.Success) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    appContainer.cloud.refresh()
                    delay(5000)
                }
            }
        }
    }
    androidx.compose.foundation.layout.Column(modifier.fillMaxSize()) {
        val notice = appContainer.cloud.status.collectAsState().value
        if (notice.isNotBlank()) androidx.compose.material3.Text(notice,
            color = androidx.compose.material3.MaterialTheme.colorScheme.error)
        NavHost(
            navController = navController,
            startDestination = Login,
            modifier = Modifier.weight(1f)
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
                        navController.navigate(Register(it))
                    }
                )
            }
            composable<Register> { entry ->
                RegisterScreen(
                    initialRole = entry.toRoute<Register>().role,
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
                        authViewModel.logout {
                            navController.navigate(Login) {
                                popUpTo(IbuHamilMain) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }
            composable<PakarMain> {
                PakarMainScreen(
                    appContainer = appContainer,
                    onLogout = {
                        authViewModel.logout {
                            navController.navigate(Login) {
                                popUpTo(PakarMain) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }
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
