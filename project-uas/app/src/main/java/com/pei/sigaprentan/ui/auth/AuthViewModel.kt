package com.pei.sigaprentan.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pei.sigaprentan.data.model.AuthResponse
import com.pei.sigaprentan.data.model.UiState
import com.pei.sigaprentan.data.repository.SigapRepository
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val repository = SigapRepository()

    private val _loginState = MutableLiveData<UiState<AuthResponse>>()
    val loginState: LiveData<UiState<AuthResponse>> = _loginState

    fun login(email: String, pass: String) {
        _loginState.value = UiState.Loading
        viewModelScope.launch {
            val response = repository.login(email, pass)
            if (response?.status == "success" && response.data != null) {
                _loginState.value = UiState.Success(response.data)
            } else {
                _loginState.value = UiState.Error(response?.message ?: "Login gagal", response?.errors)
            }
        }
    }

    fun register(name: String, email: String, pass: String) {
        _loginState.value = UiState.Loading
        viewModelScope.launch {
            val response = repository.register(name, email, pass)
            if (response?.status == "success" && response.data != null) {
                _loginState.value = UiState.Success(response.data)
            } else {
                _loginState.value = UiState.Error(response?.message ?: "Registrasi gagal", response?.errors)
            }
        }
    }
}
