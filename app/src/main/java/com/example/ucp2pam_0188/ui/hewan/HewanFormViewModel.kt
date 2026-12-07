package com.example.ucp2pam_0188.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0188.data.model.ApiResult
import com.example.ucp2pam_0188.data.model.HewanRequest
import com.example.ucp2pam_0188.data.model.HewanStatus
import com.example.ucp2pam_0188.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanFormUiState(
    val isEditMode: Boolean = false,
    val isLoadingInitial: Boolean = false,
    val loadError: String? = null,
    val nama: String = "",
    val jenis: String = "",
    val harga: String = "",
    val tanggalLahir: String = "",
    val status: HewanStatus = HewanStatus.TERSEDIA,
    val namaError: String? = null,
    val jenisError: String? = null,
    val hargaError: String? = null,
    val tanggalLahirError: String? = null,
    val isSubmitting: Boolean = false,
    val submitError: String? = null,
    val savedMessage: String? = null
) {
    val hargaPreview: String?
        get() {
            val numeric = harga.toLongOrNull() ?: return null
            if (numeric < 1 || numeric > HewanValidator.MAX_HARGA) return null
            return formatRupiah(numeric)
        }
}

class HewanFormViewModel(
    private val hewanId: Int?,
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HewanFormUiState(
            isEditMode = hewanId != null,
            isLoadingInitial = hewanId != null
        )
    )
    val uiState: StateFlow<HewanFormUiState> = _uiState.asStateFlow()

    init {
        if (hewanId != null) {
            loadInitial(hewanId)
        }
    }

    fun retryLoad() {
        hewanId?.let(::loadInitial)
    }

    private fun loadInitial(id: Int) {
        _uiState.update { it.copy(isLoadingInitial = true, loadError = null) }
        viewModelScope.launch {
            when (val result = hewanRepository.getById(id)) {
                is ApiResult.Success -> {
                    val data = result.data
                    _uiState.update {
                        it.copy(
                            isLoadingInitial = false,
                            loadError = null,
                            nama = data.nama,
                            jenis = data.jenis,
                            harga = data.harga.toString(),
                            tanggalLahir = data.tanggalLahir.orEmpty(),
                            status = data.statusEnum
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(isLoadingInitial = false, loadError = result.message)
                    }
                }
            }
        }
    }

    fun onNamaChange(value: String) {
        _uiState.update { it.copy(nama = value, namaError = null, submitError = null) }
    }

    fun onJenisChange(value: String) {
        _uiState.update { it.copy(jenis = value, jenisError = null, submitError = null) }
    }

    fun onHargaChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(10)
        _uiState.update { it.copy(harga = digitsOnly, hargaError = null, submitError = null) }
    }

    fun onTanggalLahirChange(value: String) {
        _uiState.update { it.copy(tanggalLahir = value, tanggalLahirError = null, submitError = null) }
    }

    fun onTanggalLahirPicked(utcMillis: Long) {
        _uiState.update {
            it.copy(
                tanggalLahir = millisToIsoDate(utcMillis),
                tanggalLahirError = null,
                submitError = null
            )
        }
    }

    fun clearTanggalLahir() {
        _uiState.update { it.copy(tanggalLahir = "", tanggalLahirError = null, submitError = null) }
    }

    fun onStatusChange(status: HewanStatus) {
        _uiState.update { it.copy(status = status, submitError = null) }
    }

    fun submit() {
        val current = _uiState.value
        if (current.isSubmitting || current.isLoadingInitial) return

        val namaErr = HewanValidator.validateNama(current.nama)
        val jenisErr = HewanValidator.validateJenis(current.jenis)
        val hargaErr = HewanValidator.validateHarga(current.harga)
        val tanggalErr = HewanValidator.validateTanggalLahir(current.tanggalLahir)

        if (namaErr != null || jenisErr != null || hargaErr != null || tanggalErr != null) {
            _uiState.update {
                it.copy(
                    namaError = namaErr,
                    jenisError = jenisErr,
                    hargaError = hargaErr,
                    tanggalLahirError = tanggalErr,
                    submitError = null
                )
            }
            return
        }

        val cleanDate = current.tanggalLahir.trim()
        val request = HewanRequest(
            nama = current.nama.trim(),
            jenis = current.jenis.trim(),
            // String kosong saat edit memberi sinyal ke backend agar tanggal_lahir dikosongkan ke null
            tanggalLahir = if (hewanId != null) cleanDate else cleanDate.ifEmpty { null },
            harga = current.harga.trim().toInt(),
            status = current.status.apiValue
        )

        _uiState.update { it.copy(isSubmitting = true, submitError = null) }

        viewModelScope.launch {
            val result = if (hewanId == null) {
                hewanRepository.create(request)
            } else {
                hewanRepository.update(hewanId, request)
            }

            when (result) {
                is ApiResult.Success -> {
                    val defaultMsg = if (hewanId == null) {
                        "Data berhasil ditambahkan!"
                    } else {
                        "Update berhasil"
                    }
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            savedMessage = result.message ?: defaultMsg
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, submitError = result.message)
                    }
                }
            }
        }
    }

    fun consumeSaved() {
        _uiState.update { it.copy(savedMessage = null) }
    }

    companion object {
        fun factory(
            hewanId: Int?,
            hewanRepository: HewanRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    HewanFormViewModel(hewanId, hewanRepository) as T
            }
    }
}
