package com.example.ucp2pam_0188

import com.example.ucp2pam_0188.data.model.HewanStatus
import com.example.ucp2pam_0188.data.remote.RetrofitClient
import com.example.ucp2pam_0188.data.repository.HewanRepository
import com.example.ucp2pam_0188.ui.hewan.HewanDetailViewModel
import com.example.ucp2pam_0188.ui.hewan.HewanFormViewModel
import com.example.ucp2pam_0188.ui.hewan.HewanListViewModel
import com.example.ucp2pam_0188.ui.hewan.HewanValidator
import com.example.ucp2pam_0188.ui.hewan.formatRupiah
import com.example.ucp2pam_0188.ui.hewan.formatTanggalIndo
import com.example.ucp2pam_0188.ui.hewan.isoDateToMillis
import com.example.ucp2pam_0188.ui.hewan.millisToIsoDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HewanViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var server: MockWebServer
    private lateinit var repository: HewanRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        server = MockWebServer()
        server.start()
        val api = RetrofitClient.createApiService(
            baseUrl = server.url("/api/v1/").toString(),
            tokenProvider = { "valid_jwt" },
            onUnauthorized = {}
        )
        repository = HewanRepository(api)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        server.shutdown()
    }

    @Test
    fun formattersAndValidatorsHandleEdgeCases() {
        assertEquals("Rp 24.500.000", formatRupiah(24_500_000))
        assertEquals("Rp 500", formatRupiah(500))
        assertEquals("10 Mei 2024", formatTanggalIndo("2024-05-10"))
        assertEquals("1 Des 2026", formatTanggalIndo("2026-12-01T08:00:00Z"))
        assertEquals("Belum dicatat", formatTanggalIndo(null))

        val millis = isoDateToMillis("2024-05-10")
        assertNotNull(millis)
        assertEquals("2024-05-10", millisToIsoDate(millis!!))

        assertNotNull(HewanValidator.validateNama("  "))
        assertNotNull(HewanValidator.validateJenis(""))
        assertNotNull(HewanValidator.validateHarga("0"))
        assertNotNull(HewanValidator.validateHarga("9999999999"))
        assertNull(HewanValidator.validateHarga("25000000"))
        assertNull(HewanValidator.validateTanggalLahir(""))
        assertNotNull(HewanValidator.validateTanggalLahir("2024-02-30"))
        assertNull(HewanValidator.validateTanggalLahir("2024-02-29"))
    }

    @Test
    fun listViewModelLoadsCountsAndFiltersBySearchAndStatus() {
        server.enqueue(
            MockResponse().setBody(
                """
                {
                  "success": true,
                  "data": [
                    {"id":1,"nama":"Limosin A1","jenis":"Sapi","tanggal_lahir":"2024-05-10","harga":24000000,"status":"tersedia"},
                    {"id":2,"nama":"Garut B2","jenis":"Domba","tanggal_lahir":null,"harga":4500000,"status":"terjual"}
                  ]
                }
                """.trimIndent()
            )
        )
        server.enqueue(
            MockResponse().setBody(
                """{"success":true,"data":[{"id":1,"nama":"Limosin A1","jenis":"Sapi","harga":24000000,"status":"tersedia"}]}"""
            )
        )

        val vm = HewanListViewModel(repository, searchDebounceMs = 0L)
        awaitUntil { vm.uiState.value.hasLoadedOnce && !vm.uiState.value.isLoading }

        assertEquals(2, vm.uiState.value.totalCount)
        assertEquals(1, vm.uiState.value.tersediaCount)
        assertEquals(1, vm.uiState.value.terjualCount)
        server.takeRequest()

        vm.onSearchQueryChange("limosin")
        vm.onStatusFilterChange(HewanStatus.TERSEDIA)
        awaitUntil { vm.uiState.value.items.size == 1 && !vm.uiState.value.isSearching }

        val req = server.takeRequest()
        assertEquals("Bearer valid_jwt", req.getHeader("Authorization"))
        assertEquals("limosin", req.requestUrl?.queryParameter("search"))
        assertEquals("tersedia", req.requestUrl?.queryParameter("status"))
        assertTrue(vm.uiState.value.isFiltered)
    }

    @Test
    fun formViewModelValidatesCreateAndClearsDateOnEdit() {
        val createVm = HewanFormViewModel(null, repository)
        createVm.submit()
        assertNotNull(createVm.uiState.value.namaError)
        assertNotNull(createVm.uiState.value.jenisError)
        assertNotNull(createVm.uiState.value.hargaError)
        assertEquals(0, server.requestCount)

        server.enqueue(
            MockResponse().setBody(
                """{"success":true,"data":{"id":5,"nama":"Etawa C1","jenis":"Kambing","tanggal_lahir":"2024-01-15","harga":3200000,"status":"tersedia"}}"""
            )
        )
        server.enqueue(
            MockResponse().setBody(
                """{"success":true,"message":"Update berhasil","data":{"id":5,"nama":"Etawa C1","jenis":"Kambing","tanggal_lahir":null,"harga":3500000,"status":"terjual"}}"""
            )
        )

        val editVm = HewanFormViewModel(5, repository)
        awaitUntil { !editVm.uiState.value.isLoadingInitial }
        assertEquals("Etawa C1", editVm.uiState.value.nama)
        server.takeRequest()

        editVm.onHargaChange("3.500.000")
        assertEquals("3500000", editVm.uiState.value.harga)
        assertEquals("Rp 3.500.000", editVm.uiState.value.hargaPreview)

        editVm.clearTanggalLahir()
        editVm.onStatusChange(HewanStatus.TERJUAL)
        editVm.submit()

        awaitUntil { editVm.uiState.value.savedMessage != null }
        val putReq = server.takeRequest()
        assertEquals("PUT", putReq.method)
        assertTrue(putReq.body.readUtf8().contains(""""tanggal_lahir":"""))
        assertEquals("Update berhasil", editVm.uiState.value.savedMessage)
    }

    @Test
    fun detailViewModelHandlesLoadAndDelete() {
        server.enqueue(
            MockResponse().setBody(
                """{"success":true,"data":{"id":9,"nama":"Bali D1","jenis":"Sapi","harga":18000000,"status":"tersedia"}}"""
            )
        )
        server.enqueue(
            MockResponse().setBody(
                """{"success":true,"message":"Data hewan berhasil dihapus"}"""
            )
        )

        val vm = HewanDetailViewModel(9, repository)
        awaitUntil { !vm.uiState.value.isLoading }
        assertEquals("Bali D1", vm.uiState.value.hewan?.nama)
        assertFalse(vm.uiState.value.isDeleting)

        vm.delete()
        awaitUntil { vm.uiState.value.deletedMessage != null }
        assertEquals("Data hewan berhasil dihapus", vm.uiState.value.deletedMessage)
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
