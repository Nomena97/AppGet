package com.getapp.data.repository

import androidx.lifecycle.LiveData
import com.getapp.data.local.EventDao
import com.getapp.data.local.EventEntity
import com.getapp.data.model.Event

class EventRepository(
    private val eventDao: EventDao,
) {
    val allEvents: LiveData<List<EventEntity>> = eventDao.getAllEvents()

    fun getEventById(id: Int): LiveData<EventEntity?> = eventDao.getEventById(id)

    suspend fun insertEvent(event: Event): Long {
        return eventDao.insertEvent(modelToEntity(event))
    }

    suspend fun updateEvent(event: Event) {
        eventDao.updateEvent(modelToEntity(event))
    }

    suspend fun deleteEvent(event: Event) {
        eventDao.deleteEvent(modelToEntity(event))
    }

    suspend fun seedIfEmpty() {
        if (eventDao.countEvents() > 0) return

        val sampleEvents = listOf(
            Event(
                id = 0,
                titre = "Conférence Réseaux & Télécoms",
                description = "Une conférence pour comprendre les tendances actuelles des réseaux et des télécommunications.",
                intervenants = "Prof. A. Diallo, Dr. M. Traoré",
                lieu = "Salle 204, Faculté des Sciences",
                date = "2026-06-10",
                heure = "10:00",
                imageUrl = "",
                latitude = 5.316,
                longitude = -4.012,
            ),
            Event(
                id = 0,
                titre = "Assemblée Générale GET APP",
                description = "Réunion annuelle pour présenter les activités, élire les responsables et planifier la suite.",
                intervenants = "Bureau GET APP",
                lieu = "Amphi Central",
                date = "2026-06-20",
                heure = "15:30",
                imageUrl = "",
                latitude = 5.3165,
                longitude = -4.0115,
            ),
            Event(
                id = 0,
                titre = "Tournoi Sportif Inter-Étudiants",
                description = "Matchs et animations sportives pour renforcer l'esprit d'équipe entre les étudiants.",
                intervenants = "Comité Sport GET APP",
                lieu = "Terrain Universitaire",
                date = "2026-07-05",
                heure = "08:00",
                imageUrl = "",
                latitude = 5.317,
                longitude = -4.013,
            ),
        )

        sampleEvents.forEach { insertEvent(it) }
    }

    private fun modelToEntity(model: Event): EventEntity = EventEntity(
        id = model.id,
        titre = model.titre,
        description = model.description,
        intervenants = model.intervenants,
        lieu = model.lieu,
        date = model.date,
        heure = model.heure,
        imageUrl = model.imageUrl,
        latitude = model.latitude,
        longitude = model.longitude,
    )

    @Suppress("unused")
    private fun entityToModel(entity: EventEntity): Event = Event(
        id = entity.id,
        titre = entity.titre,
        description = entity.description,
        intervenants = entity.intervenants,
        lieu = entity.lieu,
        date = entity.date,
        heure = entity.heure,
        imageUrl = entity.imageUrl,
        latitude = entity.latitude,
        longitude = entity.longitude,
    )
}

