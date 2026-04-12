package com.example.evaluable_3.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.evaluable_3.databinding.RecyclerLigasBinding
import com.example.evaluable_3.model.Liga

class LigasAdapter(
    // Lista de ligas que vamos a mostrar
    private val ligas: List<Liga>,
    // Función que se ejecuta cuando el usuario pulsa una liga
    // Recibe la liga pulsada para saber cuál es
    private val onClick: (Liga) -> Unit
) : RecyclerView.Adapter<LigasAdapter.LigaViewHolder>() {

    // ViewHolder es el "molde" de cada fila de la lista
    // Contiene el binding del layout recycler_ligas.xml
    inner class LigaViewHolder(val binding: RecyclerLigasBinding) :
        RecyclerView.ViewHolder(binding.root)

    // onCreateViewHolder se llama cuando necesita crear una nueva fila
    // Aquí inflamos el layout de cada fila
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LigaViewHolder {
        val binding = RecyclerLigasBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return LigaViewHolder(binding)
    }

    // onBindViewHolder se llama para rellenar cada fila con sus datos
    // position es el número de fila (0, 1, 2...)
    override fun onBindViewHolder(holder: LigaViewHolder, position: Int) {
        // Cogemos la liga que corresponde a esta fila
        val liga = ligas[position]

        // Ponemos el nombre de la liga en el TextView
        holder.binding.tvLiga.text = liga.strLeague

        // Cuando el usuario pulsa la fila, ejecutamos el onClick con la liga
        holder.binding.root.setOnClickListener {
            onClick(liga)
        }
    }

    // getItemCount le dice al RecyclerView cuántas filas tiene que dibujar
    override fun getItemCount() = ligas.size
}