package com.getapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val titre: String,
    val description: String,
    val intervenants: String,
    val lieu: String,
    val date: String,
    val heure: String,
    val imageUrl: String,
    val latitude: Double,
    val longitude: Double,
)

