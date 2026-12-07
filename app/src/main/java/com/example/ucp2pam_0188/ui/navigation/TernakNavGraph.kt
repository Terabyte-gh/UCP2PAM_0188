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
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2pam_0188.di.AppContainer
import com.example.ucp2pam_0188.ui.auth.AuthViewModel
import com.example.ucp2pam_0188.ui.auth.LoginScreen
import com.example.ucp2pam_0188.ui.auth.RegisterScreen
import com.example.ucp2pam_0188.ui.auth.SessionState
import com.example.ucp2pam_0188.ui.auth.SessionViewModel
import com.example.ucp2pam_0188.ui.components.TernakWordmark
import com.example.ucp2pam_0188.ui.hewan.HewanDetailScreen
import com.example.ucp2pam_0188.ui.hewan.HewanDetailViewModel
import com.example.ucp2pam_0188.ui.hewan.HewanFormScreen
import com.example.ucp2pam_0188.ui.hewan.HewanFormViewModel
import com.example.ucp2pam_0188.ui.hewan.HewanListViewModel
import com.example.ucp2pam_0188.ui.home.HomeScreen

object TernakRoutes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val HEWAN_CREATE = "hewan_create"
    const val ARG_HEWAN_ID = "hewanId"
    const val HEWAN_DETAIL = "hewan_detail/{$ARG_HEWAN_ID}"
    const val HEWAN_EDIT = "hewan_edit/{$ARG_HEWAN_ID}"

    fun hewanDetail(id: Int): String = "hewan_detail/$id"
    fun hewanEdit(id: Int): String = "hewan_edit/$id"
}

