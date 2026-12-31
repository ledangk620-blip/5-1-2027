package com.example.smartassistant.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smartassistant.data.local.entity.NoteEntity
import com.example.smartassistant.databinding.ItemNoteBinding
import com.example.smartassistant.util.DishParser
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NoteAdapter(
    private val onItemClick: (NoteEntity) -> Unit,
    private val onDeleteClick: (NoteEntity) -> Unit,
) : ListAdapter<NoteEntity, NoteAdapter.NoteViewHolder>(NoteDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class NoteViewHolder(private val binding: ItemNoteBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(note: NoteEntity) {
            val parsedDish = DishParser.parse(note.title, note.content, note.aiSummary)

            binding.tvVietnameseName.text = parsedDish.vietnameseName

            if (!parsedDish.priceVnd.isNullOrBlank()) {
                binding.tvPriceVnd.visibility = View.VISIBLE
                binding.tvPriceVnd.text = parsedDish.priceVnd
            } else {
                binding.tvPriceVnd.visibility = View.GONE
            }

            if (!parsedDish.foreignName.isNullOrBlank()) {
                binding.tvForeignName.visibility = View.VISIBLE
                binding.tvForeignName.text = String.format(Locale.getDefault(), "🌐 %s", parsedDish.foreignName)
            } else {
                binding.tvForeignName.visibility = View.GONE
            }

            binding.tvShortDescription.text = parsedDish.shortDescription

            if (!parsedDish.ingredients.isNullOrBlank()) {
                binding.layoutIngredients.visibility = View.VISIBLE
                binding.tvIngredients.text = parsedDish.ingredients
            } else {
                binding.layoutIngredients.visibility = View.GONE
            }

            if (!note.aiSummary.isNullOrBlank()) {
                binding.layoutAiSummary.visibility = View.VISIBLE
                binding.tvAiSummary.text = note.aiSummary
            } else {
                binding.layoutAiSummary.visibility = View.GONE
            }

            val dateFormat = SimpleDateFormat("🕒 dd/MM/yyyy HH:mm", Locale.getDefault())
            binding.tvDate.text = dateFormat.format(Date(note.updatedAt))

            if (note.isAiGenerated || !note.aiSummary.isNullOrBlank()) {
                binding.tvAiBadge.visibility = View.VISIBLE
            } else {
                binding.tvAiBadge.visibility = View.GONE
            }

            binding.root.setOnClickListener {
                onItemClick(note)
            }

            binding.btnDelete.setOnClickListener {
                onDeleteClick(note)
            }
        }
    }

    class NoteDiffCallback : DiffUtil.ItemCallback<NoteEntity>() {
        override fun areItemsTheSame(oldItem: NoteEntity, newItem: NoteEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: NoteEntity, newItem: NoteEntity): Boolean {
            return oldItem == newItem
        }
    }
}
