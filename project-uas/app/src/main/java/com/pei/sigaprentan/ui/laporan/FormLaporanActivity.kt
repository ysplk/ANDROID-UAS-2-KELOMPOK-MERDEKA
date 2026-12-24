package com.pei.sigaprentan.ui.laporan

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.pei.sigaprentan.data.local.SessionManager
import com.pei.sigaprentan.data.model.TriaseCalculator
import com.pei.sigaprentan.databinding.ActivityFormLaporanBinding

class FormLaporanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormLaporanBinding
    private val viewModel: LaporanViewModel by viewModels()
    private lateinit var sessionManager: SessionManager

    private val opsiJudul = listOf(
        "Kebakaran / Asap Tebal",
        "Banjir / Air Naik",
        "Lansia / Balita Terjebak",
        "Butuh Evakuasi Medis",
        "Bangunan Roboh / Gempa",
        "Butuh Logistik / Pangan",
        "Lainnya"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormLaporanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        sessionManager = SessionManager(this)

        binding.toolbarForm.setNavigationOnClickListener { finish() }

        setupDropdown()
        setupListeners()
        setupObservers()
    }

    private fun setupDropdown() {
        val adapterJudul = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            opsiJudul
        )
        binding.actJudul.setAdapter(adapterJudul)
        binding.actJudul.setText(opsiJudul[0], false) // default terisi agar cepat
    }

    private fun setupObservers() {
        viewModel.operationResult.observe(this) { success ->
            binding.btnSubmit.isEnabled = true
            binding.btnSubmit.text = "Kirim Laporan"

            if (success == true) {
                Toast.makeText(this, "Laporan darurat berhasil dikirim!", Toast.LENGTH_SHORT).show()
                finish()
            } else if (success == false) {
                Snackbar.make(
                    binding.root,
                    "Gagal mengirim laporan. Cek koneksi atau Logcat.",
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun setupListeners() {
        binding.btnSubmit.setOnClickListener {
            submitReport()
        }
    }

    private fun submitReport() {
        val lokasi = binding.etLokasi.text.toString().trim()
        if (lokasi.isEmpty()) {
            binding.tilLokasi.error = "Lokasi wajib diisi"
            Snackbar.make(binding.root, "Mohon isi lokasi atau patokan darurat", Snackbar.LENGTH_SHORT).show()
            return
        }
        binding.tilLokasi.error = null

        val userJudul = binding.actJudul.text.toString().trim()
        val userDeskripsi = binding.etDeskripsi.text.toString().trim()

        val adaLansiaBalita = binding.chipLansiaBalita.isChecked
        val adaDisabilitas = binding.chipDisabilitas.isChecked

        val levelAncaman = when {
            binding.rbAncamanTinggi.isChecked -> 5
            binding.rbAncamanSedang.isChecked -> 3
            else -> 1
        }
        val levelAkses = 2

        val hasilTriase = TriaseCalculator.hitung(
            adaLansiaBalita,
            adaDisabilitas,
            levelAncaman,
            levelAkses
        )

        val judul = if (userJudul.isNotEmpty()) userJudul else "Evakuasi Darurat di $lokasi"
        val deskripsi = if (userDeskripsi.isNotEmpty()) {
            userDeskripsi
        } else {
            "Kondisi darurat dilaporkan di $lokasi. Kebutuhan prioritas: " +
                    "${if (adaLansiaBalita) "Lansia/Balita " else ""}" +
                    "${if (adaDisabilitas) "Disabilitas" else ""}."
        }

        val kategoriId = when {
            adaLansiaBalita -> 1
            adaDisabilitas -> 3
            else -> 2
        }

        // Disable tombol sementara agar tidak double submit
        binding.btnSubmit.isEnabled = false
        binding.btnSubmit.text = "Mengirim..."

        viewModel.createLaporan(
            judul = judul,
            deskripsi = deskripsi,
            lokasi = lokasi,
            kategoriRentanId = kategoriId,
            statusTriage = hasilTriase.statusTriage,
            jumlahJiwaRentan = if (adaLansiaBalita || adaDisabilitas) 5 else 2,
            buktiFotoUrl = "https://images.unsplash.com/photo-1547683905",
            userEmail = sessionManager.getUserEmail(),
            userName = sessionManager.getUserName()
        )
    }
}
