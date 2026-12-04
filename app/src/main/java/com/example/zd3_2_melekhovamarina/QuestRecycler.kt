package com.example.zd3_2_melekhovamarina

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class QuestRecycler(
    val context: Context,
    val list: ArrayList<Quests>,
    val onClick: (Quests) -> Unit
) : RecyclerView.Adapter<QuestRecycler.MyVH>() {

    private val all = ArrayList<Quests>(list)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyVH {
        val root = LayoutInflater.from(context).inflate(R.layout.quests_adapter, parent, false)
        return MyVH(root)
    }

    class MyVH(val itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.image_quests)
        val title: TextView = itemView.findViewById(R.id.title_quests)
        val descr: TextView = itemView.findViewById(R.id.descr)
    }

    override fun onBindViewHolder(holder: MyVH, position: Int) {
        val item = list[position]
        Glide.with(context)
            .load(item.image)
            .placeholder(R.drawable.kazan)
            .error(R.drawable.kazan)
            .into(holder.imageView)
        holder.title.setText(item.title)
        holder.descr.setText(item.text)
        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun setData(newList: List<Quests>) {
        all.clear()
        all.addAll(newList)
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }

    fun filter(query: String) {
        val q = query.trim().lowercase()
        list.clear()
        if (q.isEmpty()) {
            list.addAll(all)
        } else {
            list.addAll(all.filter { it.title.lowercase().contains(q) })
        }
        notifyDataSetChanged()
    }
}