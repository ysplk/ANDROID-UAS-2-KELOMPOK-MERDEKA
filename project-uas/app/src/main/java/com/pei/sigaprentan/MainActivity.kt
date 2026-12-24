package com.pei.sigaprentan

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.pei.sigaprentan.data.local.SessionManager
import com.pei.sigaprentan.databinding.ActivityMainBinding
import com.pei.sigaprentan.ui.auth.LoginActivity
import com.pei.sigaprentan.ui.home.HomeFragment
import com.pei.sigaprentan.ui.laporan.FormLaporanActivity
import com.pei.sigaprentan.ui.laporan.LaporanViewModel
import com.pei.sigaprentan.ui.profile.ProfileFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: LaporanViewModel by viewModels()
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionManager = SessionManager(this)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbarMain)

        updateToolbarTitle()

        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
        }

        setupBottomNav()
    }

    private fun updateToolbarTitle() {
        val isOfficer = sessionManager.getUserRole() == "admin" || sessionManager.getUserRole() == "volunteer"
        val roleLabel = if (isOfficer) "Petugas / Relawan" else "Warga Pelapor"
        supportActionBar?.title = "SiagaWarga"
        supportActionBar?.subtitle = "${sessionManager.getUserName()} ($roleLabel)"
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(binding.fragmentContainer.id, fragment)
            .commit()
    }

    private fun setupBottomNav() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    loadFragment(HomeFragment())
                    true
                }
                R.id.nav_add -> {
                    val isOfficer = sessionManager.getUserRole() == "admin" || sessionManager.getUserRole() == "volunteer"
                    if (isOfficer) {
                        MaterialAlertDialogBuilder(this)
                            .setTitle("Informasi Petugas")
                            .setMessage("Akun Petugas / Relawan bertugas memverifikasi, meninjau, dan menyalurkan bantuan laporan, bukan menginput laporan baru.")
                            .setPositiveButton("Mengerti", null)
                            .show()
                    } else {
                        startActivity(Intent(this, FormLaporanActivity::class.java))
                    }
                    false
                }
                R.id.nav_profile -> {
                    loadFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_profile) {
            binding.bottomNav.selectedItemId = R.id.nav_profile
            return true
        }
        if (item.itemId == R.id.action_logout) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Keluar Akun (Logout)")
                .setMessage("Apakah Anda yakin ingin keluar dari sesi aplikasi SiagaWarga?")
                .setPositiveButton("Keluar") { _, _ ->
                    sessionManager.logout()
                    val intent = Intent(this, LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Batal", null)
                .show()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
