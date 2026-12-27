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
    private var filtersExpanded: Boolean = true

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

        // Restore last active tab & directory scope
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
        binding.includeHeader.tvVersionBadge.text = getString(R.string.app_version_name)

        binding.includeHeader.ivHeaderLogo.setOnClickListener {
            beaconHelper.performHapticClick()
            val intent = Intent(this, WelcomeActivity::class.java).apply {
                putExtra(WelcomeActivity.EXTRA_SHOW_WELCOME, true)
            }
            startActivity(intent)
        }

        binding.includeHeader.btnAboutApp.setOnClickListener {
            beaconHelper.performHapticClick()
            AboutAppDialog.newInstance().show(supportFragmentManager, AboutAppDialog.TAG)
        }
    }

    // --- Hero SOS Banner & Flashing Siren ---

    private fun setupSosBanner() {
        val sos = binding.includeSosCard
        sos.btnSosHero.setOnClickListener {
            beaconHelper.performHapticClick()
            SosCountdownDialog.newInstance().show(supportFragmentManager, SosCountdownDialog.TAG)
        }

        sos.pillSiren.setOnClickListener {
            beaconHelper.performHapticClick()
            beaconHelper.toggleSiren { isRunning ->
                updateSirenPillUi(isRunning)
                updateStrobePillUi(beaconHelper.isStrobeRunning())

                if (isRunning) {
                    startScreenVisualStrobe()
                } else {
                    stopScreenVisualStrobe()
                }
            }
        }

        sos.pillStrobe.setOnClickListener {
            beaconHelper.performHapticClick()
            beaconHelper.toggleStrobe { isRunning ->
                updateStrobePillUi(isRunning)
            }
        }
    }

    private fun updateSirenPillUi(isRunning: Boolean) {
        val sos = binding.includeSosCard
        sos.tvHeaderSirenLabel.text = if (isRunning) "Siren: ON" else getString(R.string.siren_short)
        sos.pillSiren.setBackgroundResource(
            if (isRunning) R.drawable.bg_neu_pill_selected else R.drawable.bg_neu_pill
        )
        val textColor = ContextCompat.getColor(this, if (isRunning) R.color.v4_bg_primary else R.color.v4_text_primary)
        val iconColor = ContextCompat.getColor(this, if (isRunning) R.color.v4_bg_primary else R.color.v4_gold)
        sos.tvHeaderSirenLabel.setTextColor(textColor)
        sos.ivHeaderSirenIcon.setColorFilter(iconColor)
    }

    private fun updateStrobePillUi(isRunning: Boolean) {
        val sos = binding.includeSosCard
        sos.tvHeaderStrobeLabel.text = if (isRunning) "Torch: ON" else getString(R.string.torch_short)
        sos.pillStrobe.setBackgroundResource(
            if (isRunning) R.drawable.bg_neu_pill_selected else R.drawable.bg_neu_pill
        )
        val textColor = ContextCompat.getColor(this, if (isRunning) R.color.v4_bg_primary else R.color.v4_text_primary)
        val iconColor = ContextCompat.getColor(this, if (isRunning) R.color.v4_bg_primary else R.color.v4_gold)
        sos.tvHeaderStrobeLabel.setTextColor(textColor)
        sos.ivHeaderStrobeIcon.setColorFilter(iconColor)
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
                val color = if (visualStrobeRed) 0x55E53945.toInt() else 0x55FFBD35.toInt()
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
        val searchBar = binding.includeSearchBar
        searchBar.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentSearchQuery = s?.toString().orEmpty()
                searchBar.btnClearSearch.visibility = if (currentSearchQuery.isNotEmpty()) View.VISIBLE else View.GONE
                filterHelplines()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        searchBar.btnClearSearch.setOnClickListener {
            searchBar.etSearch.setText("")
            binding.appBarHelplines.setExpanded(true, true)
        }

        searchBar.etSearch.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.appBarHelplines.setExpanded(true, true)
            }
        }

        searchBar.btnToggleFilters.setOnClickListener {
            beaconHelper.performHapticClick()
            filtersExpanded = !filtersExpanded
            if (activeDirectoryScope == 0) {
                binding.rvCategories.visibility = if (filtersExpanded) View.VISIBLE else View.GONE
            } else {
                switchDirectoryScope(0)
            }
        }

        // Scope Switcher Pills
        binding.btnScopeNational.setOnClickListener { switchDirectoryScope(0) }
        binding.btnScopeStates.setOnClickListener { switchDirectoryScope(1) }
        binding.btnScopeMetros.setOnClickListener { switchDirectoryScope(2) }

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

        val selectedTextColor = ContextCompat.getColor(this, R.color.v4_bg_primary)
        val mutedColor = ContextCompat.getColor(this, R.color.v4_text_secondary)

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
        binding.rvCategories.visibility = if (scope == 0 && filtersExpanded) View.VISIBLE else View.GONE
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
            onEditClicked = { contact ->
                beaconHelper.performHapticClick()
                AddContactDialog.newInstance(existingContact = contact) {
                    refreshContactsList()
                }.show(supportFragmentManager, AddContactDialog.TAG)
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
        binding.includeEmptyContacts.tvEmptyContacts.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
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

    // --- Floating Pill Bottom Navigation with Smooth Transitions ---

    private fun setupBottomNav() {
        val nav = binding.includeBottomNav
        nav.navTabHelplines.setOnClickListener { switchTab(0) }
        nav.navTabFirstAid.setOnClickListener { switchTab(1) }
        nav.navTabContacts.setOnClickListener { switchTab(2) }
        nav.navTabNearby.setOnClickListener { switchTab(3) }
    }

    private fun switchTab(tabIndex: Int, saveState: Boolean = true) {
        if (saveState) {
            beaconHelper.performHapticClick()
            appStatePreferences.setLastSelectedTab(tabIndex)
        }

        val tabs = listOf(
            binding.viewTabHelplines,
            binding.viewTabFirstAid,
            binding.viewTabContacts,
            binding.viewTabNearby
        )
        tabs.forEachIndexed { index, view ->
            if (index == tabIndex) {
                if (view.visibility != View.VISIBLE) {
                    view.alpha = 0f
                    view.visibility = View.VISIBLE
                    view.animate().alpha(1f).setDuration(180).start()
                }
            } else {
                view.visibility = View.GONE
            }
        }

        val goldColor = ContextCompat.getColor(this, R.color.v4_gold)
        val mutedColor = ContextCompat.getColor(this, R.color.v4_text_secondary)
        val nav = binding.includeBottomNav

        val navItems = listOf(
            Triple(nav.navTabHelplines, nav.ivNavHelplines, Pair(nav.tvNavHelplines, nav.indNavHelplines)),
            Triple(nav.navTabFirstAid, nav.ivNavFirstAid, Pair(nav.tvNavFirstAid, nav.indNavFirstAid)),
            Triple(nav.navTabContacts, nav.ivNavContacts, Pair(nav.tvNavContacts, nav.indNavContacts)),
            Triple(nav.navTabNearby, nav.ivNavNearby, Pair(nav.tvNavNearby, nav.indNavNearby))
        )

        navItems.forEachIndexed { index, (container, icon, labelAndInd) ->
            val isActive = index == tabIndex
            val (label, indicator) = labelAndInd
            container.setBackgroundResource(if (isActive) R.drawable.bg_v4_nav_item_active else 0)
            icon.setColorFilter(if (isActive) goldColor else mutedColor)
            label.setTextColor(if (isActive) goldColor else mutedColor)
            label.setTypeface(null, if (isActive) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)
            indicator.visibility = if (isActive) View.VISIBLE else View.INVISIBLE
        }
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
                binding.includeHeader.tvLocationHeader.text = "GPS: $latShort, $lngShort (±${loc.accuracyMeters.toInt()}m)"
                binding.tvNearbyLocationCoords.text = "Accurate GPS fix active (±${loc.accuracyMeters.toInt()}m). Tap any service below to navigate:"

                IndiaLocationResolver.resolve(this, loc.latitude, loc.longitude) { resolved ->
                    if (isFinishing || isDestroyed || resolved == null) return@resolve
                    val placeLabel = resolved.district.ifEmpty { resolved.city }
                    val stdSuffix = if (resolved.stdCode.isNotEmpty()) " • STD ${resolved.stdCode}" else ""
                    if (placeLabel.isNotEmpty()) {
                        binding.includeHeader.tvLocationHeader.text = "$placeLabel$stdSuffix (±${loc.accuracyMeters.toInt()}m)"
                    }
                    metroAdapter.updateDetectedLocation(resolved.stdCode, placeLabel)
                    stateAdapter.updateDetectedLocation(resolved.state, resolved.district)
                    helplineAdapter.updateDetectedStdCode(resolved.stdCode)
                }
            } else {
                binding.includeHeader.tvLocationHeader.text = "India • Emergency Ready"
            }
        }
    }

    override fun onPause() {
        super.onPause()
        if (beaconHelper.isSirenRunning()) {
            beaconHelper.stopSiren()
            stopScreenVisualStrobe()
            updateSirenPillUi(false)
        }
        if (beaconHelper.isStrobeRunning()) {
            beaconHelper.stopStrobe()
            updateStrobePillUi(false)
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
