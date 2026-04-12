package com.example.evaluable_3.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.evaluable_3.R
import com.example.evaluable_3.databinding.RecyclerFavoritosBinding
import com.example.evaluable_3.model.Equipo

class FavoritosAdapter(
    // Lista de equipos favoritos que vamos a mostrar
    private val favoritos: List<Equipo>
) : RecyclerView.Adapter<FavoritosAdapter.FavoritoViewHolder>() {

    // ViewHolder es el "molde" de cada carta de favorito
    inner class FavoritoViewHolder(val binding: RecyclerFavoritosBinding) :
        RecyclerView.ViewHolder(binding.root)

    // Creamos cada carta inflando el layout recycler_favoritos.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoritoViewHolder {
        val binding = RecyclerFavoritosBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return FavoritoViewHolder(binding)
    }

    // Rellenamos cada carta con los datos del equipo favorito
    override fun onBindViewHolder(holder: FavoritoViewHolder, position: Int) {
        val equipo = favoritos[position]

        // Ponemos el nombre del equipo
        holder.binding.tvEquipoNombre.text = equipo.strTeam

        // Glide carga la imagen desde internet
        Glide.with(holder.itemView.context)
            .load(equipo.strBadge)
            .placeholder(R.drawable.logo_transparent_black)
            .into(holder.binding.ivEquipoImg)

        // En favoritos la estrella siempre está rellena
        holder.binding.ivFav.setImageResource(R.drawable.btn_star)
    }

    // Número total de cartas
    override fun getItemCount() = favoritos.size
}