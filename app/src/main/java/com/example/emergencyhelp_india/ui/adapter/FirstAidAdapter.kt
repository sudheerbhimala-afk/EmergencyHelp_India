package com.example.emergencyhelp_india.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.emergencyhelp_india.data.model.FirstAidGuide
import com.example.emergencyhelp_india.databinding.ItemFirstAidCardBinding

class FirstAidAdapter(
    private val guides: List<FirstAidGuide>,
    private val onGuideClicked: (FirstAidGuide) -> Unit
) : RecyclerView.Adapter<FirstAidAdapter.GuideViewHolder>() {

    inner class GuideViewHolder(val binding: ItemFirstAidCardBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GuideViewHolder {
        val binding = ItemFirstAidCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return GuideViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GuideViewHolder, position: Int) {
        val guide = guides[position]
        holder.binding.apply {
            tvGuideTitle.text = guide.title
            tvGuideHindiTitle.text = guide.hindiTitle
            tvGuideSummary.text = guide.summary
            ivGuideIcon.setImageResource(guide.iconRes)
            root.setOnClickListener { onGuideClicked(guide) }
        }
    }

    override fun getItemCount(): Int = guides.size
}
