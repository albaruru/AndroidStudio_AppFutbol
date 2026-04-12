package com.example.evaluable_3.ui.fragment

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.evaluable_3.R
import com.example.evaluable_3.databinding.FragmentLigasBinding
import com.example.evaluable_3.model.Liga
import com.example.evaluable_3.ui.adapter.LigasAdapter
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.database.FirebaseDatabase

class LigasFragment : Fragment() {

    // binding para acceder a los elementos del XML
    private lateinit var binding: FragmentLigasBinding

    // Lista donde guardaremos las ligas que vienen de Firebase
    private val ligas = mutableListOf<Liga>()

    // Nuestro adapter que conecta los datos con el RecyclerView
    private lateinit var adapter: LigasAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Cargamos el layout fragment_ligas.xml
        binding = FragmentLigasBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onResume() {
        super.onResume()

        // Creamos el adapter pasándole la lista vacía y qué hacer al pulsar una liga
        adapter = LigasAdapter(ligas) { liga ->
            // Cuando el usuario pulsa una liga navegamos a EquiposFragment
            // Pasamos el id y el nombre de la liga para saber qué equipos cargar
            val bundle = Bundle().apply {
                putString("ligaId", liga.idLeague)
                putString("ligaNombre", liga.strLeague)
            }
            findNavController().navigate(R.id.action_ligasFragment_to_equiposFragment, bundle)
        }

        // LinearLayoutManager muestra los elementos en lista vertical
        binding.rvLigas.layoutManager = LinearLayoutManager(requireContext())
        // Conectamos el adapter con el RecyclerView
        binding.rvLigas.adapter = adapter

        // Nos conectamos a Firebase y pedimos los datos de "leagues"
        // getReference("leagues") apunta al nodo "leagues" de tu base de datos
        FirebaseDatabase.getInstance("https://evaluable03pmdm-default-rtdb.europe-west1.firebasedatabase.app")
            .getReference("leagues")
            .get() // pedimos los datos una sola vez
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // Limpiamos la lista por si tenía datos anteriores
                    ligas.clear()

                    // Recorremos cada elemento que nos devuelve Firebase
                    for (child in task.result.children) {
                        // Convertimos cada elemento en un objeto Liga
                        val liga = child.getValue(Liga::class.java)
                        // Si la conversión ha ido bien, la añadimos a la lista
                        if (liga != null) ligas.add(liga)
                    }

                    // Le decimos al adapter que los datos han cambiado
                    // para que redibuje la lista
                    adapter.notifyDataSetChanged()

                } else {
                    Snackbar.make(
                        binding.root,
                        "Error cargando ligas",
                        Snackbar.LENGTH_SHORT
                    ).show()
                }
            }
    }
}