package com.example.ucp2pam_0188

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.ucp2pam_0188.data.local.TokenManager
import com.example.ucp2pam_0188.data.model.ApiErrorParser
import com.example.ucp2pam_0188.data.model.ApiResult
import com.example.ucp2pam_0188.data.model.HewanRequest
import com.example.ucp2pam_0188.data.model.HewanStatus
import com.example.ucp2pam_0188.data.model.UserSession
import com.example.ucp2pam_0188.data.remote.RetrofitClient
import com.example.ucp2pam_0188.data.repository.AuthRepository
import com.example.ucp2pam_0188.data.repository.HewanRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class DataLayerTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var server: MockWebServer
    private lateinit var storeScope: CoroutineScope
    private lateinit var tokenManager: TokenManager
    private lateinit var authRepository: AuthRepository
    private lateinit var hewanRepository: HewanRepository
    private var unauthorizedCount = 0

    @Before
    fun setUp() {
        unauthorizedCount = 0
        server = MockWebServer()
        server.start()

        storeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val dataStore = PreferenceDataStoreFactory.create(
            scope = storeScope,
            produceFile = { File(tempFolder.newFolder(), "session.preferences_pb") }
        )
        tokenManager = TokenManager(dataStore, storeScope)

        val api = RetrofitClient.createApiService(
            baseUrl = server.url("/api/v1/").toString(),
            tokenProvider = tokenManager::getTokenSync,
            onUnauthorized = {
                unauthorizedCount++
                tokenManager.onUnauthorized()
            }
        )
        authRepository = AuthRepository(api, tokenManager)
        hewanRepository = HewanRepository(api)
    }

    @After
    fun tearDown() {
        server.shutdown()
        storeScope.cancel()
    }

    @Test
    fun loginSavesSessionAndSkipsBearerHeader() = runBlocking {
        tokenManager.saveSession(UserSession("stale_token", "0", "old", "old@mail.com"))
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""{"message":"Login Berhasil","token":"jwt_123","user":{"id":"u1","username":"gibran"}}""")
        )

        val result = authRepository.login(" gibran@ternak.id ", "secret123")
        val req = server.takeRequest()

        assertEquals("/api/v1/auth/login", req.path)
        assertNull(req.getHeader("Authorization"))
        assertTrue(result is ApiResult.Success)
        val session = (result as ApiResult.Success).data
        assertEquals("jwt_123", session.token)
        assertEquals("gibran@ternak.id", session.email)
        assertEquals("jwt_123", tokenManager.sessionFlow.first()?.token)
    }

    @Test
    fun loginUnauthorizedDoesNotTriggerSessionExpiredCallback() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(401)
                .setBody("""{"success":false,"message":"Password salah"}""")
        )

        val result = authRepository.login("gibran@ternak.id", "wrong")

        assertTrue(result is ApiResult.Error)
        assertEquals("Password salah", (result as ApiResult.Error).message)
        assertEquals(0, unauthorizedCount)
    }

    @Test
    fun getHewanAttachesBearerTokenAndSearchParams() = runBlocking {
        tokenManager.saveSession(UserSession("jwt_abc", "u1", "gibran", "gibran@ternak.id"))
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    {
                      "success": true,
                      "message": "Data berhasil diambil!",
                      "data": [
                        {
                          "id": 7,
                          "nama": "Brahman A1",
                          "jenis": "Sapi",
                          "tanggal_lahir": "2024-05-10",
                          "harga": 24000000,
                          "status": "tersedia"
                        }
                      ]
                    }
                    """.trimIndent()
                )
        )

        val result = hewanRepository.getAll(search = " brahman ", status = HewanStatus.TERSEDIA)
        val req = server.takeRequest()

        assertEquals("Bearer jwt_abc", req.getHeader("Authorization"))
        assertEquals("brahman", req.requestUrl?.queryParameter("search"))
        assertEquals("tersedia", req.requestUrl?.queryParameter("status"))
        assertTrue(result is ApiResult.Success)
        val item = (result as ApiResult.Success).data.single()
        assertEquals("2024-05-10", item.tanggalLahir)
        assertEquals(HewanStatus.TERSEDIA, item.statusEnum)
    }

    @Test
    fun protectedRoute403TriggersUnauthorizedAndClearsToken() = runBlocking {
        tokenManager.saveSession(UserSession("expired_jwt", "u1", "gibran", "gibran@ternak.id"))
        server.enqueue(
            MockResponse()
                .setResponseCode(403)
                .setBody("""{"success":false,"message":"Token tidak valid atau kadaluarsa"}""")
        )

        val result = hewanRepository.getAll()

        assertTrue(result is ApiResult.Error)
        val err = result as ApiResult.Error
        assertTrue(err.isUnauthorized)
        assertEquals(403, err.statusCode)
        assertEquals(1, unauthorizedCount)
        assertNull(tokenManager.getTokenSync())
    }

    @Test
    fun updateAndDeleteHandleSerializationAndNotFound() = runBlocking {
        tokenManager.saveSession(UserSession("jwt_abc", "u1", "gibran", "gibran@ternak.id"))
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""{"success":true,"message":"Update berhasil","data":{"id":3,"nama":"Domba Garut","jenis":"Domba","tanggal_lahir":null,"harga":4500000,"status":"terjual"}}""")
        )
        server.enqueue(
            MockResponse()
                .setResponseCode(404)
                .setBody("""{"success":false,"message":"Hewan tidak ditemukan"}""")
        )

        val updated = hewanRepository.update(
            3,
            HewanRequest(
                nama = "Domba Garut",
                jenis = "Domba",
                tanggalLahir = "",
                harga = 4500000,
                status = HewanStatus.TERJUAL.apiValue
            )
        )
        val updateReq = server.takeRequest()
        assertTrue(updateReq.body.readUtf8().contains(""""tanggal_lahir":"""))
        assertTrue(updated is ApiResult.Success)
        assertEquals(HewanStatus.TERJUAL, (updated as ApiResult.Success).data.statusEnum)

        val deleted = hewanRepository.delete(999)
        assertTrue(deleted is ApiResult.Error)
        assertFalse((deleted as ApiResult.Error).isUnauthorized)
        assertEquals(404, deleted.statusCode)
        assertEquals("Hewan tidak ditemukan", deleted.message)
    }

    @Test
    fun getHewanAppliesLocalFilterFallbackWhenServerIgnoresQueryParams() = runBlocking {
        tokenManager.saveSession(UserSession("jwt_abc", "u1", "gibran", "gibran@ternak.id"))
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    {
                      "success": true,
                      "data": [
                        {"id":1,"nama":"Limosin A1","jenis":"Sapi","harga":24000000,"status":"tersedia"},
                        {"id":2,"nama":"Limosin A2","jenis":"Sapi","harga":23000000,"status":"terjual"},
                        {"id":3,"nama":"Garut B1","jenis":"Domba","harga":4500000,"status":"tersedia"}
                      ]
                    }
                    """.trimIndent()
                )
        )

        val result = hewanRepository.getAll(search = "limosin", status = HewanStatus.TERSEDIA)
        assertTrue(result is ApiResult.Success)
        val items = (result as ApiResult.Success).data
        assertEquals(1, items.size)
        assertEquals(1, items.first().id)
    }

    @Test
    fun errorParserFallsBackToExpressValidatorErrorsArray() {
        val raw = """{"success":false,"errors":[{"msg":"Password minimal 8 karakter","path":"password"}]}"""
        assertEquals("Password minimal 8 karakter", ApiErrorParser.parse(raw, 400))
        assertEquals("Data tidak ditemukan.", ApiErrorParser.parse("", 404))
    }
}
