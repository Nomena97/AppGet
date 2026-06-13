package com.getapp.ui.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.getapp.databinding.ActivityAdminDashboardBinding
import com.getapp.ui.adapter.EventAdapter
import com.getapp.ui.utils.SessionManager
import com.getapp.viewmodel.EventViewModel

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminDashboardBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var viewModel: EventViewModel
    private lateinit var adapter: EventAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        sessionManager = SessionManager(this)
        if (!sessionManager.isAdminLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        viewModel = ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(application)
        )[EventViewModel::class.java]

        adapter = EventAdapter { event ->
            startActivity(
                Intent(this, EditEventActivity::class.java).putExtra(
                    EditEventActivity.EXTRA_EVENT_ID,
                    event.id
                )
            )
        }

        binding.recyclerAdminEvents.layoutManager = LinearLayoutManager(this)
        binding.recyclerAdminEvents.adapter = adapter

        binding.btnAddEvent.setOnClickListener {
            startActivity(Intent(this, CreateEventActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            sessionManager.logout()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        viewModel.events.observe(this) { events ->
            adapter.submitList(events)
        }
    }
}
