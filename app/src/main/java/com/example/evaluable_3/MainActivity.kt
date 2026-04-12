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

    // Fragments principales (sin botón atrás)
    private val fragmentsTopLevel = setOf(
        R.id.ligasFragment,
        R.id.equiposFragment,
        R.id.favoritoFragment
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Inicializa ViewBinding: Esto infla el layout activity_main.xml y te permite acceder a las vistas sin findViewById
        binding = ActivityMainBinding.inflate(layoutInflater)

        // 2. Establece el layout principal de la Activity: A partir de aquí, "binding.root" es la vista principal de la pantalla
        setContentView(binding.root)

        // 3. Asigna la Toolbar como ActionBar de la Activity: Esto permite usarla como barra superior con título, menú y navegación
        setSupportActionBar(binding.toolbar)

        // 4. Obtiene el NavHostFragment desde el XML: Es el contenedor donde se cargan los fragments
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment

        // 5. Obtiene el NavController: Es el encargado de gestionar la navegación entre fragments
        navController = navHostFragment.navController

        // 6. Conecta la Toolbar con el NavController: Permite que el botón de "atrás" funcione automáticamente
        setupActionBarWithNavController(navController)

        // 7. Listener que detecta cambios de pantalla (fragments): Se ejecuta cada vez que navegas a otro fragment
        navController.addOnDestinationChangedListener { _, destination, _ ->

            // Mostrar u ocultar toolbar
            if (destination.id in fragmentsSinToolbar) {
                supportActionBar?.hide()
            } else {
                supportActionBar?.show()
            }

            // Control botón atrás
            if (destination.id in fragmentsTopLevel) {
                supportActionBar?.setDisplayHomeAsUpEnabled(false)
            } else {
                supportActionBar?.setDisplayHomeAsUpEnabled(true)
            }

            // Actualizar menú
            invalidateOptionsMenu()
        }
    }

    // Crear menú solo en pantallas principales
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (navController.currentDestination?.id in fragmentsTopLevel) {
            menuInflater.inflate(R.menu.menu_toolbar, menu)
            return true
        }
        return false
    }

    // Refrescar menú al cambiar de fragment
    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.clear()
        if (navController.currentDestination?.id in fragmentsTopLevel) {
            menuInflater.inflate(R.menu.menu_toolbar, menu)
        }
        return super.onPrepareOptionsMenu(menu)
    }

    // Acciones del menú
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {

            R.id.menu_ligas -> {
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
