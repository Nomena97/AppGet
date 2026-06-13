package com.getapp.ui.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.getapp.R
import com.getapp.databinding.ActivityDetailBinding
import com.getapp.viewmodel.EventViewModel

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private lateinit var viewModel: EventViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        val eventId = intent.getIntExtra(EXTRA_EVENT_ID, -1)
        if (eventId == -1) {
            Toast.makeText(this, "Evenement introuvable", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        viewModel = ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(application)
        )[EventViewModel::class.java]

        viewModel.getEventById(eventId).observe(this) { event ->
            if (event == null) return@observe

            binding.txtTitle.text = event.titre
            binding.txtDescription.text = event.description
            binding.txtSpeakers.text =
                "${getString(R.string.speakers)}: ${event.intervenants}"
            binding.txtPlace.text = event.lieu
            binding.txtDate.text = "${getString(R.string.date)}: ${event.date}"
            binding.txtTime.text = "${getString(R.string.time)}: ${event.heure}"
            binding.timeBadge.text = event.heure
            binding.txtCoords.text =
                "${getString(R.string.latitude)}: ${event.latitude} | ${getString(R.string.longitude)}: ${event.longitude}"

            if (event.imageUrl.isNotBlank()) {
                Glide.with(this)
                    .load(event.imageUrl)
                    .centerCrop()
                    .into(binding.eventImage)
            }

            binding.btnOpenMaps.setOnClickListener {
                val lat = event.latitude
                val lon = event.longitude
                val uri = Uri.parse("https://www.google.com/maps?q=$lat,$lon")
                startActivity(Intent(Intent.ACTION_VIEW, uri))
            }
        }
    }

    companion object {
        const val EXTRA_EVENT_ID = "extra_event_id"
    }
}
