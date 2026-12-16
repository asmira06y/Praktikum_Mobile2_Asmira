package com.example.onlineservice.helpers

import android.app.Activity
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

object WindowInsetsHelper {
    /**
     * Configures a Toolbar as the Activity's SupportActionBar with back navigation
     * and applies status bar + navigation bar/IME insets cleanly across all screen sizes and Android versions.
     */
    fun setupToolbarAndInsets(
        activity: AppCompatActivity,
        toolbar: Toolbar,
        appBarView: View,
        bottomContentView: View,
        titleResId: Int? = null
    ) {
        activity.setSupportActionBar(toolbar)
        activity.supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            if (titleResId != null) {
                setTitle(titleResId)
            }
        }
        WindowCompat.getInsetsController(activity.window, activity.window.decorView)
            .isAppearanceLightStatusBars = false

        val initialAppBarTop = appBarView.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(appBarView) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.updatePadding(top = initialAppBarTop + bars.top)
            insets
        }

        applyBottomAndSideInsets(bottomContentView)
    }

    /**
     * Applies system bar + IME insets for activities without an AppBarLayout (e.g. LoginActivity, SplashScreenActivity).
     */
    fun applyEdgeToEdgePadding(
        activity: Activity,
        topView: View,
        bottomView: View,
        lightStatusBars: Boolean = true
    ) {
        WindowCompat.getInsetsController(activity.window, activity.window.decorView)
            .isAppearanceLightStatusBars = lightStatusBars

        val initialTop = topView.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(topView) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.updatePadding(top = initialTop + bars.top)
            insets
        }

        applyBottomAndSideInsets(bottomView)
    }

    fun applyBottomAndSideInsets(view: View) {
        val initialBottom = view.paddingBottom
        val initialLeft = view.paddingLeft
        val initialRight = view.paddingRight
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout() or
                    WindowInsetsCompat.Type.ime()
            )
            v.updatePadding(
                left = initialLeft + bars.left,
                right = initialRight + bars.right,
                bottom = initialBottom + bars.bottom
            )
            insets
        }
    }
}
