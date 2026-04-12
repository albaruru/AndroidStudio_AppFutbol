package com.example.evaluable_3

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupActionBarWithNavController
import com.example.evaluable_3.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    // Fragments donde NO se muestra el toolbar
    private val fragmentsSinToolbar = setOf(
        R.id.loginFragment,
        R.id.registroFragment
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Conectar toolbar
        setSupportActionBar(binding.toolbar)

        // Conectar NavController
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        // Botón atrás del toolbar
        setupActionBarWithNavController(navController)

        // Ocultar toolbar en login y registro
        navController.addOnDestinationChangedListener { _, destination, _ ->
            if (destination.id in fragmentsSinToolbar) {
                supportActionBar?.hide()
            } else {
                supportActionBar?.show()
            }
        }
    }

    // Inflar el menú
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_toolbar, menu)
        return true
    }

    // Gestionar clicks del menú
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_inicio -> {
                navController.navigate(R.id.ligasFragment)
                true
            }
            R.id.menu_favoritos -> {
                navController.navigate(R.id.favoritoFragment)
                true
            }
            R.id.menu_salir -> {
                FirebaseAuth.getInstance().signOut()
                navController.navigate(R.id.loginFragment)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}