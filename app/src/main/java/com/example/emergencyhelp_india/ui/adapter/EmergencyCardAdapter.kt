package com.example.emergencyhelp_india.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.emergencyhelp_india.data.model.EmergencyHelpline
import com.example.emergencyhelp_india.databinding.ItemEmergencyCardBinding
import com.example.emergencyhelp_india.util.EmergencyActionHelper
import com.example.emergencyhelp_india.util.LocalizedContentHelper

class EmergencyCardAdapter(
    private var items: List<EmergencyHelpline>,
    private val onCallClicked: (EmergencyHelpline) -> Unit,
    private val onCopyClicked: (EmergencyHelpline) -> Unit,
    private val onShareClicked: (EmergencyHelpline) -> Unit
) : RecyclerView.Adapter<EmergencyCardAdapter.HelplineViewHolder>() {

    private var detectedStdCode: String? = null

    inner class HelplineViewHolder(val binding: ItemEmergencyCardBinding) :
        RecyclerView.ViewHolder(binding.root)

    fun updateList(newList: List<EmergencyHelpline>) {
        items = newList
        notifyDataSetChanged()
    }

    fun updateDetectedStdCode(stdCode: String?) {
        detectedStdCode = stdCode?.takeIf { it.isNotBlank() }
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HelplineViewHolder {
        val binding = ItemEmergencyCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HelplineViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HelplineViewHolder, position: Int) {
        val item = items[position]
        holder.binding.apply {
            val (primaryName, secondaryName, localizedDesc) =
                LocalizedContentHelper.getHelplineTexts(root.context, item)
            tvName.text = primaryName
            if (!secondaryName.isNullOrBlank()) {
                tvHindiName.visibility = View.VISIBLE
                tvHindiName.text = secondaryName
            } else {
                tvHindiName.visibility = View.GONE
            }
            tvNumber.text = item.number
            tvDescription.text = localizedDesc
            EmergencyActionHelper.makeLinksClickable(tvDescription)
            ivIcon.setImageResource(item.iconRes)

            tvBadge.text = "${item.priorityLevel.uppercase()} • ${item.operatingHours}"

            if (item.nodalMinistry.isNotBlank()) {
                tvNodalMinistry.visibility = View.VISIBLE
                tvNodalMinistry.text = item.nodalMinistry
            } else {
                tvNodalMinistry.visibility = View.GONE
            }

            if (item.alternateContact.isNotBlank()) {
                tvAlternateContact.visibility = View.VISIBLE
                val resolvedAlt = detectedStdCode?.let {
                    item.alternateContact.replace("<STD Code>", it)
                } ?: item.alternateContact
                tvAlternateContact.text = "Alt: $resolvedAlt"
                EmergencyActionHelper.makeLinksClickable(tvAlternateContact)
            } else {
                tvAlternateContact.visibility = View.GONE
            }

            btnCall.setOnClickListener { onCallClicked(item) }
            btnCopy.setOnClickListener { onCopyClicked(item) }
            btnShare.setOnClickListener { onShareClicked(item) }
            root.setOnClickListener { onCallClicked(item) }
        }
    }

    override fun getItemCount(): Int = items.size
}
