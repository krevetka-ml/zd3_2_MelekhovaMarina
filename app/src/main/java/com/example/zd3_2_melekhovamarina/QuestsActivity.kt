package com.example.zd3_2_melekhovamarina

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.constraintlayout.widget.Group
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.net.URLEncoder

class QuestsActivity : FragmentActivity() {

    private lateinit var adapter: QuestRecycler
    private lateinit var search: EditText
    private lateinit var group: Group
    private var loadId = 0

    private val channels = listOf(
        R.id.ch_action to "action",
        R.id.ch_comedy to "comedy",
        R.id.ch_drama to "drama",
        R.id.ch_horror to "horror",
        R.id.ch_scifi to "space"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quests)

        val rec: RecyclerView = findViewById(R.id.recyclers)
        rec.layoutManager = GridLayoutManager(this, 3)
        adapter = QuestRecycler(this, MyObj().list) { openMovie(it.id) }
        rec.adapter = adapter

        group = findViewById(R.id.main_group)
        search = findViewById(R.id.search)

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                adapter.filter(s.toString())
            }
        })

        for ((id, genre) in channels) {
            findViewById<Button>(id).setOnClickListener { selectChannel(id, genre) }
        }

        supportFragmentManager.addOnBackStackChangedListener {
            group.visibility =
                if (supportFragmentManager.backStackEntryCount > 0) View.GONE else View.VISIBLE
        }

        selectChannel(channels[0].first, channels[0].second)
    }

    private fun selectChannel(selectedId: Int, genre: String) {
        for ((id, _) in channels) {
            findViewById<Button>(id).isSelected = (id == selectedId)
        }
        search.setText("")
        val my = ++loadId

        Thread {
            try {
                val result = ArrayList<Quests>()
                for (page in 1..2) {
                    val json = Api.get(
                        "s=" + URLEncoder.encode(genre, "UTF-8") + "&type=movie&page=" + page
                    )
                    if (json.optString("Response") != "True") break
                    val arr = json.getJSONArray("Search")
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        result.add(
                            Quests(
                                o.getString("imdbID"),
                                o.optString("Poster"),
                                o.getString("Title"),
                                "Year: " + o.optString("Year")
                            )
                        )
                    }
                }
                runOnUiThread {
                    if (my == loadId) {
                        adapter.setData(result)
                        if (result.isEmpty()) {
                            Toast.makeText(this, "Ничего не найдено", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this, "Ошибка загрузки: " + e.message, Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }

    private fun openMovie(imdbId: String) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, MovieFragment.newInstance(imdbId))
            .addToBackStack(null)
            .commit()
    }
}