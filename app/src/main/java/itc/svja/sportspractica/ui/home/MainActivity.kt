package itc.svja.sportspractica.ui.home

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import itc.svja.sportspractica.R
import itc.svja.sportspractica.ui.favorites.FavoritesFragment
import itc.svja.sportspractica.ui.matches.LiveFragment
import itc.svja.sportspractica.ui.matches.MatchesFragment
import itc.svja.sportspractica.ui.news.NewsFragment
import itc.svja.sportspractica.ui.teams.TeamsFragment

class MainActivity : AppCompatActivity() {

    private val fragmentMap = linkedMapOf(
        R.id.nav_news       to NewsFragment(),
        R.id.nav_teams      to TeamsFragment(),
        R.id.nav_matches    to MatchesFragment(),
        R.id.nav_live       to LiveFragment(),
        R.id.nav_favorites  to FavoritesFragment()
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        if (savedInstanceState == null) {
            loadFragment(NewsFragment(), R.id.nav_news)
        }

        bottomNav.setOnItemSelectedListener { item ->
            val fragment = fragmentMap[item.itemId] ?: return@setOnItemSelectedListener false
            loadFragment(fragment, item.itemId)
            true
        }
    }

    private fun loadFragment(fragment: Fragment, itemId: Int) {
        val tag = itemId.toString()
        val existing = supportFragmentManager.findFragmentByTag(tag)

        supportFragmentManager.beginTransaction().apply {
            supportFragmentManager.fragments.forEach { hide(it) }
            if (existing == null) {
                add(R.id.fragment_container, fragment, tag)
            } else {
                show(existing)
            }
        }.commit()
    }
}