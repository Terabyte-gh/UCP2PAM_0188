package com.example.ucp2pam_0188.data.model

import com.google.gson.annotations.SerializedName

enum class HewanStatus(val apiValue: String, val label: String) {
    TERSEDIA("tersedia", "Tersedia"),
    TERJUAL("terjual", "Terjual");

    companion object {
        fun fromApi(value: String?): HewanStatus =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: TERSEDIA
    }
}

data class HewanDto(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = HewanStatus.TERSEDIA.apiValue,
    val createdAt: String? = null,
    val updatedAt: String? = null
) {
    val statusEnum: HewanStatus
        get() = HewanStatus.fromApi(status)
}

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = HewanStatus.TERSEDIA.apiValue
)

data class HewanListResponse(
    val success: Boolean = true,
    val message: String? = null,
    val data: List<HewanDto> = emptyList()
)

data class HewanDetailResponse(
    val success: Boolean = true,
    val message: String? = null,
    val data: HewanDto? = null
)

data class MessageResponse(
    val success: Boolean = true,
    val message: String? = null
)
