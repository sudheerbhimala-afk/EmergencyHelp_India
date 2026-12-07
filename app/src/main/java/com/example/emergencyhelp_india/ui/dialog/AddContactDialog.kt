package com.example.emergencyhelp_india.ui.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.example.emergencyhelp_india.R
import com.example.emergencyhelp_india.data.model.PersonalContact
import com.example.emergencyhelp_india.data.repository.PersonalContactsManager
import com.example.emergencyhelp_india.databinding.DialogAddContactBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AddContactDialog(
    private val onContactSaved: () -> Unit
) : BottomSheetDialogFragment() {

    private var _binding: DialogAddContactBinding? = null
    private val binding get() = _binding!!

    private var selectedRelation: String = "Family"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddContactBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val contactsManager = PersonalContactsManager(requireContext())

        setupRelationChips()

        binding.btnSaveContact.setOnClickListener {
            val name = binding.etContactName.text.toString().trim()
            val phone = binding.etContactPhone.text.toString().trim()

            if (name.isEmpty()) {
                binding.etContactName.error = "Please enter a name"
                return@setOnClickListener
            }

            if (phone.isEmpty() || phone.length < 5) {
                binding.etContactPhone.error = "Please enter a valid phone number"
                return@setOnClickListener
            }

            val contact = PersonalContact(
                name = name,
                phone = phone,
                relation = selectedRelation
            )

            contactsManager.addContact(contact)
            Toast.makeText(requireContext(), getString(R.string.contact_added), Toast.LENGTH_SHORT).show()
            onContactSaved()
            dismiss()
        }
    }

    private fun setupRelationChips() {
        val chips = listOf(
            binding.chipFamily to "Family",
            binding.chipFriend to "Friend",
            binding.chipDoctor to "Doctor",
            binding.chipGuardian to "Guardian"
        )

        for ((chip, relation) in chips) {
            chip.setOnClickListener {
                selectedRelation = relation
                updateChipStyles(chips)
            }
        }
    }

    private fun updateChipStyles(chips: List<Pair<TextView, String>>) {
        for ((chip, relation) in chips) {
            val isSelected = relation == selectedRelation
            if (isSelected) {
                chip.setBackgroundResource(R.drawable.bg_neu_pill_selected)
                chip.setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
            } else {
                chip.setBackgroundResource(R.drawable.bg_neu_pill)
                chip.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "AddContactDialog"
        fun newInstance(onSaved: () -> Unit) = AddContactDialog(onSaved)
    }
}
