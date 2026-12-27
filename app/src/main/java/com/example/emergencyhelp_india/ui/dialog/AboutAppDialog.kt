package com.example.emergencyhelp_india.ui.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.DialogFragment
import com.example.emergencyhelp_india.R
import com.example.emergencyhelp_india.data.repository.AppStatePreferences
import com.example.emergencyhelp_india.databinding.DialogAboutBinding
import com.example.emergencyhelp_india.util.EmergencyActionHelper

class AboutAppDialog : DialogFragment() {

    data class LanguageOption(val tag: String, val displayName: String)

    private var _binding: DialogAboutBinding? = null
    private val binding get() = _binding!!

    private var selectedTag: String = "en"

    // All 17 languages identified on an Indian Rupee banknote (English, Hindi + 15 panel languages)
    private val rupeeLanguages = listOf(
        LanguageOption("en", "English"),
        LanguageOption("hi", "हिन्दी (Hindi)"),
        LanguageOption("as", "অসমীয়া (Assamese)"),
        LanguageOption("bn", "বাংলা (Bengali)"),
        LanguageOption("gu", "ગુજરાતી (Gujarati)"),
        LanguageOption("kn", "ಕನ್ನಡ (Kannada)"),
        LanguageOption("ks", "कॉशुर / کٲشُر (Kashmiri)"),
        LanguageOption("kok", "कोंकणी (Konkani)"),
        LanguageOption("ml", "മലയാളം (Malayalam)"),
        LanguageOption("mr", "मराठी (Marathi)"),
        LanguageOption("ne", "नेपाली (Nepali)"),
        LanguageOption("or", "ଓଡ଼ିଆ (Odia)"),
        LanguageOption("pa", "ਪੰਜਾਬੀ (Punjabi)"),
        LanguageOption("sa", "संस्कृतम् (Sanskrit)"),
        LanguageOption("ta", "தமிழ் (Tamil)"),
        LanguageOption("te", "తెలుగు (Telugu)"),
        LanguageOption("ur", "اردو (Urdu)")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            setBackgroundDrawableResource(R.color.app_background)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogAboutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = AppStatePreferences(requireContext())
        val currentTag = prefs.getSelectedLanguage()
        selectedTag = currentTag

        val labels = rupeeLanguages.map { it.displayName }
        val adapter = ArrayAdapter(requireContext(), R.layout.spinner_language_item, labels).apply {
            setDropDownViewResource(R.layout.spinner_language_dropdown)
        }
        binding.spinnerLanguage.adapter = adapter

        val initialIndex = rupeeLanguages.indexOfFirst { it.tag == currentTag }.takeIf { it >= 0 } ?: 0
        binding.spinnerLanguage.setSelection(initialIndex, false)

        binding.spinnerLanguage.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedTag = rupeeLanguages[position].tag
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.btnAboutDismiss.setOnClickListener {
            if (selectedTag != currentTag) {
                prefs.setSelectedLanguage(selectedTag)
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(selectedTag))
            }
            dismiss()
        }

        EmergencyActionHelper.makeLinksClickable(binding.tvAboutEmail)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "AboutAppDialog"
        fun newInstance() = AboutAppDialog()
    }
}
