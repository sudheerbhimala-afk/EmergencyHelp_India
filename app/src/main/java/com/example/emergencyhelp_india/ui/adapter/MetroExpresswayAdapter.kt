package com.example.emergencyhelp_india.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.emergencyhelp_india.R
import com.example.emergencyhelp_india.data.model.MetroExpresswayInfo
import com.example.emergencyhelp_india.databinding.ItemMetroExpresswayBinding

class MetroExpresswayAdapter(
    private var items: List<MetroExpresswayInfo>,
    private val onDialNumber: (String) -> Unit
) : RecyclerView.Adapter<MetroExpresswayAdapter.MetroViewHolder>() {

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

    inner class MetroViewHolder(private val binding: ItemMetroExpresswayBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MetroExpresswayInfo) {
            val context = binding.root.context
            binding.tvMetroName.text = item.name

            val isUniversal = item.stdCode == "<STD Code>"
            if (isUniversal) {
                binding.tvMetroSub.text = "All 780+ Districts • Nationwide Standard"
                binding.tvMetroBadge.text = "UNIVERSAL"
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
            binding.tvDeoc.text = item.deoc
            binding.btnCallDeoc.setOnClickListener {
                onDialNumber(extractDialable(item.deoc))
            }

            // Row 2: Police
            binding.tvPolice.text = item.police
            binding.tvPoliceLabel.text = if (item.isExpressway) "Highway Patrol / Police" else "Police Control Room"
            binding.btnCallPolice.setOnClickListener {
                onDialNumber(extractDialable(item.police))
            }

            // Row 3: Municipal / Civic
            binding.tvMunicipal.text = item.municipal
            binding.tvMunicipalLabel.text = if (item.isExpressway) "Authority Control Room" else "Civic / Municipal Control"
            binding.btnCallMunicipal.setOnClickListener {
                onDialNumber(extractDialable(item.municipal))
            }

            // Row 4: Utility / Expressway SOS
            val utilityText = if (item.isExpressway) item.expresswayHelp else item.utility
            binding.tvUtility.text = utilityText
            binding.tvUtilityLabel.text = if (item.isExpressway) "24x7 Expressway SOS" else "Utility / DISCOM"
            binding.btnCallUtility.setOnClickListener {
                onDialNumber(extractDialable(utilityText))
            }

            // Footer notes
            binding.tvMetroNotes.text = item.notes
            binding.tvMetroNotes.visibility = if (item.notes.isNotBlank()) View.VISIBLE else View.GONE
        }

        private fun extractDialable(raw: String): String {
            val part = raw.split('/', ';', '(').firstOrNull()?.trim() ?: ""
            val clean = part.replace(Regex("[^0-9+]"), "")
            return if (clean.isNotEmpty()) clean else "112"
        }
    }
}
