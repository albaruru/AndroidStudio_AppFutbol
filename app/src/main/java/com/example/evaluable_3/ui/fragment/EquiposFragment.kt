package com.example.evaluable_3.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.evaluable_3.databinding.FragmentEquiposBinding
import com.example.evaluable_3.model.Equipo
import com.example.evaluable_3.ui.adapter.EquiposAdapter
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class EquiposFragment : Fragment() {

    // binding para acceder a los elementos del XML
    private lateinit var binding: FragmentEquiposBinding

    // Lista donde guardaremos los equipos que vienen de Firebase
    private val equipos = mutableListOf<Equipo>()

    // Nuestro adapter que conecta los datos con el RecyclerView
    private lateinit var adapter: EquiposAdapter

    // uid es el identificador único del usuario logueado
    // Lo usamos para guardar sus favoritos en Firebase
    private val uid get() = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentEquiposBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onResume() {
        super.onResume()

        // Recogemos los argumentos que nos pasó LigasFragment
        // Si no vienen argumentos usamos "" como valor por defecto
        val ligaId = arguments?.getString("ligaId") ?: ""
        val ligaNombre = arguments?.getString("ligaNombre") ?: ""

        // Mostramos el nombre de la liga en el título
        binding.tvTitulo.text = ligaNombre

        // Creamos el adapter pasándole la lista y qué hacer al pulsar la estrella
        adapter = EquiposAdapter(equipos) { equipo ->
            toggleFavorito(equipo)
        }

        // GridLayoutManager muestra los elementos en cuadrícula de 2 columnas
        binding.rvEquipos.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvEquipos.adapter = adapter

        // Cargamos primero los favoritos del usuario y luego los equipos
        cargarFavoritosYEquipos(ligaId)
    }

    private fun cargarFavoritosYEquipos(ligaId: String) {

        // Primero pedimos los favoritos del usuario a Firebase
        // La ruta es users → uid del usuario → favorites
        FirebaseDatabase.getInstance("https://evaluable03pmdm-default-rtdb.europe-west1.firebasedatabase.app")
            .getReference("users/$uid/favorites")
            .get()
            .addOnCompleteListener { favTask ->
                if (favTask.isSuccessful) {

                    // Guardamos los ids de los equipos favoritos en un Set
                    // Un Set es como una lista pero sin duplicados y más rápido para buscar
                    val favIds = favTask.result.children
                        .map { it.key }  // cogemos solo el id de cada favorito
                        .toSet()

                    // Ahora pedimos los equipos de esta liga a Firebase
                    // orderByChild("idLeague") busca por el campo idLeague
                    // equalTo(ligaId) filtra solo los equipos de esta liga
                    FirebaseDatabase.getInstance("https://evaluable03pmdm-default-rtdb.europe-west1.firebasedatabase.app")
                        .getReference("teams")
                        .orderByChild("idLeague")
                        .equalTo(ligaId)
                        .get()
                        .addOnCompleteListener { equiposTask ->
                            if (equiposTask.isSuccessful) {
                                equipos.clear()

                                for (child in equiposTask.result.children) {
                                    val equipo = child.getValue(Equipo::class.java) ?: continue
                                    // Marcamos como favorito si su id está en favIds
                                    equipo.esFavorito = favIds.contains(equipo.idTeam)
                                    equipos.add(equipo)
                                }
                                // Avisamos al adapter que los datos han cambiado
                                adapter.notifyDataSetChanged()
                                
                                // Si no hay equipos mostramos un mensaje
                                if (equipos.isEmpty()) {
                                    binding.tvTitulo.text = "No hay equipos registrados"
                                }

                            } else {
                                Snackbar.make(binding.root, "Error cargando equipos", Snackbar.LENGTH_SHORT).show()
                            }
                        }
                }
            }
    }

    private fun toggleFavorito(equipo: Equipo) {

        // Referencia al nodo del equipo en favoritos del usuario
        val ref = FirebaseDatabase.getInstance("https://evaluable03pmdm-default-rtdb.europe-west1.firebasedatabase.app")
            .getReference("users/$uid/favorites/${equipo.idTeam}")

        if (equipo.esFavorito) {
            // Si ya es favorito lo quitamos borrando el nodo de Firebase
            ref.removeValue().addOnCompleteListener {
                if (it.isSuccessful) {
                    // Cambiamos el estado en el objeto
                    equipo.esFavorito = false
                    // Avisamos al adapter para que cambie el icono de la estrella
                    val idx = equipos.indexOf(equipo)
                    adapter.notifyItemChanged(idx)
                }
            }
        } else {
            // Si no es favorito lo añadimos guardando el objeto equipo en Firebase
            ref.setValue(equipo).addOnCompleteListener {
                if (it.isSuccessful) {
                    equipo.esFavorito = true
                    val idx = equipos.indexOf(equipo)
                    adapter.notifyItemChanged(idx)
                }
            }
        }
    }
}