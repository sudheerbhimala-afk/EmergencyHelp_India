package com.example.emergencyhelp_india.ui.dialog

import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.example.emergencyhelp_india.R
import com.example.emergencyhelp_india.data.repository.PersonalContactsManager
import com.example.emergencyhelp_india.databinding.DialogSosCountdownBinding
import com.example.emergencyhelp_india.util.EmergencyActionHelper
import com.example.emergencyhelp_india.util.EmergencyBeaconHelper
import com.example.emergencyhelp_india.util.LocationHelper
import com.example.emergencyhelp_india.util.LocationInfo
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class SosCountdownDialog : BottomSheetDialogFragment() {

    private var _binding: DialogSosCountdownBinding? = null
    private val binding get() = _binding!!

    private var countDownTimer: CountDownTimer? = null
    private var isCancelled = false

    private lateinit var beaconHelper: EmergencyBeaconHelper
    private lateinit var locationHelper: LocationHelper
    private lateinit var contactsManager: PersonalContactsManager
    private var currentLocation: LocationInfo? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogSosCountdownBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val context = requireContext()

        beaconHelper = EmergencyBeaconHelper(context)
        locationHelper = LocationHelper(context)
        contactsManager = PersonalContactsManager(context)

        currentLocation = locationHelper.getLastKnownLocation()
        updateLocationDisplay(currentLocation)

        locationHelper.requestSingleUpdate { loc ->
            currentLocation = loc
            if (_binding != null) {
                updateLocationDisplay(loc)
            }
        }

        startCountdown()

        binding.btnSosCancel.setOnClickListener {
            cancelCountdown()
            dismiss()
        }

        binding.btnSosCallNow.setOnClickListener {
            cancelCountdown()
            triggerImmediateSos()
        }

        binding.btnSosSiren.setOnClickListener {
            beaconHelper.toggleSiren { isRunning ->
                binding.tvSirenStatus.text = if (isRunning) "Siren: ON" else "Siren: OFF"
                binding.btnSosSiren.setBackgroundResource(
                    if (isRunning) R.drawable.bg_neu_pill_selected else R.drawable.bg_neu_card_selector
                )
                binding.tvSirenStatus.setTextColor(
                    ContextCompat.getColor(requireContext(), if (isRunning) R.color.black else R.color.text_primary)
                )

                // Synchronize strobe status
                val isStrobeRunning = beaconHelper.isStrobeRunning()
                binding.tvStrobeStatus.text = if (isStrobeRunning) "Strobe: ON" else "Strobe: OFF"
                binding.btnSosStrobe.setBackgroundResource(
                    if (isStrobeRunning) R.drawable.bg_neu_pill_selected else R.drawable.bg_neu_card_selector
                )
                binding.tvStrobeStatus.setTextColor(
                    ContextCompat.getColor(requireContext(), if (isStrobeRunning) R.color.black else R.color.text_primary)
                )
            }
        }

        binding.btnSosStrobe.setOnClickListener {
            beaconHelper.toggleStrobe { isRunning ->
                binding.tvStrobeStatus.text = if (isRunning) "Strobe: ON" else "Strobe: OFF"
                binding.btnSosStrobe.setBackgroundResource(
                    if (isRunning) R.drawable.bg_neu_pill_selected else R.drawable.bg_neu_card_selector
                )
                binding.tvStrobeStatus.setTextColor(
                    ContextCompat.getColor(requireContext(), if (isRunning) R.color.black else R.color.text_primary)
                )
            }
        }
    }

    private fun updateLocationDisplay(loc: LocationInfo?) {
        if (loc != null) {
            val latShort = String.format("%.4f", loc.latitude)
            val lngShort = String.format("%.4f", loc.longitude)
            binding.tvSosLocation.text = "GPS: $latShort, $lngShort (±${loc.accuracyMeters.toInt()}m)"
        } else {
            binding.tvSosLocation.text = "Acquiring GPS fix…"
        }
    }

    private fun startCountdown() {
        countDownTimer = object : CountDownTimer(3500, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = (millisUntilFinished / 1000).toInt() + 1
                if (_binding != null) {
                    binding.tvCountdown.text = seconds.toString()
                    beaconHelper.performHapticClick()
                }
            }

            override fun onFinish() {
                if (!isCancelled && _binding != null) {
                    binding.tvCountdown.text = "0"
                    triggerImmediateSos()
                }
            }
        }.start()
    }

    private fun cancelCountdown() {
        isCancelled = true
        countDownTimer?.cancel()
        countDownTimer = null
    }

    private fun triggerImmediateSos() {
        cancelCountdown()
        val context = context ?: return

        // 1. Send SMS to all ICE contacts
        val contacts = contactsManager.getContacts()
        if (contacts.isNotEmpty()) {
            EmergencyActionHelper.sendSosSms(context, contacts, currentLocation)
        }

        // 2. Dial 112
        EmergencyActionHelper.dialNumber(context, "112")

        dismiss()
    }

    override fun onDestroyView() {
        cancelCountdown()
        beaconHelper.releaseAll()
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "SosCountdownDialog"
        fun newInstance() = SosCountdownDialog()
    }
}
