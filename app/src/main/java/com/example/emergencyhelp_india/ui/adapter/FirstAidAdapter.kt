package com.example.emergencyhelp_india.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.emergencyhelp_india.data.model.FirstAidGuide
import com.example.emergencyhelp_india.databinding.ItemFirstAidCardBinding
import com.example.emergencyhelp_india.util.LocalizedContentHelper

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
            val (title, subtitle, summary) =
                LocalizedContentHelper.getFirstAidTexts(root.context, guide)
            tvGuideTitle.text = title
            if (!subtitle.isNullOrBlank()) {
                tvGuideHindiTitle.visibility = View.VISIBLE
                tvGuideHindiTitle.text = subtitle
            } else {
                tvGuideHindiTitle.visibility = View.GONE
            }
            tvGuideSummary.text = summary
            ivGuideIcon.setImageResource(guide.iconRes)
            root.setOnClickListener { onGuideClicked(guide) }
        }
    }

    override fun getItemCount(): Int = guides.size
}
