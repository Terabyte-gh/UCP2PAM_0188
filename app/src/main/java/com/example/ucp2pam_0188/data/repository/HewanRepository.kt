package com.example.ucp2pam_0188.data.repository

import com.example.ucp2pam_0188.data.model.ApiResult
import com.example.ucp2pam_0188.data.model.HewanDto
import com.example.ucp2pam_0188.data.model.HewanRequest
import com.example.ucp2pam_0188.data.model.HewanStatus
import com.example.ucp2pam_0188.data.model.safeApiCall
import com.example.ucp2pam_0188.data.remote.ApiService

class HewanRepository(
    private val apiService: ApiService
) {
    suspend fun getAll(
        search: String? = null,
        status: HewanStatus? = null
    ): ApiResult<List<HewanDto>> {
        val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
        return safeApiCall(
            call = { apiService.getHewan(search = cleanSearch, status = status?.apiValue) },
            messageOf = { it.message },
            transform = { body ->
                // Fallback lokal menjaga search/filter tetap akurat jika backend tidak memproses query params
                body.data.filter { item ->
                    val matchesStatus = status == null || item.statusEnum == status
                    val matchesSearch = cleanSearch == null ||
                        item.nama.contains(cleanSearch, ignoreCase = true) ||
                        item.jenis.contains(cleanSearch, ignoreCase = true)
                    matchesStatus && matchesSearch
                }
            }
        )
    }

    suspend fun getById(id: Int): ApiResult<HewanDto> =
        safeApiCall(
            call = { apiService.getHewanById(id) },
            messageOf = { it.message },
            transform = { it.data }
        )

    suspend fun create(request: HewanRequest): ApiResult<HewanDto> =
        safeApiCall(
            call = { apiService.createHewan(request) },
            messageOf = { it.message },
            transform = { it.data }
        )

    suspend fun update(id: Int, request: HewanRequest): ApiResult<HewanDto> =
        safeApiCall(
            call = { apiService.updateHewan(id, request) },
            messageOf = { it.message },
            transform = { it.data }
        )

    suspend fun delete(id: Int): ApiResult<String> =
        safeApiCall(
            call = { apiService.deleteHewan(id) },
            messageOf = { it.message },
            transform = { it.message ?: "Data hewan berhasil dihapus" }
        )
}
