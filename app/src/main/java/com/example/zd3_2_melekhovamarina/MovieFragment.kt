package com.example.zd3_2_melekhovamarina

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide

class MovieFragment : Fragment(R.layout.fragment_movie) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val imdbId = requireArguments().getString("id")!!

        val poster: ImageView = view.findViewById(R.id.movie_poster)
        val title: TextView = view.findViewById(R.id.movie_title)
        val info: TextView = view.findViewById(R.id.movie_info)
        val rating: TextView = view.findViewById(R.id.movie_rating)
        val director: TextView = view.findViewById(R.id.movie_director)
        val actors: TextView = view.findViewById(R.id.movie_actors)
        val plot: TextView = view.findViewById(R.id.movie_plot)
        val back: Button = view.findViewById(R.id.movie_back)

        back.setOnClickListener { parentFragmentManager.popBackStack() }
        back.requestFocus()

        Thread {
            try {
                val o = Api.get("i=$imdbId&plot=short")
                activity?.runOnUiThread {
                    if (!isAdded) return@runOnUiThread
                    if (o.optString("Response") != "True") {
                        title.text = "Error"
                        plot.text = o.optString("Error")
                        return@runOnUiThread
                    }
                    title.text = o.optString("Title")
                    info.text = o.optString("Year") + "  •  " +
                            o.optString("Runtime") + "  •  " + o.optString("Genre")
                    rating.text = "IMDb: " + o.optString("imdbRating")
                    director.text = "Director: " + o.optString("Director")
                    actors.text = "Actors: " + o.optString("Actors")
                    plot.text = o.optString("Plot")
                    Glide.with(this)
                        .load(o.optString("Poster"))
                        .placeholder(R.drawable.kazan)
                        .error(R.drawable.kazan)
                        .into(poster)
                }
            } catch (e: Exception) {
                activity?.runOnUiThread {
                    if (isAdded) {
                        title.text = "Error"
                        plot.text = "Ошибка загрузки: " + e.message
                    }
                }
            }
        }.start()
    }

    companion object {
        fun newInstance(id: String): MovieFragment {
            val fragment = MovieFragment()
            fragment.arguments = Bundle().apply { putString("id", id) }
            return fragment
        }
    }
}