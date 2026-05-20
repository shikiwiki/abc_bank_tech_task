package com.example.abc.data.model

data class Attraction(
    val id: String,
    val title: String,
    val description: String = "",
    val category: String = "",
    val imageUrl: String = ""
)