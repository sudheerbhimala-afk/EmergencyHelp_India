package com.example.emergencyhelp_india.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.emergencyhelp_india.data.model.PersonalContact
import com.example.emergencyhelp_india.databinding.ItemPersonalContactBinding

class PersonalContactsAdapter(
    private var contacts: List<PersonalContact>,
    private val onCallClicked: (PersonalContact) -> Unit,
    private val onEditClicked: (PersonalContact) -> Unit,
    private val onDeleteClicked: (PersonalContact) -> Unit
) : RecyclerView.Adapter<PersonalContactsAdapter.ContactViewHolder>() {

    inner class ContactViewHolder(val binding: ItemPersonalContactBinding) :
        RecyclerView.ViewHolder(binding.root)

    fun updateContacts(newList: List<PersonalContact>) {
        contacts = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val binding = ItemPersonalContactBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ContactViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        val contact = contacts[position]
        holder.binding.apply {
            tvContactName.text = contact.name
            tvContactPhone.text = contact.phone
            tvRelationBadge.text = contact.relation

            btnCallContact.setOnClickListener { onCallClicked(contact) }
            btnEditContact.setOnClickListener { onEditClicked(contact) }
            btnDeleteContact.setOnClickListener { onDeleteClicked(contact) }
            root.setOnClickListener { onCallClicked(contact) }
        }
    }

    override fun getItemCount(): Int = contacts.size
}
