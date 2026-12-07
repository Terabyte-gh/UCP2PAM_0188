package com.example.ucp2pam_0188.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ucp2pam_0188.di.AppContainer
import com.example.ucp2pam_0188.ui.auth.AuthViewModel
import com.example.ucp2pam_0188.ui.auth.LoginScreen
import com.example.ucp2pam_0188.ui.auth.RegisterScreen
import com.example.ucp2pam_0188.ui.auth.SessionState
import com.example.ucp2pam_0188.ui.auth.SessionViewModel
import com.example.ucp2pam_0188.ui.components.TernakWordmark
import com.example.ucp2pam_0188.ui.home.HomeScreen

object TernakRoutes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
}

@Composable
fun TernakNavGraph(
    container: AppContainer,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val sessionViewModel: SessionViewModel = viewModel(
        factory = SessionViewModel.factory(container.authRepository)
    )
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.factory(container.authRepository)
    )

    val sessionState by sessionViewModel.sessionState.collectAsStateWithLifecycle()
    val sessionExpired by sessionViewModel.sessionExpired.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(sessionExpired) {
        if (sessionExpired) {
            authViewModel.showSessionExpiredNotice()
            sessionViewModel.consumeSessionExpired()
        }
    }

    LaunchedEffect(sessionState, currentRoute) {
        when (sessionState) {
            SessionState.Loading -> Unit
            is SessionState.Authenticated -> {
                if (currentRoute == null ||
                    currentRoute == TernakRoutes.SPLASH ||
                    currentRoute == TernakRoutes.LOGIN ||
                    currentRoute == TernakRoutes.REGISTER
                ) {
                    navController.navigate(TernakRoutes.HOME) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
            SessionState.Unauthenticated -> {
                if (currentRoute != TernakRoutes.LOGIN && currentRoute != TernakRoutes.REGISTER) {
                    navController.navigate(TernakRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = TernakRoutes.SPLASH,
        modifier = modifier
    ) {
        composable(TernakRoutes.SPLASH) {
            SessionLoadingScreen()
        }

        composable(TernakRoutes.LOGIN) {
            val loginState by authViewModel.loginState.collectAsStateWithLifecycle()
            LoginScreen(
                state = loginState,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onEmailChange = authViewModel::onLoginEmailChange,
                onPasswordChange = authViewModel::onLoginPasswordChange,
                onTogglePasswordVisibility = authViewModel::toggleLoginPasswordVisibility,
                onSubmit = authViewModel::submitLogin,
                onNavigateToRegister = {
                    authViewModel.clearRegisterErrors()
                    navController.navigate(TernakRoutes.REGISTER) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(TernakRoutes.REGISTER) {
            val registerState by authViewModel.registerState.collectAsStateWithLifecycle()

            LaunchedEffect(registerState.registerSuccess) {
                if (registerState.registerSuccess) {
                    authViewModel.consumeRegisterSuccess()
                    navController.popBackStack()
                }
            }

            RegisterScreen(
                state = registerState,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onUsernameChange = authViewModel::onRegisterUsernameChange,
                onEmailChange = authViewModel::onRegisterEmailChange,
                onPasswordChange = authViewModel::onRegisterPasswordChange,
                onConfirmPasswordChange = authViewModel::onRegisterConfirmPasswordChange,
                onTogglePasswordVisibility = authViewModel::toggleRegisterPasswordVisibility,
                onToggleConfirmPasswordVisibility = authViewModel::toggleRegisterConfirmPasswordVisibility,
                onSubmit = authViewModel::submitRegister,
                onNavigateBack = {
                    authViewModel.clearRegisterErrors()
                    navController.popBackStack()
                }
            )
        }

        composable(TernakRoutes.HOME) {
            val activeSession = (sessionState as? SessionState.Authenticated)?.session
            if (activeSession != null) {
                HomeScreen(
                    session = activeSession,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
                    onLogout = sessionViewModel::logout
                )
            } else {
                SessionLoadingScreen()
            }
        }
    }
}

@Composable
private fun SessionLoadingScreen() {
    val colors = MaterialTheme.colorScheme
    Surface(
        color = colors.background,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            TernakWordmark(fontSize = 30.sp)
            Spacer(modifier = Modifier.height(24.dp))
            CircularProgressIndicator(
                strokeWidth = 2.5.dp,
                color = colors.primary,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Memeriksa sesi masuk...",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}
