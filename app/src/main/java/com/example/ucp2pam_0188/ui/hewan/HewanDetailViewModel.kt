package com.example.ucp2pam_0188.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0188.data.model.ApiResult
import com.example.ucp2pam_0188.data.model.HewanDto
import com.example.ucp2pam_0188.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanDetailUiState(
    val hewan: HewanDto? = null,
    val isLoading: Boolean = true,
    val isDeleting: Boolean = false,
    val errorMessage: String? = null,
    val actionError: String? = null,
    val noticeMessage: String? = null,
    val deletedMessage: String? = null
)

class HewanDetailViewModel(
    private val hewanId: Int,
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanDetailUiState())
    val uiState: StateFlow<HewanDetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null, actionError = null) }
        viewModelScope.launch {
            when (val result = hewanRepository.getById(hewanId)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(hewan = result.data, isLoading = false, errorMessage = null)
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun delete() {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(isDeleting = true, actionError = null) }
        viewModelScope.launch {
            when (val result = hewanRepository.delete(hewanId)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isDeleting = false, deletedMessage = result.data)
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(isDeleting = false, actionError = result.message)
                    }
                }
            }
        }
    }

    fun showNoticeAndReload(message: String) {
        _uiState.update { it.copy(noticeMessage = message) }
        load()
    }

    fun dismissNotice() {
        _uiState.update { it.copy(noticeMessage = null) }
    }

    fun consumeDeleted() {
        _uiState.update { it.copy(deletedMessage = null) }
    }

    companion object {
        fun factory(hewanId: Int, hewanRepository: HewanRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    HewanDetailViewModel(hewanId, hewanRepository) as T
            }
    }
}
