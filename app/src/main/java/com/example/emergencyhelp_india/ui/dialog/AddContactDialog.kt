package com.example.emergencyhelp_india.ui.dialog

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.ContactsContract
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.emergencyhelp_india.R
import com.example.emergencyhelp_india.data.model.PersonalContact
import com.example.emergencyhelp_india.data.repository.PersonalContactsManager
import com.example.emergencyhelp_india.databinding.DialogAddContactBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AddContactDialog(
    private val existingContact: PersonalContact? = null,
    private val onContactSaved: () -> Unit
) : BottomSheetDialogFragment() {

    private var _binding: DialogAddContactBinding? = null
    private val binding get() = _binding!!

    private var selectedRelation: String = existingContact?.relation ?: "Family"

    private val pickContactLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val contactUri = result.data?.data ?: return@registerForActivityResult
            try {
                val projection = arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                )
                requireContext().contentResolver.query(contactUri, projection, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                        val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                        val name = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty() else ""
                        val rawNumber = if (numIdx >= 0) cursor.getString(numIdx).orEmpty() else ""
                        val cleanNumber = rawNumber.replace(Regex("[^0-9+]"), "")

                        if (name.isNotBlank()) {
                            binding.etContactName.setText(name)
                        }
                        if (cleanNumber.isNotBlank()) {
                            binding.etContactPhone.setText(cleanNumber)
                        }
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Unable to read selected contact", Toast.LENGTH_SHORT).show()
            }
        }
    }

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

        if (existingContact != null) {
            binding.tvDialogTitle.text = "Edit ICE Contact"
            binding.etContactName.setText(existingContact.name)
            binding.etContactPhone.setText(existingContact.phone)
            binding.btnSaveContact.text = "Update Contact"
        }

        setupRelationChips()

        binding.btnPickFromPhone.setOnClickListener {
            try {
                val intent = Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
                pickContactLauncher.launch(intent)
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Contacts app not available", Toast.LENGTH_SHORT).show()
            }
        }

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

            if (existingContact != null) {
                val updated = existingContact.copy(
                    name = name,
                    phone = phone,
                    relation = selectedRelation
                )
                contactsManager.updateContact(updated)
            } else {
                val contact = PersonalContact(
                    name = name,
                    phone = phone,
                    relation = selectedRelation
                )
                contactsManager.addContact(contact)
            }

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
        updateChipStyles(chips)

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
                chip.setTextColor(ContextCompat.getColor(requireContext(), R.color.v4_bg_primary))
            } else {
                chip.setBackgroundResource(R.drawable.bg_neu_pill)
                chip.setTextColor(ContextCompat.getColor(requireContext(), R.color.v4_text_primary))
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "AddContactDialog"
        fun newInstance(existingContact: PersonalContact? = null, onSaved: () -> Unit) =
            AddContactDialog(existingContact, onSaved)
    }
}
