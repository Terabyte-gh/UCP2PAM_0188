package com.example.ucp2pam_0188.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0188.data.model.ApiResult
import com.example.ucp2pam_0188.data.model.HewanDto
import com.example.ucp2pam_0188.data.model.HewanStatus
import com.example.ucp2pam_0188.data.repository.HewanRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanListUiState(
    val items: List<HewanDto> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: HewanStatus? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isSearching: Boolean = false,
    val hasLoadedOnce: Boolean = false,
    val errorMessage: String? = null,
    val feedbackMessage: String? = null
) {
    val isFiltered: Boolean
        get() = searchQuery.isNotBlank() || selectedStatus != null

    val totalCount: Int
        get() = items.size

    val tersediaCount: Int
        get() = items.count { it.statusEnum == HewanStatus.TERSEDIA }

    val terjualCount: Int
        get() = items.count { it.statusEnum == HewanStatus.TERJUAL }
}

class HewanListViewModel(
    private val hewanRepository: HewanRepository,
    private val searchDebounceMs: Long = 350L
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanListUiState())
    val uiState: StateFlow<HewanListUiState> = _uiState.asStateFlow()

    private var fetchJob: Job? = null

    init {
        loadHewan(showPullRefresh = false)
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query, errorMessage = null) }
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            if (searchDebounceMs > 0L) delay(searchDebounceMs)
            executeFetch(showPullRefresh = false)
        }
    }

    fun submitSearch() {
        loadHewan(showPullRefresh = false)
    }

    fun clearSearch() {
        if (_uiState.value.searchQuery.isEmpty()) return
        _uiState.update { it.copy(searchQuery = "", errorMessage = null) }
        loadHewan(showPullRefresh = false)
    }

    fun onStatusFilterChange(status: HewanStatus?) {
        if (_uiState.value.selectedStatus == status) return
        _uiState.update { it.copy(selectedStatus = status, errorMessage = null) }
        loadHewan(showPullRefresh = false)
    }

    fun resetFilters() {
        _uiState.update { it.copy(searchQuery = "", selectedStatus = null, errorMessage = null) }
        loadHewan(showPullRefresh = false)
    }

    fun refresh(showPullRefresh: Boolean = true) {
        loadHewan(showPullRefresh = showPullRefresh)
    }

    fun showFeedbackAndRefresh(message: String) {
        _uiState.update { it.copy(feedbackMessage = message) }
        loadHewan(showPullRefresh = false)
    }

    fun dismissFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    private fun loadHewan(showPullRefresh: Boolean) {
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            executeFetch(showPullRefresh = showPullRefresh)
        }
    }

    private suspend fun executeFetch(showPullRefresh: Boolean) {
        val current = _uiState.value
        _uiState.update {
            it.copy(
                isLoading = !current.hasLoadedOnce && !showPullRefresh,
                isRefreshing = showPullRefresh,
                isSearching = current.hasLoadedOnce && !showPullRefresh,
                errorMessage = null
            )
        }

        val query = current.searchQuery
        val status = current.selectedStatus
        when (val result = hewanRepository.getAll(search = query, status = status)) {
            is ApiResult.Success -> {
                _uiState.update {
                    it.copy(
                        items = result.data,
                        isLoading = false,
                        isRefreshing = false,
                        isSearching = false,
                        hasLoadedOnce = true,
                        errorMessage = null
                    )
                }
            }
            is ApiResult.Error -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        isSearching = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    companion object {
        fun factory(hewanRepository: HewanRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    HewanListViewModel(hewanRepository) as T
            }
    }
}
