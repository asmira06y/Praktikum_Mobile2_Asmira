package com.example.onlineservice.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.onlineservice.R
import com.example.onlineservice.databinding.ActivityDetailJasaBinding
import com.example.onlineservice.helpers.Config
import com.example.onlineservice.helpers.WindowInsetsHelper
import com.example.onlineservice.helpers.getSerializableCompat
import com.example.onlineservice.models.Jasa

class DetailJasaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailJasaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailJasaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        WindowInsetsHelper.setupToolbarAndInsets(
            this,
            binding.appBar.toolbar,
            binding.appBar.appBarLayout,
            binding.contentContainer,
            R.string.detail_jasa
        )

        val receiveJasa = intent.getSerializableCompat<Jasa>(Config.EXTRA_JASA)
        if (receiveJasa != null) {
            binding.tvNamaJasa.text = receiveJasa.namaJasa
            binding.tvPenyedia.text = receiveJasa.namaPenyedia
            binding.tvKontak.text = receiveJasa.nomorHP
            binding.tvDeskripsiSingkat.text = receiveJasa.deskripsiSingkat
            binding.tvUraianDeskripsi.text = receiveJasa.uraianDeskripsi
            binding.tvRating.text = receiveJasa.rating.toString()
            Glide.with(this)
                .load(Config.IMAGE_URL + receiveJasa.gambar)
                .placeholder(R.drawable.ic_baseline_broken_image_24)
                .error(R.drawable.ic_baseline_broken_image_24)
                .into(binding.imgJasa)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
