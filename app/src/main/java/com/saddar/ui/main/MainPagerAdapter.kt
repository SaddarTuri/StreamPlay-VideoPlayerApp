package com.saddar.ui.main

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.saddar.ui.categories.CategoriesFragment
import com.saddar.ui.favorites.FavoritesFragment
import com.saddar.ui.home.HomeFragment

class MainPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount() = 3

    override fun createFragment(position: Int): Fragment = when (position) {
        0 -> HomeFragment()
        1 -> CategoriesFragment()
        2 -> FavoritesFragment()
        else -> HomeFragment()
    }
}
