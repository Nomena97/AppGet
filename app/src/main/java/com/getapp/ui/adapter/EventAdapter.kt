package com.getapp.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.getapp.R
import com.getapp.data.local.EventEntity
import com.getapp.databinding.ItemEventBinding

class EventAdapter(
    private val onClick: (EventEntity) -> Unit,
) : RecyclerView.Adapter<EventAdapter.EventViewHolder>() {

    private var items: List<EventEntity> = emptyList()

    fun submitList(newItems: List<EventEntity>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val binding = ItemEventBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EventViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class EventViewHolder(
        private val binding: ItemEventBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(event: EventEntity) {
            binding.titleText.text = event.titre
            binding.timeBadge.text = event.heure
            binding.dateText.text = event.date
            binding.placeText.text = event.lieu
            binding.speakersText.text =
                binding.root.context.getString(R.string.hosted_by, event.intervenants)

            if (event.imageUrl.isNotBlank()) {
                Glide.with(binding.eventImage)
                    .load(event.imageUrl)
                    .centerCrop()
                    .into(binding.eventImage)
            } else {
                binding.eventImage.setImageResource(R.drawable.shape_image_rounded)
            }

            binding.card.setOnClickListener { onClick(event) }
        }
    }
}
