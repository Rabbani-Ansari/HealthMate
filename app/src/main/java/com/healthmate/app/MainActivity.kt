package com.healthmate.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable edge-to-edge display
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
        
        setContentView(R.layout.activity_main)

        // Apply window insets for proper padding handled by Fragments mostly, but Nav needs it too
        val rootView = findViewById<androidx.coordinatorlayout.widget.CoordinatorLayout>(R.id.rootLayout)
        val navHostFragmentView = findViewById<androidx.fragment.app.FragmentContainerView>(R.id.nav_host_fragment)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)

        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(rootView) { _, insets ->
            val systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            
            // Apply top inset (status bar) to the fragment container so content doesn't overlap
            navHostFragmentView.setPadding(0, systemBars.top, 0, 0)
            
            // Apply bottom inset (navigation bar) to bottom nav view so it sits above gesture pill
            bottomNav.setPadding(0, 0, 0, systemBars.bottom)
            
            insets
        }

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        
        // bottomNav is already defined above
        bottomNav.setupWithNavController(navController)
    }

}