private const val KEY_HOME_FEEDBACK = "home_feedback"
private const val KEY_DETAIL_REFRESH = "detail_refresh"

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

        composable(TernakRoutes.HOME) { entry ->
            val activeSession = (sessionState as? SessionState.Authenticated)?.session
            if (activeSession == null) {
                SessionLoadingScreen()
                return@composable
            }

            val listViewModel: HewanListViewModel = viewModel(
                factory = HewanListViewModel.factory(container.hewanRepository)
            )
            val listState by listViewModel.uiState.collectAsStateWithLifecycle()
            val pendingFeedback by entry.savedStateHandle
                .getStateFlow<String?>(KEY_HOME_FEEDBACK, null)
                .collectAsStateWithLifecycle()

            LaunchedEffect(pendingFeedback) {
                val msg = pendingFeedback ?: return@LaunchedEffect
                entry.savedStateHandle.remove<String>(KEY_HOME_FEEDBACK)
                listViewModel.showFeedbackAndRefresh(msg)
            }

            HomeScreen(
                session = activeSession,
                state = listState,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onSearchQueryChange = listViewModel::onSearchQueryChange,
                onSubmitSearch = listViewModel::submitSearch,
                onClearSearch = listViewModel::clearSearch,
                onStatusFilterChange = listViewModel::onStatusFilterChange,
                onResetFilters = listViewModel::resetFilters,
                onRefresh = { listViewModel.refresh(showPullRefresh = true) },
                onDismissFeedback = listViewModel::dismissFeedback,
                onHewanClick = { id ->
                    navController.navigate(TernakRoutes.hewanDetail(id)) {
                        launchSingleTop = true
                    }
                },
                onAddHewanClick = {
                    navController.navigate(TernakRoutes.HEWAN_CREATE) {
                        launchSingleTop = true
                    }
                },
                onLogout = sessionViewModel::logout
            )
        }

        composable(TernakRoutes.HEWAN_CREATE) {
            val formViewModel: HewanFormViewModel = viewModel(
                factory = HewanFormViewModel.factory(null, container.hewanRepository)
            )
            val formState by formViewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(formState.savedMessage) {
                val msg = formState.savedMessage ?: return@LaunchedEffect
                formViewModel.consumeSaved()
                runCatching {
                    navController.getBackStackEntry(TernakRoutes.HOME)
                        .savedStateHandle[KEY_HOME_FEEDBACK] = msg
                }
                navController.popBackStack()
            }

            HewanFormScreen(
                state = formState,
                onNavigateBack = { navController.popBackStack() },
                onRetryLoad = formViewModel::retryLoad,
                onNamaChange = formViewModel::onNamaChange,
                onJenisChange = formViewModel::onJenisChange,
                onHargaChange = formViewModel::onHargaChange,
                onTanggalLahirChange = formViewModel::onTanggalLahirChange,
                onTanggalLahirPicked = formViewModel::onTanggalLahirPicked,
                onClearTanggalLahir = formViewModel::clearTanggalLahir,
                onStatusChange = formViewModel::onStatusChange,
                onSubmit = formViewModel::submit
            )
        }

        composable(
            route = TernakRoutes.HEWAN_DETAIL,
            arguments = listOf(navArgument(TernakRoutes.ARG_HEWAN_ID) { type = NavType.IntType })
        ) { entry ->
            val hewanId = entry.arguments?.getInt(TernakRoutes.ARG_HEWAN_ID) ?: return@composable
            val detailViewModel: HewanDetailViewModel = viewModel(
                factory = HewanDetailViewModel.factory(hewanId, container.hewanRepository)
            )
            val detailState by detailViewModel.uiState.collectAsStateWithLifecycle()
            val detailNotice by entry.savedStateHandle
                .getStateFlow<String?>(KEY_DETAIL_REFRESH, null)
                .collectAsStateWithLifecycle()

            LaunchedEffect(detailNotice) {
                val msg = detailNotice ?: return@LaunchedEffect
                entry.savedStateHandle.remove<String>(KEY_DETAIL_REFRESH)
                detailViewModel.showNoticeAndReload(msg)
            }

            LaunchedEffect(detailState.deletedMessage) {
                val msg = detailState.deletedMessage ?: return@LaunchedEffect
                detailViewModel.consumeDeleted()
                runCatching {
                    navController.getBackStackEntry(TernakRoutes.HOME)
                        .savedStateHandle[KEY_HOME_FEEDBACK] = msg
                }
                navController.popBackStack()
            }

            HewanDetailScreen(
                state = detailState,
                onNavigateBack = { navController.popBackStack() },
                onEditClick = { id ->
                    navController.navigate(TernakRoutes.hewanEdit(id)) {
                        launchSingleTop = true
                    }
                },
                onDeleteConfirm = detailViewModel::delete,
                onRetry = detailViewModel::load,
                onDismissNotice = detailViewModel::dismissNotice
            )
        }

        composable(
            route = TernakRoutes.HEWAN_EDIT,
            arguments = listOf(navArgument(TernakRoutes.ARG_HEWAN_ID) { type = NavType.IntType })
        ) { entry ->
            val hewanId = entry.arguments?.getInt(TernakRoutes.ARG_HEWAN_ID) ?: return@composable
            val formViewModel: HewanFormViewModel = viewModel(
                factory = HewanFormViewModel.factory(hewanId, container.hewanRepository)
            )
            val formState by formViewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(formState.savedMessage) {
                val msg = formState.savedMessage ?: return@LaunchedEffect
                formViewModel.consumeSaved()
                navController.previousBackStackEntry?.savedStateHandle?.set(KEY_DETAIL_REFRESH, msg)
                runCatching {
                    navController.getBackStackEntry(TernakRoutes.HOME)
                        .savedStateHandle[KEY_HOME_FEEDBACK] = msg
                }
                navController.popBackStack()
            }

            HewanFormScreen(
                state = formState,
                onNavigateBack = { navController.popBackStack() },
                onRetryLoad = formViewModel::retryLoad,
                onNamaChange = formViewModel::onNamaChange,
                onJenisChange = formViewModel::onJenisChange,
                onHargaChange = formViewModel::onHargaChange,
                onTanggalLahirChange = formViewModel::onTanggalLahirChange,
                onTanggalLahirPicked = formViewModel::onTanggalLahirPicked,
                onClearTanggalLahir = formViewModel::clearTanggalLahir,
                onStatusChange = formViewModel::onStatusChange,
                onSubmit = formViewModel::submit
            )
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
