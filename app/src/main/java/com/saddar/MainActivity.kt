package com.saddar

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.viewpager2.widget.ViewPager2
import com.saddar.databinding.ActivityMainBinding
import com.saddar.ui.main.MainPagerAdapter
import dagger.hilt.android.AndroidEntryPoint
import androidx.core.view.get

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        val pagerAdapter = MainPagerAdapter(this)
        binding.viewPager.adapter = pagerAdapter
        binding.viewPager.isUserInputEnabled = false // nav via bottom bar only

        binding.bottomNav.setOnItemSelectedListener { item ->
            val pos = when (item.itemId) {
                R.id.nav_home -> 0
                R.id.nav_categories -> 1
                R.id.nav_favorites -> 2
                else -> 0
            }
            binding.viewPager.setCurrentItem(pos, false)
            true
        }

        binding.viewPager.registerOnPageChangeCallback(
            object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    binding.bottomNav.menu[position].isChecked = true
                }
            },
        )
    }
}
