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
import com.pei.sigaprentan.databinding.ActivityRegisterBinding

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: AuthViewModel by viewModels()
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        sessionManager = SessionManager(this)

        setupObservers()
        setupListeners()
    }

    private fun setupObservers() {
        viewModel.loginState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> {
                    binding.progressBarReg.visibility = View.VISIBLE
                    binding.btnRegister.isEnabled = false
                }
                is UiState.Success -> {
                    binding.progressBarReg.visibility = View.GONE
                    binding.btnRegister.isEnabled = true
                    val role = if (binding.rbOfficer.isChecked) "admin" else "citizen"
                    sessionManager.saveAuthToken(state.data.token)
                    sessionManager.saveUser(state.data.user.name, state.data.user.email, role)
                    startActivity(Intent(this, MainActivity::class.java))
                    finishAffinity()
                }
                is UiState.Error -> {
                    binding.progressBarReg.visibility = View.GONE
                    binding.btnRegister.isEnabled = true
                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG).show()
                }
                else -> {
                    binding.progressBarReg.visibility = View.GONE
                    binding.btnRegister.isEnabled = true
                }
            }
        }
    }

    private fun setupListeners() {
        binding.btnRegister.setOnClickListener {
            val name = binding.etRegName.text.toString().trim()
            val email = binding.etRegEmail.text.toString().trim()
            val password = binding.etRegPassword.text.toString().trim()

            var isValid = true
            if (name.isEmpty()) {
                binding.tilRegName.error = "Nama lengkap wajib diisi"
                isValid = false
            } else {
                binding.tilRegName.error = null
            }

            if (email.isEmpty()) {
                binding.tilRegEmail.error = "Email wajib diisi"
                isValid = false
            } else {
                binding.tilRegEmail.error = null
            }

            if (password.length < 6) {
                binding.tilRegPassword.error = "Password minimal 6 karakter"
                isValid = false
            } else {
                binding.tilRegPassword.error = null
            }

            if (isValid) {
                viewModel.register(name, email, password)
            }
        }
    }
}
