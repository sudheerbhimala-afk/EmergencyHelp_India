package com.example.emergencyhelp_india.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.emergencyhelp_india.R
import com.example.emergencyhelp_india.data.model.MetroExpresswayInfo
import com.example.emergencyhelp_india.databinding.ItemMetroExpresswayBinding
import com.example.emergencyhelp_india.util.EmergencyActionHelper

class MetroExpresswayAdapter(
    private var items: List<MetroExpresswayInfo>,
    private val onDialNumber: (String) -> Unit
) : RecyclerView.Adapter<MetroExpresswayAdapter.MetroViewHolder>() {

    private var detectedStdCode: String? = null
    private var detectedLocationLabel: String? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MetroViewHolder {
        val binding = ItemMetroExpresswayBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MetroViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MetroViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun updateList(newItems: List<MetroExpresswayInfo>) {
        items = newItems
        notifyDataSetChanged()
    }

    fun updateDetectedLocation(stdCode: String?, locationLabel: String?) {
        detectedStdCode = stdCode?.takeIf { it.isNotBlank() }
        detectedLocationLabel = locationLabel?.takeIf { it.isNotBlank() }
        notifyDataSetChanged()
    }

    inner class MetroViewHolder(private val binding: ItemMetroExpresswayBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MetroExpresswayInfo) {
            val context = binding.root.context
            binding.tvMetroName.text = item.name

            val isUniversal = item.stdCode == "<STD Code>"
            val activeStd = detectedStdCode
            fun resolveStd(text: String): String {
                return if (isUniversal && activeStd != null) {
                    text.replace("<STD Code>", activeStd)
                } else {
                    text
                }
            }

            if (isUniversal) {
                binding.tvMetroSub.text = if (activeStd != null) {
                    val locSuffix = if (detectedLocationLabel != null) " ($detectedLocationLabel)" else ""
                    "Detected STD: $activeStd$locSuffix • All 780+ Districts"
                } else {
                    "All 780+ Districts • Nationwide Standard"
                }
                binding.tvMetroBadge.text = if (activeStd != null) "STD: $activeStd" else "UNIVERSAL"
                binding.tvMetroBadge.setTextColor(ContextCompat.getColor(context, R.color.emergency_red))
            } else if (item.isExpressway) {
                binding.tvMetroSub.text = "${item.state} • Expressway Corridor"
                binding.tvMetroBadge.text = "EXPRESSWAY"
                binding.tvMetroBadge.setTextColor(ContextCompat.getColor(context, R.color.accent_saffron))
            } else {
                binding.tvMetroSub.text = "${item.state} • STD: ${item.stdCode}"
                binding.tvMetroBadge.text = "METRO"
                binding.tvMetroBadge.setTextColor(ContextCompat.getColor(context, R.color.accent_green))
            }

            // Row 1: DEOC
            val deocText = resolveStd(item.deoc)
            binding.tvDeoc.text = deocText
            binding.btnCallDeoc.setOnClickListener {
                onDialNumber(extractDialable(deocText))
            }

            // Row 2: Police
            val policeText = resolveStd(item.police)
            binding.tvPolice.text = policeText
            binding.tvPoliceLabel.text = if (item.isExpressway) "Highway Patrol / Police" else "Police Control Room"
            binding.btnCallPolice.setOnClickListener {
                onDialNumber(extractDialable(policeText))
            }

            // Row 3: Municipal / Civic
            val municipalText = resolveStd(item.municipal)
            binding.tvMunicipal.text = municipalText
            binding.tvMunicipalLabel.text = if (item.isExpressway) "Authority Control Room" else "Civic / Municipal Control"
            binding.btnCallMunicipal.setOnClickListener {
                onDialNumber(extractDialable(municipalText))
            }

            // Row 4: Utility / Expressway SOS
            val utilityText = if (item.isExpressway) item.expresswayHelp else item.utility
            binding.tvUtility.text = utilityText
            binding.tvUtilityLabel.text = if (item.isExpressway) "24x7 Expressway SOS" else "Utility / DISCOM"
            binding.btnCallUtility.setOnClickListener {
                onDialNumber(extractDialable(utilityText))
            }

            // Footer notes
            val notesText = resolveStd(item.notes)
            binding.tvMetroNotes.text = notesText
            binding.tvMetroNotes.visibility = if (notesText.isNotBlank()) View.VISIBLE else View.GONE
            if (notesText.isNotBlank()) {
                EmergencyActionHelper.makeLinksClickable(binding.tvMetroNotes)
            }
        }

        private fun extractDialable(raw: String): String {
            val part = raw.split('/', ';', '(').firstOrNull()?.trim() ?: ""
            val clean = part.replace(Regex("[^0-9+]"), "")
            return if (clean.isNotEmpty()) clean else "112"
        }
    }
}
