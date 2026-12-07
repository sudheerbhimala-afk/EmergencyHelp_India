package com.example.emergencyhelp_india.ui.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.emergencyhelp_india.data.model.FirstAidGuide
import com.example.emergencyhelp_india.databinding.DialogFirstAidDetailBinding
import com.example.emergencyhelp_india.util.EmergencyActionHelper
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class FirstAidDetailDialog(
    private val guide: FirstAidGuide
) : BottomSheetDialogFragment() {

    private var _binding: DialogFirstAidDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogFirstAidDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.apply {
            tvDetailTitle.text = guide.title
            tvDetailHindiTitle.text = guide.hindiTitle
            tvDetailSummary.text = guide.summary

            btnDetailCallEmergency.text = "Call ${guide.emergencyNumber}"
            btnDetailCallEmergency.setOnClickListener {
                EmergencyActionHelper.dialNumber(requireContext(), guide.emergencyNumber)
            }

            // Video Tutorial Card (e.g. YouTube CPR demonstration)
            if (!guide.videoUrl.isNullOrBlank()) {
                cardVideoTutorial.visibility = View.VISIBLE
                tvVideoTitle.text = guide.videoTitle ?: "Watch Video Demonstration"
                cardVideoTutorial.setOnClickListener {
                    EmergencyActionHelper.openWebUrl(requireContext(), guide.videoUrl)
                }
            } else {
                cardVideoTutorial.visibility = View.GONE
            }

            val stepsText = StringBuilder()
            guide.steps.forEachIndexed { index, step ->
                stepsText.append("${index + 1}. $step\n\n")
            }
            tvDetailSteps.text = stepsText.toString().trim()

            val dosText = StringBuilder()
            guide.dos.forEach { doItem ->
                dosText.append("✔ $doItem\n\n")
            }
            tvDetailDos.text = dosText.toString().trim()

            val dontsText = StringBuilder()
            guide.donts.forEach { dontItem ->
                dontsText.append("✖ $dontItem\n\n")
            }
            tvDetailDonts.text = dontsText.toString().trim()

            btnDetailDismiss.setOnClickListener {
                dismiss()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "FirstAidDetailDialog"
        fun newInstance(guide: FirstAidGuide) = FirstAidDetailDialog(guide)
    }
}
