package com.example.evaluable_3.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.evaluable_3.R
import com.example.evaluable_3.databinding.RecyclerEquiposBinding
import com.example.evaluable_3.model.Equipo

class EquiposAdapter(
    // Lista de equipos que vamos a mostrar
    private val equipos: List<Equipo>,
    // Función que se ejecuta cuando el usuario pulsa la estrella
    private val onFavClick: (Equipo) -> Unit
) : RecyclerView.Adapter<EquiposAdapter.EquipoViewHolder>() {

    // ViewHolder es el "molde" de cada carta de equipo
    inner class EquipoViewHolder(val binding: RecyclerEquiposBinding) :
        RecyclerView.ViewHolder(binding.root)

    // Creamos cada carta inflando el layout recycler_equipos.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EquipoViewHolder {
        val binding = RecyclerEquiposBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return EquipoViewHolder(binding)
    }

    // Rellenamos cada carta con los datos del equipo
    override fun onBindViewHolder(holder: EquipoViewHolder, position: Int) {
        val equipo = equipos[position]

        // Ponemos el nombre del equipo
        holder.binding.tvEquipoNombre.text = equipo.strTeam

        // Glide carga la imagen desde internet (la URL está en strBadge)
        // placeholder es la imagen que se muestra mientras carga
        Glide.with(holder.itemView.context)
            .load(equipo.strBadge)
            .placeholder(R.drawable.logo_transparent_black)
            .into(holder.binding.ivEquipoImg)

        // Cambiamos el icono de la estrella según si es favorito o no
        if (equipo.esFavorito) {
            holder.binding.ivFav.setImageResource(R.drawable.btn_star)
        } else {
            holder.binding.ivFav.setImageResource(R.drawable.btn_star_transparent)
        }

        // Cuando el usuario pulsa la estrella ejecutamos onFavClick
        holder.binding.ivFav.setOnClickListener {
            onFavClick(equipo)
        }
    }

    // Número total de cartas
    override fun getItemCount() = equipos.size
}