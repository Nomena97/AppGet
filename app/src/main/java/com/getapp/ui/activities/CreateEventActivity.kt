package com.getapp.ui.activities

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.getapp.R
import com.getapp.data.model.Event
import com.getapp.databinding.ActivityEventFormBinding
import com.getapp.ui.utils.EventImageStorage
import com.getapp.viewmodel.EventViewModel

class CreateEventActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEventFormBinding
    private lateinit var viewModel: EventViewModel

    /** Chemin local de l'image (stockage interne) ou vide si aucune image. */
    private var selectedImagePath: String = ""

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri == null) return@registerForActivityResult
            val savedPath = EventImageStorage.saveFromUri(this, uri)
            if (savedPath == null) {
                Toast.makeText(this, getString(R.string.image_save_failed), Toast.LENGTH_SHORT).show()
                return@registerForActivityResult
            }
            selectedImagePath = savedPath
            EventImageStorage.showPreview(binding.imgPreview, savedPath)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEventFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.title = getString(R.string.create_event)
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.formTitle.text = getString(R.string.create_event)
        binding.btnDelete.visibility = android.view.View.GONE

        binding.btnPickImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        viewModel = ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(application)
        )[EventViewModel::class.java]

        binding.btnSave.setOnClickListener {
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
                return@setOnClickListener
            }

            val event = Event(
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
            viewModel.addEvent(event)
            Toast.makeText(this, "Evenement ajoute", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
