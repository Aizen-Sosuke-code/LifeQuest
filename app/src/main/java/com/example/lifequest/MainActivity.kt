package com.example.lifequest

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { view, insets ->

            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
            )

            WindowInsetsCompat.CONSUMED
        }

        window.decorView.post {

            ViewCompat.getWindowInsetsController(
                window.decorView
            )?.apply {

                isAppearanceLightStatusBars = (resources.configuration.uiMode and 48) == 16
                isAppearanceLightNavigationBars = (resources.configuration.uiMode and 48) == 16
            }
        }

        val bottomNavigation =
            findViewById<BottomNavigationView>(
                R.id.bottomNavigation
            )

        if (savedInstanceState == null) {

            supportFragmentManager.beginTransaction().add(R.id.fragmentContainer, HomeFragment()).commit()
        }

        bottomNavigation.selectedItemId = savedInstanceState?.getInt("nav") ?: R.id.nav_home
        bottomNavigation.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_home -> {
                    openFragment(HomeFragment())
                    true
                }

                R.id.nav_quests -> {
                    openFragment(QuestsFragment())
                    true
                }

                R.id.nav_shop -> {
                    openFragment(ShopFragment())
                    true
                }

                R.id.nav_stats -> {
                    openFragment(StatsFragment())
                    true
                }

                R.id.nav_profile -> {
                    openFragment(ProfileFragment())
                    true
                }

                else -> false
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("nav",findViewById<BottomNavigationView>(R.id.bottomNavigation).selectedItemId)
        super.onSaveInstanceState(outState)
    }

    private fun openFragment(fragment: Fragment) {

        supportFragmentManager
            .beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}