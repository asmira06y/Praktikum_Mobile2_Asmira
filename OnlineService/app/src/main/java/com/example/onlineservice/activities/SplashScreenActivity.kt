package com.example.onlineservice.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import androidx.appcompat.app.AppCompatActivity
import com.example.onlineservice.databinding.ActivitySplashScreenBinding
import com.example.onlineservice.helpers.Config
import com.example.onlineservice.helpers.SessionHandler

class SplashScreenActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashScreenBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val session = SessionHandler(applicationContext)
        Handler(mainLooper).postDelayed({
            val nextActivity = if (session.isLoggedIn()) {
                MainActivity::class.java
            } else {
                LoginActivity::class.java
            }
            startActivity(Intent(this@SplashScreenActivity, nextActivity))
            finish()
        }, Config.SPLASH_SCREEN_DELAY)
    }
}
