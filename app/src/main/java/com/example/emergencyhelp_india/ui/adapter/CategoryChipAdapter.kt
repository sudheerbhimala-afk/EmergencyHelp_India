package com.example.emergencyhelp_india.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.emergencyhelp_india.R
import com.example.emergencyhelp_india.data.model.HelplineCategory
import com.example.emergencyhelp_india.databinding.ItemCategoryChipBinding

class CategoryChipAdapter(
    private val categories: List<HelplineCategory>,
    private var selectedCategory: HelplineCategory = HelplineCategory.ALL,
    private val onCategorySelected: (HelplineCategory) -> Unit
) : RecyclerView.Adapter<CategoryChipAdapter.CategoryViewHolder>() {

    inner class CategoryViewHolder(val binding: ItemCategoryChipBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val binding = ItemCategoryChipBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CategoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = categories[position]
        val isSelected = category == selectedCategory

        holder.binding.tvChip.text = holder.itemView.context.getString(category.labelRes)
        if (isSelected) {
            holder.binding.tvChip.setBackgroundResource(R.drawable.bg_neu_pill_selected)
            holder.binding.tvChip.setTextColor(
                ContextCompat.getColor(holder.itemView.context, R.color.black)
            )
        } else {
            holder.binding.tvChip.setBackgroundResource(R.drawable.bg_neu_pill)
            holder.binding.tvChip.setTextColor(
                ContextCompat.getColor(holder.itemView.context, R.color.text_primary)
            )
        }

        holder.itemView.setOnClickListener {
            val prevPos = categories.indexOf(selectedCategory)
            selectedCategory = category
            if (prevPos != -1) notifyItemChanged(prevPos)
            notifyItemChanged(position)
            onCategorySelected(category)
        }
    }

    override fun getItemCount(): Int = categories.size
}
