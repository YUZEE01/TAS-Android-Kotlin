package com.faris.tasapplication

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.faris.tasapplication.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupBottomNavigation()

        // Set default fragment
        if (savedInstanceState == null) {
            binding.bottomNav.selectedItemId = R.id.nav_explore
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            val fragment: Fragment = when (item.itemId) {
                R.id.nav_explore -> ExploreFragment()
                R.id.nav_add -> AddSpotFragment()
                R.id.nav_favorite -> FavoriteFragment()
                else -> ExploreFragment()
            }
            loadFragment(fragment)
            true
        }
    }

    fun navigateToAddSpot(lat: Double, lng: Double) {
        val fragment = AddSpotFragment().apply {
            arguments = Bundle().apply {
                putDouble("lat", lat)
                putDouble("lng", lng)
            }
        }
        binding.bottomNav.selectedItemId = R.id.nav_add
        loadFragment(fragment)
    }

    fun navigateToTab(itemId: Int) {
        binding.bottomNav.selectedItemId = itemId
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}