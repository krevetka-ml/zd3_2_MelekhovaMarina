package com.example.zd3_2_melekhovamarina

data class Quests(val id: String, val image: String, val title: String, val text: String)

class MyObj {
    val list = arrayListOf<Quests>()
}