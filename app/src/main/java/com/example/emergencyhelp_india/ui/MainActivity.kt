package com.example.emergencyhelp_india.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.emergencyhelp_india.R
import com.example.emergencyhelp_india.data.model.EmergencyHelpline
import com.example.emergencyhelp_india.data.model.HelplineCategory
import com.example.emergencyhelp_india.data.repository.AppStatePreferences
import com.example.emergencyhelp_india.data.repository.FirstAidRepository
import com.example.emergencyhelp_india.data.repository.HelplinesRepository
import com.example.emergencyhelp_india.data.repository.MetroExpresswayRepository
import com.example.emergencyhelp_india.data.repository.PersonalContactsManager
import com.example.emergencyhelp_india.data.repository.StateDirectoryRepository
import com.example.emergencyhelp_india.databinding.ActivityMainBinding
import com.example.emergencyhelp_india.ui.adapter.CategoryChipAdapter
import com.example.emergencyhelp_india.ui.adapter.EmergencyCardAdapter
import com.example.emergencyhelp_india.ui.adapter.FirstAidAdapter
import com.example.emergencyhelp_india.ui.adapter.MetroExpresswayAdapter
import com.example.emergencyhelp_india.ui.adapter.PersonalContactsAdapter
import com.example.emergencyhelp_india.ui.adapter.StateDirectoryAdapter
import com.example.emergencyhelp_india.ui.dialog.AboutAppDialog
import com.example.emergencyhelp_india.ui.dialog.AddContactDialog
import com.example.emergencyhelp_india.ui.dialog.FirstAidDetailDialog
import com.example.emergencyhelp_india.ui.dialog.SosCountdownDialog
import com.example.emergencyhelp_india.util.AdaptiveAdHelper
import com.example.emergencyhelp_india.util.EmergencyActionHelper
import com.example.emergencyhelp_india.util.EmergencyBeaconHelper
import com.example.emergencyhelp_india.util.IndiaLocationResolver
import com.example.emergencyhelp_india.util.LocationHelper
import com.example.emergencyhelp_india.util.LocationInfo
import com.google.android.gms.ads.AdView

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private lateinit var appStatePreferences: AppStatePreferences
    private lateinit var beaconHelper: EmergencyBeaconHelper
    private lateinit var locationHelper: LocationHelper
    private lateinit var contactsManager: PersonalContactsManager

    private var adView: AdView? = null

    private lateinit var helplineAdapter: EmergencyCardAdapter
    private lateinit var stateAdapter: StateDirectoryAdapter
    private lateinit var metroAdapter: MetroExpresswayAdapter
    private lateinit var personalContactsAdapter: PersonalContactsAdapter
    private lateinit var firstAidAdapter: FirstAidAdapter
    private lateinit var categoryAdapter: CategoryChipAdapter

    private var activeDirectoryScope: Int = 0 // 0: National, 1: States & UTs, 2: Metros & Expressways
    private var selectedCategory: HelplineCategory = HelplineCategory.ALL
    private var currentSearchQuery: String = ""
    private var currentLocationInfo: LocationInfo? = null

    // Siren Visual Flashing Beacon Handler
    private var visualStrobeHandler: Handler? = null
    private var visualStrobeRunnable: Runnable? = null
    private var visualStrobeRed = false

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val locationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (locationGranted) {
            fetchLocation()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        appStatePreferences = AppStatePreferences(this)
        beaconHelper = EmergencyBeaconHelper(this)
        locationHelper = LocationHelper(this)
        contactsManager = PersonalContactsManager(this)

        setupTopBar()
        setupSosBanner()
        setupHelplinesTab()
        setupFirstAidTab()
        setupContactsTab()
        setupNearbyTab()
        setupBottomNav()
        setupAdaptiveAdBanner()

        // Restore last active tab & directory scope so user resumes right where they left off
        val lastTab = appStatePreferences.getLastSelectedTab()
        switchTab(lastTab, saveState = false)

        val lastScope = appStatePreferences.getLastDirectoryScope()
        switchDirectoryScope(lastScope, saveState = false)

        checkAndRequestPermissions()
        fetchLocation()
    }

    private fun setupAdaptiveAdBanner() {
        binding.layoutAdContainer.post {
            if (isFinishing || isDestroyed) return@post
            try {
                adView = AdaptiveAdHelper.loadAdaptiveBanner(
                    container = binding.layoutAdContainer,
                    placeholderView = binding.bannerAdPlaceholder,
                    labelView = binding.tvAdPlaceholderLabel,
                    adUnitId = AdaptiveAdHelper.BANNER_AD_UNIT_ID
                )
            } catch (t: Throwable) {
                android.util.Log.e("MainActivity", "Error initializing adaptive ad banner", t)
                binding.bannerAdPlaceholder.visibility = View.VISIBLE
            }
        }
    }

    // --- Top Bar & Header ---

    private fun setupTopBar() {
        binding.tvVersionBadge.text = getString(R.string.app_version_name)

        binding.ivHeaderLogo.setOnClickListener {
            beaconHelper.performHapticClick()
            val intent = Intent(this, WelcomeActivity::class.java).apply {
                putExtra(WelcomeActivity.EXTRA_SHOW_WELCOME, true)
            }
            startActivity(intent)
        }

        binding.btnAboutApp.setOnClickListener {
            beaconHelper.performHapticClick()
            AboutAppDialog.newInstance().show(supportFragmentManager, AboutAppDialog.TAG)
        }
    }

    // --- Hero SOS Banner & Flashing Siren ---

    private fun setupSosBanner() {
        binding.btnSosHero.setOnClickListener {
            beaconHelper.performHapticClick()
            SosCountdownDialog.newInstance().show(supportFragmentManager, SosCountdownDialog.TAG)
        }

        binding.pillSiren.setOnClickListener {
            beaconHelper.performHapticClick()
            beaconHelper.toggleSiren { isRunning ->
                binding.tvHeaderSirenLabel.text = if (isRunning) "Siren: ON" else "Siren"
                binding.pillSiren.setBackgroundResource(
                    if (isRunning) R.drawable.bg_neu_pill_selected else R.drawable.bg_neu_pill
                )
                binding.tvHeaderSirenLabel.setTextColor(
                    ContextCompat.getColor(this, if (isRunning) R.color.black else R.color.text_primary)
                )

                // Flashing lights state synchronization
                val isStrobeOn = beaconHelper.isStrobeRunning()
                binding.tvHeaderStrobeLabel.text = if (isStrobeOn) "Torch: ON" else "Torch"
                binding.pillStrobe.setBackgroundResource(
                    if (isStrobeOn) R.drawable.bg_neu_pill_selected else R.drawable.bg_neu_pill
                )
                binding.tvHeaderStrobeLabel.setTextColor(
                    ContextCompat.getColor(this, if (isStrobeOn) R.color.black else R.color.text_primary)
                )

                if (isRunning) {
                    startScreenVisualStrobe()
                } else {
                    stopScreenVisualStrobe()
                }
            }
        }

        binding.pillStrobe.setOnClickListener {
            beaconHelper.performHapticClick()
            beaconHelper.toggleStrobe { isRunning ->
                binding.tvHeaderStrobeLabel.text = if (isRunning) "Torch: ON" else "Torch"
                binding.pillStrobe.setBackgroundResource(
                    if (isRunning) R.drawable.bg_neu_pill_selected else R.drawable.bg_neu_pill
                )
                binding.tvHeaderStrobeLabel.setTextColor(
                    ContextCompat.getColor(this, if (isRunning) R.color.black else R.color.text_primary)
                )
            }
        }
    }

    private fun startScreenVisualStrobe() {
        stopScreenVisualStrobe()
        binding.viewSirenVisualStrobe.visibility = View.VISIBLE
        visualStrobeHandler = Handler(Looper.getMainLooper())
        visualStrobeRunnable = object : Runnable {
            override fun run() {
                if (isFinishing || isDestroyed || !beaconHelper.isSirenRunning()) {
                    stopScreenVisualStrobe()
                    return
                }
                visualStrobeRed = !visualStrobeRed
                val color = if (visualStrobeRed) 0x55FF1744.toInt() else 0x55FFAB00.toInt()
                binding.viewSirenVisualStrobe.setBackgroundColor(color)
                visualStrobeHandler?.postDelayed(this, 180)
            }
        }
        visualStrobeHandler?.post(visualStrobeRunnable!!)
    }

    private fun stopScreenVisualStrobe() {
        visualStrobeHandler?.removeCallbacksAndMessages(null)
        visualStrobeHandler = null
        binding.viewSirenVisualStrobe.visibility = View.GONE
    }

    // --- Tab 1: Helplines ---

    private fun setupHelplinesTab() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentSearchQuery = s?.toString().orEmpty()
                binding.btnClearSearch.visibility = if (currentSearchQuery.isNotEmpty()) View.VISIBLE else View.GONE
                filterHelplines()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnClearSearch.setOnClickListener {
            binding.etSearch.setText("")
            binding.appBarHelplines.setExpanded(true, true)
        }

        binding.etSearch.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.appBarHelplines.setExpanded(true, true)
            }
        }

        // Scope Switcher Pills
        binding.btnScopeNational.setOnClickListener {
            switchDirectoryScope(0)
        }
        binding.btnScopeStates.setOnClickListener {
            switchDirectoryScope(1)
        }
        binding.btnScopeMetros.setOnClickListener {
            switchDirectoryScope(2)
        }

        // Category Chips (for National scope)
        val categories = HelplineCategory.values().toList()
        categoryAdapter = CategoryChipAdapter(categories, selectedCategory) { category ->
            selectedCategory = category
            beaconHelper.performHapticClick()
            filterHelplines()
        }
        binding.rvCategories.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvCategories.adapter = categoryAdapter

        // Helplines RecyclerView
        helplineAdapter = EmergencyCardAdapter(
            items = HelplinesRepository.helplines,
            onCallClicked = { helpline ->
                beaconHelper.performHapticClick()
                EmergencyActionHelper.dialNumber(this, helpline.number)
            },
            onCopyClicked = { helpline ->
                beaconHelper.performHapticClick()
                EmergencyActionHelper.copyToClipboard(this, helpline.name, helpline.number)
            },
            onShareClicked = { helpline ->
                beaconHelper.performHapticClick()
                EmergencyActionHelper.shareHelpline(this, helpline.name, helpline.number, helpline.description)
            }
        )
        binding.rvHelplines.layoutManager = LinearLayoutManager(this)
        binding.rvHelplines.adapter = helplineAdapter

        // State Directory Adapter
        stateAdapter = StateDirectoryAdapter(
            states = StateDirectoryRepository.statesAndUts,
            onDialNumber = { number ->
                beaconHelper.performHapticClick()
                EmergencyActionHelper.dialNumber(this, number)
            },
            onOpenPortal = { url ->
                beaconHelper.performHapticClick()
                EmergencyActionHelper.openWebUrl(this, url)
            }
        )
        binding.rvStates.layoutManager = LinearLayoutManager(this)
        binding.rvStates.adapter = stateAdapter

        // Metro & Expressways Adapter
        metroAdapter = MetroExpresswayAdapter(
            items = MetroExpresswayRepository.allEntries,
            onDialNumber = { number ->
                beaconHelper.performHapticClick()
                EmergencyActionHelper.dialNumber(this, number)
            }
        )
        binding.rvMetros.layoutManager = LinearLayoutManager(this)
        binding.rvMetros.adapter = metroAdapter
    }

    private fun switchDirectoryScope(scope: Int, saveState: Boolean = true) {
        activeDirectoryScope = scope
        if (saveState) {
            beaconHelper.performHapticClick()
            appStatePreferences.setLastDirectoryScope(scope)
        }

        val selectedTextColor = ContextCompat.getColor(this, R.color.black)
        val mutedColor = ContextCompat.getColor(this, R.color.text_secondary)

        binding.btnScopeNational.setBackgroundResource(
            if (scope == 0) R.drawable.bg_neu_pill_selected else R.drawable.bg_neu_pill
        )
        binding.btnScopeNational.setTextColor(if (scope == 0) selectedTextColor else mutedColor)

        binding.btnScopeStates.setBackgroundResource(
            if (scope == 1) R.drawable.bg_neu_pill_selected else R.drawable.bg_neu_pill
        )
        binding.btnScopeStates.setTextColor(if (scope == 1) selectedTextColor else mutedColor)

        binding.btnScopeMetros.setBackgroundResource(
            if (scope == 2) R.drawable.bg_neu_pill_selected else R.drawable.bg_neu_pill
        )
        binding.btnScopeMetros.setTextColor(if (scope == 2) selectedTextColor else mutedColor)

        // Visibility toggles
        binding.rvCategories.visibility = if (scope == 0) View.VISIBLE else View.GONE
        binding.rvHelplines.visibility = if (scope == 0) View.VISIBLE else View.GONE
        binding.rvStates.visibility = if (scope == 1) View.VISIBLE else View.GONE
        binding.rvMetros.visibility = if (scope == 2) View.VISIBLE else View.GONE

        binding.appBarHelplines.setExpanded(true, true)
        filterHelplines()
    }

    private fun filterHelplines() {
        when (activeDirectoryScope) {
            0 -> {
                val filtered = HelplinesRepository.search(currentSearchQuery, selectedCategory)
                helplineAdapter.updateList(filtered)
            }
            1 -> {
                val filtered = StateDirectoryRepository.searchStates(currentSearchQuery)
                stateAdapter.updateList(filtered)
            }
            2 -> {
                val filtered = MetroExpresswayRepository.searchMetros(currentSearchQuery)
                metroAdapter.updateList(filtered)
            }
        }
    }

    // --- Tab 2: First Aid ---

    private fun setupFirstAidTab() {
        firstAidAdapter = FirstAidAdapter(FirstAidRepository.guides) { guide ->
            beaconHelper.performHapticClick()
            FirstAidDetailDialog.newInstance(guide).show(supportFragmentManager, FirstAidDetailDialog.TAG)
        }
        binding.rvFirstAid.layoutManager = LinearLayoutManager(this)
        binding.rvFirstAid.adapter = firstAidAdapter
    }

    // --- Tab 3: Personal ICE Contacts ---

    private fun setupContactsTab() {
        personalContactsAdapter = PersonalContactsAdapter(
            contacts = contactsManager.getContacts(),
            onCallClicked = { contact ->
                beaconHelper.performHapticClick()
                EmergencyActionHelper.dialNumber(this, contact.phone)
            },
            onDeleteClicked = { contact ->
                beaconHelper.performHapticClick()
                contactsManager.removeContact(contact.id)
                refreshContactsList()
                Toast.makeText(this, getString(R.string.contact_deleted), Toast.LENGTH_SHORT).show()
            }
        )
        binding.rvContacts.layoutManager = LinearLayoutManager(this)
        binding.rvContacts.adapter = personalContactsAdapter

        binding.btnAddContact.setOnClickListener {
            beaconHelper.performHapticClick()
            AddContactDialog.newInstance {
                refreshContactsList()
            }.show(supportFragmentManager, AddContactDialog.TAG)
        }

        binding.btnBroadcastSosSms.setOnClickListener {
            beaconHelper.performHapticClick()
            val contacts = contactsManager.getContacts()
            EmergencyActionHelper.sendSosSms(this, contacts, currentLocationInfo)
        }

        refreshContactsList()
    }

    private fun refreshContactsList() {
        val list = contactsManager.getContacts()
        personalContactsAdapter.updateContacts(list)
        binding.tvEmptyContacts.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
    }

    // --- Tab 4: Nearby Help ---

    private fun setupNearbyTab() {
        binding.btnNearbyHospitals.setOnClickListener {
            beaconHelper.performHapticClick()
            EmergencyActionHelper.openNearbyMapSearch(this, "hospitals near me")
        }

        binding.btnNearbyPolice.setOnClickListener {
            beaconHelper.performHapticClick()
            EmergencyActionHelper.openNearbyMapSearch(this, "police stations near me")
        }

        binding.btnNearbyPharmacies.setOnClickListener {
            beaconHelper.performHapticClick()
            EmergencyActionHelper.openNearbyMapSearch(this, "24 hour pharmacies near me")
        }

        binding.btnNearbyFire.setOnClickListener {
            beaconHelper.performHapticClick()
            EmergencyActionHelper.openNearbyMapSearch(this, "fire stations near me")
        }
    }

    // --- Bottom Navigation with State Memory ---

    private fun setupBottomNav() {
        binding.navTabHelplines.setOnClickListener { switchTab(0) }
        binding.navTabFirstAid.setOnClickListener { switchTab(1) }
        binding.navTabContacts.setOnClickListener { switchTab(2) }
        binding.navTabNearby.setOnClickListener { switchTab(3) }
    }

    private fun switchTab(tabIndex: Int, saveState: Boolean = true) {
        if (saveState) {
            beaconHelper.performHapticClick()
            appStatePreferences.setLastSelectedTab(tabIndex)
        }

        binding.viewTabHelplines.visibility = if (tabIndex == 0) View.VISIBLE else View.GONE
        binding.viewTabFirstAid.visibility = if (tabIndex == 1) View.VISIBLE else View.GONE
        binding.viewTabContacts.visibility = if (tabIndex == 2) View.VISIBLE else View.GONE
        binding.viewTabNearby.visibility = if (tabIndex == 3) View.VISIBLE else View.GONE

        val primaryColor = ContextCompat.getColor(this, R.color.primary)
        val mutedColor = ContextCompat.getColor(this, R.color.text_secondary)

        binding.ivNavHelplines.setColorFilter(if (tabIndex == 0) primaryColor else mutedColor)
        binding.tvNavHelplines.setTextColor(if (tabIndex == 0) primaryColor else mutedColor)

        binding.ivNavFirstAid.setColorFilter(if (tabIndex == 1) primaryColor else mutedColor)
        binding.tvNavFirstAid.setTextColor(if (tabIndex == 1) primaryColor else mutedColor)

        binding.ivNavContacts.setColorFilter(if (tabIndex == 2) primaryColor else mutedColor)
        binding.tvNavContacts.setTextColor(if (tabIndex == 2) primaryColor else mutedColor)

        binding.ivNavNearby.setColorFilter(if (tabIndex == 3) primaryColor else mutedColor)
        binding.tvNavNearby.setTextColor(if (tabIndex == 3) primaryColor else mutedColor)
    }

    // --- Permissions & Location ---

    private fun checkAndRequestPermissions() {
        val permissions = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.SEND_SMS)
        }
        if (permissions.isNotEmpty()) {
            permissionLauncher.launch(permissions.toTypedArray())
        }
    }

    private fun fetchLocation() {
        locationHelper.requestSingleUpdate { loc ->
            currentLocationInfo = loc
            if (loc != null) {
                val latShort = String.format("%.3f", loc.latitude)
                val lngShort = String.format("%.3f", loc.longitude)
                binding.tvLocationHeader.text = "GPS: $latShort, $lngShort (±${loc.accuracyMeters.toInt()}m)"
                binding.tvNearbyLocationCoords.text = "Accurate GPS fix active (±${loc.accuracyMeters.toInt()}m). Tap any service below to navigate:"

                IndiaLocationResolver.resolve(this, loc.latitude, loc.longitude) { resolved ->
                    if (isFinishing || isDestroyed || resolved == null) return@resolve
                    val placeLabel = resolved.district.ifEmpty { resolved.city }
                    val stdSuffix = if (resolved.stdCode.isNotEmpty()) " • STD ${resolved.stdCode}" else ""
                    if (placeLabel.isNotEmpty()) {
                        binding.tvLocationHeader.text = "$placeLabel$stdSuffix (±${loc.accuracyMeters.toInt()}m)"
                    }
                    metroAdapter.updateDetectedLocation(resolved.stdCode, placeLabel)
                    stateAdapter.updateDetectedLocation(resolved.state, resolved.district)
                    helplineAdapter.updateDetectedStdCode(resolved.stdCode)
                }
            } else {
                binding.tvLocationHeader.text = "India • Emergency Ready"
            }
        }
    }

    override fun onPause() {
        super.onPause()
        if (beaconHelper.isSirenRunning()) {
            beaconHelper.stopSiren()
            stopScreenVisualStrobe()
            binding.tvHeaderSirenLabel.text = "Siren"
            binding.pillSiren.setBackgroundResource(R.drawable.bg_neu_pill)
            binding.tvHeaderSirenLabel.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
        }
        if (beaconHelper.isStrobeRunning()) {
            beaconHelper.stopStrobe()
            binding.tvHeaderStrobeLabel.text = "Torch"
            binding.pillStrobe.setBackgroundResource(R.drawable.bg_neu_pill)
            binding.tvHeaderStrobeLabel.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
        }
    }

    override fun onDestroy() {
        stopScreenVisualStrobe()
        try {
            adView?.destroy()
        } catch (_: Throwable) {}
        try {
            beaconHelper.releaseAll()
        } catch (_: Throwable) {}
        super.onDestroy()
    }
}
