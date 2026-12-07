package com.example.ucp2pam_0188

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.ucp2pam_0188.data.local.TokenManager
import com.example.ucp2pam_0188.data.remote.RetrofitClient
import com.example.ucp2pam_0188.data.repository.AuthRepository
import com.example.ucp2pam_0188.ui.auth.AuthValidator
import com.example.ucp2pam_0188.ui.auth.AuthViewModel
import com.example.ucp2pam_0188.ui.components.BannerTone
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var server: MockWebServer
    private lateinit var storeScope: CoroutineScope
    private lateinit var viewModel: AuthViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        server = MockWebServer()
        server.start()

        storeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val dataStore = PreferenceDataStoreFactory.create(
            scope = storeScope,
            produceFile = { File(tempFolder.newFolder(), "auth_vm.preferences_pb") }
        )
        val tokenManager = TokenManager(dataStore, storeScope)
        val api = RetrofitClient.createApiService(
            baseUrl = server.url("/api/v1/").toString(),
            tokenProvider = tokenManager::getTokenSync,
            onUnauthorized = tokenManager::onUnauthorized
        )
        viewModel = AuthViewModel(AuthRepository(api, tokenManager))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        server.shutdown()
        storeScope.cancel()
    }

    @Test
    fun validatorRejectsInvalidInputsMatchingBackendRules() {
        assertNotNull(AuthValidator.validateUsername("ab"))
        assertNotNull(AuthValidator.validateUsername("ada spasi"))
        assertNull(AuthValidator.validateUsername("peternak01"))

        assertNotNull(AuthValidator.validateEmail("salah"))
        assertNull(AuthValidator.validateEmail("operator@contoh.com"))

        assertNotNull(AuthValidator.validateRegisterPassword("1234567"))
        assertNull(AuthValidator.validateRegisterPassword("12345678"))

        assertNotNull(AuthValidator.validateConfirmPassword("12345678", "87654321"))
        assertNull(AuthValidator.validateConfirmPassword("12345678", "12345678"))
    }

    @Test
    fun submitLoginWithEmptyFieldsShowsInlineErrorsWithoutNetworkCall() {
        viewModel.submitLogin()

        val state = viewModel.loginState.value
        assertEquals("Email wajib diisi", state.emailError)
        assertEquals("Password wajib diisi", state.passwordError)
        assertFalse(state.isLoading)
        assertEquals(0, server.requestCount)
    }

    @Test
    fun submitLoginFailurePopulatesErrorBanner() {
        server.enqueue(
            MockResponse()
                .setResponseCode(401)
                .setBody("""{"success":false,"message":"Password salah"}""")
        )

        viewModel.onLoginEmailChange("operator@contoh.com")
        viewModel.onLoginPasswordChange("wrongpass")
        viewModel.submitLogin()

        awaitUntil { !viewModel.loginState.value.isLoading }

        val state = viewModel.loginState.value
        assertEquals("Password salah", state.errorMessage)
        assertFalse(state.isLoading)
    }

    @Test
    fun submitRegisterSuccessPrefillsLoginEmailAndShowsSuccessBanner() {
        server.enqueue(
            MockResponse()
                .setResponseCode(201)
                .setBody("""{"success":true,"message":"Registrasi Berhasil","data":{"id":"u1","username":"operator1","email":"operator@contoh.com"}}""")
        )

        viewModel.onRegisterUsernameChange("operator1")
        viewModel.onRegisterEmailChange("operator@contoh.com")
        viewModel.onRegisterPasswordChange("rahasia123")
        viewModel.onRegisterConfirmPasswordChange("rahasia123")
        viewModel.submitRegister()

        awaitUntil { viewModel.registerState.value.registerSuccess }

        val login = viewModel.loginState.value
        assertEquals("operator@contoh.com", login.email)
        assertEquals(BannerTone.Success, login.noticeTone)
        assertTrue(login.noticeMessage?.contains("Registrasi berhasil") == true)

        viewModel.consumeRegisterSuccess()
        assertFalse(viewModel.registerState.value.registerSuccess)
    }

    @Test
    fun showSessionExpiredNoticeSetsInfoBanner() {
        viewModel.showSessionExpiredNotice()
        val state = viewModel.loginState.value
        assertEquals(BannerTone.Info, state.noticeTone)
        assertTrue(state.noticeMessage?.contains("Sesi Anda telah berakhir") == true)
    }

    private fun awaitUntil(timeoutMs: Long = 3_000, predicate: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            testDispatcher.scheduler.runCurrent()
            if (predicate()) return
            Thread.sleep(20)
        }
        testDispatcher.scheduler.runCurrent()
        assertTrue("Condition not met within ${timeoutMs}ms", predicate())
    }
}
