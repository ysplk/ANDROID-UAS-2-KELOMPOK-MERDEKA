package com.pei.sigaprentan.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.pei.sigaprentan.MainActivity
import com.pei.sigaprentan.data.local.SessionManager
import com.pei.sigaprentan.data.model.UiState
import com.pei.sigaprentan.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: AuthViewModel by viewModels()
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionManager = SessionManager(this)

        if (sessionManager.isLoggedIn()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupObservers()
        setupListeners()
    }

    private fun setupObservers() {
        viewModel.loginState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> {
                    binding.progressBarAuth.visibility = View.VISIBLE
                    binding.btnLogin.isEnabled = false
                }
                is UiState.Success -> {
                    binding.progressBarAuth.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                    val role = if (state.data.user.email.contains("petugas") || state.data.user.email.contains("admin")) "admin" else "citizen"
                    sessionManager.saveAuthToken(state.data.token)
                    sessionManager.saveUser(state.data.user.name, state.data.user.email, role)
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
                is UiState.Error -> {
                    binding.progressBarAuth.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG).show()
                }
                else -> {
                    binding.progressBarAuth.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                }
            }
        }
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            var isValid = true
            if (email.isEmpty()) {
                binding.tilEmail.error = "Email wajib diisi"
                isValid = false
            } else {
                binding.tilEmail.error = null
            }

            if (password.length < 6) {
                binding.tilPassword.error = "Password minimal 6 karakter"
                isValid = false
            } else {
                binding.tilPassword.error = null
            }

            if (isValid) {
                viewModel.login(email, password)
            }
        }

        binding.btnGotoRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.btnDemoWarga1.setOnClickListener {
            binding.etEmail.setText("warga1@sigap.com")
            binding.etPassword.setText("password123")
            viewModel.login("warga1@sigap.com", "password123")
        }

        binding.btnDemoWarga2.setOnClickListener {
            binding.etEmail.setText("warga2@sigap.com")
            binding.etPassword.setText("password123")
            viewModel.login("warga2@sigap.com", "password123")
        }

        binding.btnDemoPetugas.setOnClickListener {
            binding.etEmail.setText("petugas@sigap.com")
            binding.etPassword.setText("password123")
            viewModel.login("petugas@sigap.com", "password123")
        }
    }
}
