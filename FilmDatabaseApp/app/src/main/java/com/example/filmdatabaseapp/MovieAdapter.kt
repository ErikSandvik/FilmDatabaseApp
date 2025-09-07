package com.example.filmdatabaseapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MovieAdapter(private val movieList: List<Movie>) :
    RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    class MovieViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val movieTitle: TextView = itemView.findViewById(R.id.textViewTitle)
        val movieDirector: TextView = itemView.findViewById(R.id.textViewDirector)
        val movieActors: TextView = itemView.findViewById(R.id.textViewActors)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.movie_item, parent, false)
        return MovieViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val currentMovie = movieList[position]
        holder.movieTitle.text = currentMovie.title
        holder.movieDirector.text = "Director: " + currentMovie.director
        holder.movieActors.text = "Actors: " + currentMovie.actors
    }

    override fun getItemCount(): Int {
        return movieList.size
    }
}