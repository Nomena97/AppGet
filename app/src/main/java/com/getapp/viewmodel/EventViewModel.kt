package com.getapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.getapp.data.local.EventEntity
import com.getapp.data.model.Event
import com.getapp.data.repository.EventRepository
import com.getapp.data.local.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EventViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: EventRepository by lazy {
        val dao = AppDatabase.getInstance(application).eventDao()
        EventRepository(dao)
    }

    val events: LiveData<List<EventEntity>> = repository.allEvents

    init {
        // Seed data locale (facultatif) pour que l'app ne soit pas vide au premier lancement.
        viewModelScope.launch(Dispatchers.IO) {
            repository.seedIfEmpty()
        }
    }

    fun getEventById(id: Int): LiveData<EventEntity?> = repository.getEventById(id)

    fun addEvent(event: Event) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertEvent(event)
        }
    }

    fun updateEvent(event: Event) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateEvent(event)
        }
    }

    fun deleteEvent(event: Event) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteEvent(event)
        }
    }
}

