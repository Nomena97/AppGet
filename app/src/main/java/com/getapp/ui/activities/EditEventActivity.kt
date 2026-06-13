package com.getapp.ui.activities

import android.content.DialogInterface
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.getapp.R
import com.getapp.data.local.EventEntity
import com.getapp.data.model.Event
import com.getapp.databinding.ActivityEventFormBinding
import com.getapp.ui.utils.EventImageStorage
import com.getapp.viewmodel.EventViewModel

class EditEventActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEventFormBinding
    private lateinit var viewModel: EventViewModel

    private var eventId: Int = -1
    private var currentEvent: EventEntity? = null
    private var selectedImagePath: String = ""

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri == null) return@registerForActivityResult
            val savedPath = EventImageStorage.saveFromUri(this, uri)
            if (savedPath == null) {
                Toast.makeText(this, getString(R.string.image_save_failed), Toast.LENGTH_SHORT).show()
                return@registerForActivityResult
            }
            val previous = selectedImagePath
            selectedImagePath = savedPath
            if (previous.isNotBlank() && previous != savedPath) {
                EventImageStorage.deleteLocalFileIfExists(previous)
            }
            EventImageStorage.showPreview(binding.imgPreview, savedPath)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEventFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.title = getString(R.string.edit_event)
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.formTitle.text = getString(R.string.edit_event)
        binding.btnDelete.visibility = android.view.View.VISIBLE

        binding.btnPickImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        eventId = intent.getIntExtra(EXTRA_EVENT_ID, -1)
        if (eventId == -1) {
            Toast.makeText(this, "ID evenement invalide", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        viewModel = ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(application)
        )[EventViewModel::class.java]

        viewModel.getEventById(eventId).observe(this) { event ->
            if (event == null) return@observe
            currentEvent = event

            binding.etTitre.setText(event.titre)
            binding.etDescription.setText(event.description)
            binding.etIntervenants.setText(event.intervenants)
            binding.etLieu.setText(event.lieu)
            binding.etDate.setText(event.date)
            binding.etHeure.setText(event.heure)
            binding.etLatitude.setText(event.latitude.toString())
            binding.etLongitude.setText(event.longitude.toString())

            selectedImagePath = event.imageUrl
            EventImageStorage.showPreview(binding.imgPreview, selectedImagePath)
        }

        binding.btnSave.setOnClickListener {
            val updated = readEventFromFormOrNull() ?: return@setOnClickListener
            viewModel.updateEvent(updated)
            Toast.makeText(this, "Evenement modifie", Toast.LENGTH_SHORT).show()
            finish()
        }

        binding.btnDelete.setOnClickListener {
            val toDelete = readEventFromFormOrNull() ?: return@setOnClickListener
            AlertDialog.Builder(this)
                .setTitle(getString(R.string.confirm_delete))
                .setPositiveButton(android.R.string.ok) { _: DialogInterface, _: Int ->
                    EventImageStorage.deleteLocalFileIfExists(toDelete.imageUrl)
                    viewModel.deleteEvent(toDelete)
                    Toast.makeText(this, "Evenement supprime", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        }
    }

    private fun readEventFromFormOrNull(): Event? {
        val titre = binding.etTitre.text?.toString()?.trim().orEmpty()
        val description = binding.etDescription.text?.toString()?.trim().orEmpty()
        val intervenants = binding.etIntervenants.text?.toString()?.trim().orEmpty()
        val lieu = binding.etLieu.text?.toString()?.trim().orEmpty()
        val date = binding.etDate.text?.toString()?.trim().orEmpty()
        val heure = binding.etHeure.text?.toString()?.trim().orEmpty()

        val latitude = binding.etLatitude.text?.toString()?.trim()?.toDoubleOrNull()
        val longitude = binding.etLongitude.text?.toString()?.trim()?.toDoubleOrNull()

        if (titre.isBlank() || description.isBlank() || intervenants.isBlank() ||
            lieu.isBlank() || date.isBlank() || heure.isBlank() ||
            latitude == null || longitude == null
        ) {
            Toast.makeText(this, getString(R.string.required_field), Toast.LENGTH_SHORT).show()
            return null
        }

        return Event(
            id = eventId,
            titre = titre,
            description = description,
            intervenants = intervenants,
            lieu = lieu,
            date = date,
            heure = heure,
            imageUrl = selectedImagePath,
            latitude = latitude,
            longitude = longitude
        )
    }

    companion object {
        const val EXTRA_EVENT_ID = "extra_event_id"
    }
}
