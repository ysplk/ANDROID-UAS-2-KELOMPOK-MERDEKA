package com.pei.sigaprentan.data.model

sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    object Empty : UiState<Nothing>()
    data class Error(val message: String, val errors: Map<String, List<String>>? = null) : UiState<Nothing>()
}
