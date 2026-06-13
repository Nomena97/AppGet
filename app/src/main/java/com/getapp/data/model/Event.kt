package com.getapp.data.model

/**
 * Modèle métier utilisé par l'UI.
 * (La persistance locale se fait via Room et EventEntity.)
 */
data class Event(
    val id: Int = 0,
    val titre: String,
    val description: String,
    val intervenants: String,
    val lieu: String,
    val date: String,
    val heure: String,
    val imageUrl: String,
    val latitude: Double,
    val longitude: Double
)

