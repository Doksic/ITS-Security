package ua.edu.its.security

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupWithNavController
import ua.edu.its.security.databinding.ActivityMainBinding
import ua.edu.its.security.util.AuthManager
import ua.edu.its.security.util.SettingsManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        val settings = SettingsManager(this)
        settings.applyLanguage()
        AppCompatDelegate.setDefaultNightMode(settings.theme)
        
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHost.navController
        
        // Link Navigation Components
        binding.bottomNav.setupWithNavController(navController)
        binding.navView.setupWithNavController(navController)

        binding.toolbar.setNavigationOnClickListener {
            binding.drawerLayout.openDrawer(GravityCompat.START)
        }

        navController.addOnDestinationChangedListener { _, destination, _ ->
            binding.toolbarTitle.text = destination.label
            
            val isAuth = destination.id == R.id.loginFragment || destination.id == R.id.registerFragment
            if (isAuth) {
                binding.bottomNav.visibility = View.GONE
                binding.toolbar.visibility = View.GONE
                binding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)
            } else {
                binding.bottomNav.visibility = View.VISIBLE
                binding.toolbar.visibility = View.VISIBLE
                binding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED)
                
                // Update header with current user
                val auth = AuthManager(this)
                val header = binding.navView.getHeaderView(0)
                header.findViewById<android.widget.TextView>(R.id.tvUserLoginHeader).text = 
                    auth.getCurrentUserLogin() ?: "Гість"
            }
        }
    }
}
