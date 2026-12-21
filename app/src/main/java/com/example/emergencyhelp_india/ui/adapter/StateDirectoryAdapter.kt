package com.example.emergencyhelp_india.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.emergencyhelp_india.R
import com.example.emergencyhelp_india.data.model.StateEmergencyDirectory
import com.example.emergencyhelp_india.databinding.ItemStateDirectoryBinding
import com.example.emergencyhelp_india.util.EmergencyActionHelper

class StateDirectoryAdapter(
    private var states: List<StateEmergencyDirectory>,
    private val onDialNumber: (String) -> Unit,
    private val onOpenPortal: (String) -> Unit
) : RecyclerView.Adapter<StateDirectoryAdapter.StateViewHolder>() {

    private val expandedStates = mutableSetOf<String>()
    private var detectedState: String? = null
    private var detectedDistrict: String? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StateViewHolder {
        val binding = ItemStateDirectoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return StateViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StateViewHolder, position: Int) {
        holder.bind(states[position])
    }

    override fun getItemCount(): Int = states.size

    fun updateList(newStates: List<StateEmergencyDirectory>) {
        states = newStates
        notifyDataSetChanged()
    }

    fun updateDetectedLocation(state: String?, district: String?) {
        detectedState = state?.takeIf { it.isNotBlank() }
        detectedDistrict = district?.takeIf { it.isNotBlank() }
        notifyDataSetChanged()
    }

    inner class StateViewHolder(private val binding: ItemStateDirectoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: StateEmergencyDirectory) {
            val isUserState = detectedState != null &&
                item.stateName.equals(detectedState, ignoreCase = true)
            val districtDisplay = if (isUserState) detectedDistrict else null

            binding.tvStateName.text = item.stateName
            binding.tvStateRegion.text = if (!districtDisplay.isNullOrBlank()) {
                "${item.region} Region • ${item.type} • $districtDisplay"
            } else {
                "${item.region} Region • ${item.type}"
            }

            // Quick numbers
            binding.tvQuickPolice.text = item.police
            binding.tvQuickAmbulance.text = item.ambulance
            binding.tvQuickFire.text = item.fire

            // Expandable details
            binding.tvStateDisaster.text = item.disasterControl
            binding.tvStateHighway.text = item.highwayTraffic
            binding.tvStateElectricity.text = item.electricity
            binding.tvStateWomenChild.text = item.womenChild
            binding.tvStateForestCm.text = item.forestCm

            val resolvedPortal = resolveDistrictPortal(item.districtPortal, districtDisplay)
            binding.tvStateDistrictPortal.text = resolvedPortal
            EmergencyActionHelper.makeLinksClickable(binding.tvStateDistrictPortal)

            val isExpanded = expandedStates.contains(item.stateName)
            binding.layoutStateDetails.visibility = if (isExpanded) View.VISIBLE else View.GONE
            binding.ivExpandIcon.setImageResource(
                if (isExpanded) R.drawable.ic_chevron_right else R.drawable.ic_chevron_down
            )

            // Header toggle
            binding.root.setOnClickListener {
                if (isExpanded) {
                    expandedStates.remove(item.stateName)
                } else {
                    expandedStates.add(item.stateName)
                }
                notifyItemChanged(bindingAdapterPosition)
            }

            // Quick Call Actions
            binding.btnQuickPolice.setOnClickListener {
                onDialNumber(extractDialable(item.police))
            }
            binding.btnQuickAmbulance.setOnClickListener {
                onDialNumber(extractDialable(item.ambulance))
            }
            binding.btnQuickFire.setOnClickListener {
                onDialNumber(extractDialable(item.fire))
            }

            // Detailed Call Actions
            binding.btnCallDisaster.setOnClickListener {
                onDialNumber(extractDialable(item.disasterControl))
            }
            binding.btnCallHighway.setOnClickListener {
                onDialNumber(extractDialable(item.highwayTraffic))
            }
            binding.btnCallElectricity.setOnClickListener {
                onDialNumber(extractDialable(item.electricity))
            }
            binding.btnCallWomenChild.setOnClickListener {
                onDialNumber(extractDialable(item.womenChild))
            }
            binding.btnCallForestCm.setOnClickListener {
                onDialNumber(extractDialable(item.forestCm))
            }
            binding.btnOpenPortal.setOnClickListener {
                val clickUrl = if (resolvedPortal.contains("[district]")) {
                    resolvedPortal.replace("hp[district].", "").replace("[district].", "")
                } else {
                    resolvedPortal.split('/').firstOrNull()?.trim() ?: resolvedPortal
                }
                onOpenPortal(clickUrl)
            }
        }

        private fun resolveDistrictPortal(pattern: String, district: String?): String {
            if (district.isNullOrBlank()) return pattern
            if (pattern.contains("[district]")) {
                val slug = district.lowercase().replace(Regex("[^a-z0-9]"), "")
                if (slug.isNotEmpty()) {
                    return pattern.replace("[district]", slug)
                }
            }
            if (pattern.contains("/")) {
                val options = pattern.split("/").map { it.trim() }
                val match = options.firstOrNull { opt ->
                    district.lowercase().split(" ").any { word -> word.length > 2 && opt.contains(word) }
                }
                if (match != null) return match
            }
            return pattern
        }

        private fun extractDialable(raw: String): String {
            val part = raw.split('/', ';', '(').firstOrNull()?.trim() ?: ""
            val clean = part.replace(Regex("[^0-9+]"), "")
            return if (clean.isNotEmpty()) clean else "112"
        }
    }
}
