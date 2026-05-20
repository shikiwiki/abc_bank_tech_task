package com.example.abc.data.model

data class Page(
    val id: Int,
    val city: String,
    val country: String,
    val imageUrl: String,
    val items: List<Attraction>
)