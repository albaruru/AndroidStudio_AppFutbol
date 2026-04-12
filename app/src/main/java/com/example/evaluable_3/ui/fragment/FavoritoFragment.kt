package com.example.evaluable_3.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.evaluable_3.databinding.FragmentFavoritoBinding
import com.example.evaluable_3.model.Equipo
import com.example.evaluable_3.ui.adapter.FavoritosAdapter
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class FavoritoFragment : Fragment() {

    // binding para acceder a los elementos del XML
    private lateinit var binding: FragmentFavoritoBinding

    // Lista donde guardaremos los equipos favoritos
    private val favoritos = mutableListOf<Equipo>()

    // Nuestro adapter que conecta los datos con el RecyclerView
    private lateinit var adapter: FavoritosAdapter

    // uid es el identificador único del usuario logueado
    // Lo usamos para saber qué favoritos son suyos en Firebase
    private val uid get() = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Cargamos el layout fragment_favorito.xml
        binding = FragmentFavoritoBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onResume() {
        super.onResume()

        // Creamos el adapter pasándole la lista de favoritos
        adapter = FavoritosAdapter(favoritos)

        // GridLayoutManager muestra los elementos en cuadrícula de 2 columnas
        binding.rvLigas.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvLigas.adapter = adapter

        // Pedimos los favoritos del usuario a Firebase
        // La ruta es users → uid del usuario → favorites
        FirebaseDatabase.getInstance("https://evaluable03pmdm-default-rtdb.europe-west1.firebasedatabase.app")
            .getReference("users/$uid/favorites")
            .get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // Limpiamos la lista por si tenía datos anteriores
                    favoritos.clear()

                    // Recorremos cada favorito guardado en Firebase
                    for (child in task.result.children) {
                        // Convertimos cada elemento en un objeto Equipo
                        val equipo = child.getValue(Equipo::class.java) ?: continue
                        favoritos.add(equipo)
                    }

                    // Avisamos al adapter que los datos han cambiado
                    adapter.notifyDataSetChanged()

                } else {
                    Snackbar.make(
                        binding.root,
                        "Error cargando favoritos",
                        Snackbar.LENGTH_SHORT
                    ).show()
                }
            }
    }
}