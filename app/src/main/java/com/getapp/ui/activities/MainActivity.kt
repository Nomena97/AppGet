package com.getapp.ui.activities

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.getapp.data.local.EventEntity
import com.getapp.databinding.ActivityMainBinding
import com.getapp.ui.adapter.EventAdapter
import com.getapp.viewmodel.EventViewModel
import com.google.android.material.chip.Chip

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: EventViewModel
    private lateinit var adapter: EventAdapter

    private var allEvents: List<EventEntity> = emptyList()
    private var searchQuery: String = ""
    private var categoryFilter: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(application)
        )[EventViewModel::class.java]

        adapter = EventAdapter { event -> openDetail(event.id) }

        binding.recyclerEvents.layoutManager = LinearLayoutManager(this)
        binding.recyclerEvents.adapter = adapter

        binding.bottomNav.selectedItemId = com.getapp.R.id.nav_events
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                com.getapp.R.id.nav_events -> true
                com.getapp.R.id.nav_admin -> {
                    startActivity(Intent(this, LoginActivity::class.java))
                    false
                }
                else -> false
            }
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                searchQuery = s?.toString()?.trim().orEmpty()
                applyFilters()
            }
        })

        setupCategoryChips()

        viewModel.events.observe(this) { events ->
            allEvents = events
            applyFilters()
        }
    }

    override fun onResume() {
        super.onResume()
        binding.bottomNav.selectedItemId = com.getapp.R.id.nav_events
    }

    private fun setupCategoryChips() {
        val chips = mapOf(
            com.getapp.R.id.chipAll to null,
            com.getapp.R.id.chipSport to "sport",
            com.getapp.R.id.chipConference to "conference",
            com.getapp.R.id.chipFormation to "formation",
            com.getapp.R.id.chipVisite to "visite",
        )
        chips.forEach { (id, filter) ->
            findViewById<Chip>(id)?.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    categoryFilter = filter
                    applyFilters()
                }
            }
        }
    }

    private fun applyFilters() {
        var filtered = allEvents

        categoryFilter?.let { keyword ->
            filtered = filtered.filter { event ->
                event.titre.contains(keyword, ignoreCase = true) ||
                    event.description.contains(keyword, ignoreCase = true)
            }
        }

        if (searchQuery.isNotEmpty()) {
            filtered = filtered.filter { event ->
                event.titre.contains(searchQuery, ignoreCase = true) ||
                    event.lieu.contains(searchQuery, ignoreCase = true) ||
                    event.intervenants.contains(searchQuery, ignoreCase = true)
            }
        }

        adapter.submitList(filtered)
        binding.txtNoEvents.visibility =
            if (filtered.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        binding.eventCount.text =
            getString(com.getapp.R.string.events) + " (${filtered.size})"
    }

    private fun openDetail(eventId: Int) {
        startActivity(
            Intent(this, DetailActivity::class.java).putExtra(DetailActivity.EXTRA_EVENT_ID, eventId)
        )
    }
}
