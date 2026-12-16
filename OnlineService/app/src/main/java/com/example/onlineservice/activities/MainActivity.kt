package com.example.onlineservice.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.example.onlineservice.R
import com.example.onlineservice.databinding.ActivityMainBinding
import com.example.onlineservice.databinding.NavHeaderBinding
import com.example.onlineservice.helpers.Config
import com.example.onlineservice.helpers.SessionHandler
import com.example.onlineservice.helpers.WindowInsetsHelper
import com.example.onlineservice.models.User
import com.google.android.material.navigation.NavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding
    private lateinit var session: SessionHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.appBarMain.toolbar)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false
        ViewCompat.setOnApplyWindowInsetsListener(binding.appBarMain.appBarLayout) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.updatePadding(top = bars.top)
            insets
        }
        WindowInsetsHelper.applyBottomAndSideInsets(binding.appBarMain.contentMain.root)
        val navHeader = binding.navView.getHeaderView(0)
        val initialHeaderTop = navHeader.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(binding.navView) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            navHeader.updatePadding(top = initialHeaderTop + bars.top)
            v.updatePadding(bottom = bars.bottom)
            insets
        }

        val drawerLayout: DrawerLayout = binding.drawerLayout
        val navView: NavigationView = binding.navView
        val navController = findNavController(R.id.nav_host_fragment_content_main)
        appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.nav_home,
                R.id.nav_user_services,
                R.id.nav_user_profile,
                R.id.nav_logout
            ),
            drawerLayout
        )
        setupActionBarWithNavController(navController, appBarConfiguration)
        navView.setupWithNavController(navController)

        navView.menu.findItem(R.id.nav_logout).setOnMenuItemClickListener {
            drawerLayout.closeDrawers()
            logoutDialog()
            true
        }

        session = SessionHandler(applicationContext)
        updateNavHeader()
    }

    override fun onResume() {
        super.onResume()
        updateNavHeader()
    }

    fun updateNavHeader() {
        val user: User? = session.getUser()
        if (user != null) {
            val headerView = binding.navView.getHeaderView(0)
            val headerBinding = NavHeaderBinding.bind(headerView)
            val url = if (!user.gambar.isNullOrEmpty()) {
                Config.PROFILE_IMAGE_URL + user.gambar
            } else {
                ""
            }
            Glide.with(applicationContext)
                .load(url)
                .apply(
                    RequestOptions()
                        .placeholder(R.drawable.user)
                        .error(R.drawable.user)
                )
                .into(headerBinding.ivUser)
            headerBinding.tvName.text = user.nama
            headerBinding.tvEmail.text = user.email
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_content_main)
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }

    private fun logoutDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Keluar Akun")
        builder.setMessage("Apakah anda yakin keluar dari akun saat ini?")
        builder.setIcon(R.drawable.ic_baseline_exit_to_app_24)
        builder.setPositiveButton("Ya") { dialog, _ ->
            dialog.dismiss()
            session.removeUser()
            val intent = Intent(applicationContext, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
        builder.setNegativeButton("Tidak") { dialog, _ ->
            dialog.dismiss()
        }
        val alertDialog: AlertDialog = builder.create()
        alertDialog.show()
    }
}
