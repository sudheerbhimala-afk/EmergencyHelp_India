package com.example.emergencyhelp_india.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.emergencyhelp_india.data.model.PersonalContact
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PersonalContactsManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getContacts(): MutableList<PersonalContact> {
        val json = prefs.getString(KEY_CONTACTS, null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<PersonalContact>>() {}.type
        return try {
            gson.fromJson<MutableList<PersonalContact>>(json, type) ?: mutableListOf()
        } catch (e: Exception) {
            mutableListOf()
        }
    }

    fun addContact(contact: PersonalContact): Boolean {
        val list = getContacts()
        list.add(0, contact)
        saveList(list)
        return true
    }

    fun updateContact(contact: PersonalContact): Boolean {
        val list = getContacts()
        val index = list.indexOfFirst { it.id == contact.id }
        if (index != -1) {
            list[index] = contact
            saveList(list)
            return true
        }
        return false
    }

    fun removeContact(id: String): Boolean {
        val list = getContacts()
        val removed = list.removeAll { it.id == id }
        if (removed) {
            saveList(list)
        }
        return removed
    }

    private fun saveList(list: List<PersonalContact>) {
        val json = gson.toJson(list)
        prefs.edit().putString(KEY_CONTACTS, json).apply()
    }

    companion object {
        private const val PREFS_NAME = "ice_personal_contacts"
        private const val KEY_CONTACTS = "contacts_list"
    }
}
