package com.example.news.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.news.data.model.Article
import com.example.news.data.repository.NewsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Sealed interface untuk merepresentasikan 3 kondisi UI:
 * - Loading : sedang memuat data (tampilkan indikator loading)
 * - Success : data berhasil dimuat (tampilkan daftar berita)
 * - Error   : terjadi kesalahan (tampilkan pesan error + tombol Retry)
 */
sealed interface NewsUiState {
    object Loading : NewsUiState
    data class Success(val articles: List<Article>) : NewsUiState
    data class Error(val message: String) : NewsUiState
}

/**
 * ViewModel mengelola state aplikasi dan logika bisnis.
 * State disimpan dalam StateFlow agar UI (Compose) bisa "mengamati"
 * perubahan data secara reaktif.
 */
class NewsViewModel : ViewModel() {

    private val repository = NewsRepository()

    private val _homeState = MutableStateFlow<NewsUiState>(NewsUiState.Loading)
    val homeState: StateFlow<NewsUiState> = _homeState.asStateFlow()

    private val _searchState = MutableStateFlow<NewsUiState>(NewsUiState.Success(emptyList()))
    val searchState: StateFlow<NewsUiState> = _searchState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _selectedArticle = MutableStateFlow<Article?>(null)
    val selectedArticle: StateFlow<Article?> = _selectedArticle.asStateFlow()

    init {
        loadTopHeadlines()
    }


    fun loadTopHeadlines() {
        viewModelScope.launch {
            _homeState.value = NewsUiState.Loading
            try {
                val articles = repository.getTopHeadlines().filterValid()
                _homeState.value = NewsUiState.Success(articles)
            } catch (e: Exception) {
                _homeState.value = NewsUiState.Error(
                    "Gagal memuat berita. Periksa koneksi internet Anda."
                )
            }
        }
    }


    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                val articles = repository.getTopHeadlines().filterValid()
                _homeState.value = NewsUiState.Success(articles)
            } catch (e: Exception) {
                _homeState.value = NewsUiState.Error(
                    "Gagal memuat berita. Periksa koneksi internet Anda."
                )
            } finally {
                _isRefreshing.value = false
            }
        }
    }


    fun searchNews(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _searchState.value = NewsUiState.Loading
            try {
                val articles = repository.searchNews(query).filterValid()
                _searchState.value = NewsUiState.Success(articles)
            } catch (e: Exception) {
                _searchState.value = NewsUiState.Error(
                    "Gagal mencari berita. Periksa koneksi internet Anda."
                )
            }
        }
    }


    fun selectArticle(article: Article) {
        _selectedArticle.value = article
    }


    private fun List<Article>.filterValid(): List<Article> =
        this.filter { !it.title.isNullOrBlank() && it.title != "[Removed]" }
}