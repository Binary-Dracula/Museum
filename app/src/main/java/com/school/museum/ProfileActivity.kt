package com.school.museum

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.tencent.mmkv.MMKV
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfileActivity : AppCompatActivity() {

    private lateinit var userNameTextView: TextView
    private lateinit var museumTextView: TextView
    private lateinit var styleTextView: TextView
    private lateinit var roleTextView: TextView
    private lateinit var languageTextView: TextView
    private lateinit var historyButton: TextView
    private lateinit var navHome: TextView
    private lateinit var navProfile: TextView
    private lateinit var navScan: TextView
    private lateinit var settingsButton: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        userNameTextView = findViewById(R.id.user_name)
        museumTextView = findViewById(R.id.profile_museum)
        styleTextView = findViewById(R.id.profile_style)
        roleTextView = findViewById(R.id.profile_role)
        languageTextView = findViewById(R.id.profile_language)
        historyButton = findViewById(R.id.history_button)
        navHome = findViewById(R.id.nav_home)
        navProfile = findViewById(R.id.nav_profile)
        navScan = findViewById(R.id.nav_scan)
        settingsButton = findViewById(R.id.settings_button)

        loadUserData()
        setupNavigation()
    }

    override fun onResume() {
        super.onResume()
        if (::userNameTextView.isInitialized) {
            loadUserData()
        }
    }

    private fun loadUserData() {
        val mmkv = MMKV.defaultMMKV()
        val userName = mmkv.decodeString(AppConstants.KEY_USER_USERNAME)
        val email = mmkv.decodeString(AppConstants.KEY_LAST_LOGIN_EMAIL)
        userNameTextView.text = userName ?: email ?: "User"
        styleTextView.text = getString(
            R.string.profile_style_line,
            mmkv.decodeString(AppConstants.KEY_GUIDE_STYLE, AppConstants.DEFAULT_GUIDE_STYLE)
        )
        roleTextView.text = getString(
            R.string.profile_role_line,
            mmkv.decodeString(AppConstants.KEY_EXPERT_ROLE, AppConstants.DEFAULT_EXPERT_ROLE)
        )
        languageTextView.text = getString(
            R.string.profile_language_line,
            mmkv.decodeString(AppConstants.KEY_USER_LANGUAGE, "English")
        )
        lifecycleScope.launch {
            val museumName = withContext(Dispatchers.IO) {
                val museumId = mmkv.decodeInt(AppConstants.KEY_CURRENT_MUSEUM_ID, 1)
                (application as App).database.museumDao().getMuseumById(museumId)?.name
            } ?: getString(R.string.home_no_museum_selected)
            museumTextView.text = getString(R.string.profile_museum_line, museumName)
        }
    }

    private fun setupNavigation() {
        navHome.setOnClickListener {
            // Navigate to HomeActivity, but don't create a new instance if it's already running
            val intent = Intent(this, HomeActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
        }

        settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        historyButton.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        navScan.setOnClickListener {
            val intent = Intent(this, ScanningActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
        }

        // Profile button is selected, no action needed
        navProfile.setOnClickListener {
            // Already on the profile screen
        }
    }
}
