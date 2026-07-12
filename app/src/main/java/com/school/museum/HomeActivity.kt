package com.school.museum

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.school.museum.data.local.ArtworkEntity
import com.school.museum.data.local.MuseumEntity
import com.school.museum.data.local.RecognitionHistoryEntity
import com.tencent.mmkv.MMKV
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeActivity : AppCompatActivity() {

    private lateinit var museumNameTextView: TextView
    private lateinit var museumMetaTextView: TextView
    private lateinit var museumOverviewTextView: TextView
    private lateinit var museumTagsTextView: TextView
    private lateinit var museumHighlightsTextView: TextView
    private lateinit var museumArtworksTextView: TextView
    private lateinit var museumVisitorInfoTextView: TextView
    private lateinit var museumRouteTextView: TextView
    private lateinit var recommendationsTextView: TextView
    private lateinit var navProfile: TextView
    private lateinit var navScan: TextView
    private lateinit var buttonSwitchMuseum: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        museumNameTextView = findViewById(R.id.museum_name)
        museumMetaTextView = findViewById(R.id.museum_meta)
        museumOverviewTextView = findViewById(R.id.museum_overview)
        museumTagsTextView = findViewById(R.id.museum_tags)
        museumHighlightsTextView = findViewById(R.id.museum_highlights)
        museumArtworksTextView = findViewById(R.id.museum_artworks)
        museumVisitorInfoTextView = findViewById(R.id.museum_visitor_info)
        museumRouteTextView = findViewById(R.id.museum_route)
        recommendationsTextView = findViewById(R.id.personal_recommendations)
        navProfile = findViewById(R.id.nav_profile)
        navScan = findViewById(R.id.nav_scan)
        buttonSwitchMuseum = findViewById(R.id.button_switch_museum)

        setupNavigation()
        loadCurrentMuseum()
    }

    override fun onResume() {
        super.onResume()
        if (::museumNameTextView.isInitialized) {
            loadCurrentMuseum()
        }
    }

    private fun setupNavigation() {
        navProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
        }

        navScan.setOnClickListener {
            val intent = Intent(this, ScanningActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
        }

        buttonSwitchMuseum.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun loadCurrentMuseum() {
        lifecycleScope.launch {
            val homeData = withContext(Dispatchers.IO) {
                val app = application as App
                val mmkv = MMKV.defaultMMKV()
                app.database.ensureSeeded(app)
                val museumId = mmkv.decodeInt(
                    AppConstants.KEY_CURRENT_MUSEUM_ID,
                    AppConstants.DEFAULT_MUSEUM_ID
                )
                val dao = app.database.museumDao()
                val historyDao = app.database.recognitionHistoryDao()
                val museum = dao.getMuseumById(museumId)
                    ?: app.database.museumDao().getAllMuseums().firstOrNull()
                museum?.let { mmkv.encode(AppConstants.KEY_CURRENT_MUSEUM_ID, it.id) }
                val artworks = museum?.let { dao.getArtworksByMuseum(it.id) }.orEmpty()
                val history = museum?.let { historyDao.getRecentByMuseum(it.id, 5) }.orEmpty()
                HomeData(museum, artworks, history)
            }
            renderHome(homeData)
        }
    }

    private fun renderHome(data: HomeData) {
        val museum = data.museum
        if (museum == null) {
            museumNameTextView.text = getString(R.string.home_no_museum_selected)
            museumMetaTextView.text = ""
            museumOverviewTextView.text = getString(R.string.home_no_museum_hint)
            museumTagsTextView.text = ""
            museumHighlightsTextView.text = ""
            museumArtworksTextView.text = ""
            museumVisitorInfoTextView.text = ""
            museumRouteTextView.text = ""
            recommendationsTextView.text = getString(R.string.home_recommendations_empty)
            return
        }
        museumNameTextView.text = museum.name
        museumMetaTextView.text = "${museum.city}, ${museum.country} · Top ${museum.rank}"
        museumOverviewTextView.text = museum.overview
        museumTagsTextView.text = museum.tags
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString("  /  ") { it.replaceFirstChar(Char::uppercaseChar) }
        museumHighlightsTextView.text = museum.highlightExhibits
        museumArtworksTextView.text = buildArtworkHighlights(data.artworks, museum)
        museumVisitorInfoTextView.text = museum.visitorInfo
        museumRouteTextView.text = museum.recommendedRoute
        recommendationsTextView.text = buildRecommendations(museum, data.artworks, data.history)
    }

    private fun buildArtworkHighlights(
        artworks: List<ArtworkEntity>,
        museum: MuseumEntity
    ): String {
        if (artworks.isEmpty()) {
            return museum.highlightExhibits
        }
        return artworks.take(4).joinToString("\n\n") { artwork ->
            "${artwork.name}\n${artwork.artist} · ${artwork.era} · ${artwork.style}\n${artwork.description}"
        }
    }

    private fun buildRecommendations(
        museum: MuseumEntity,
        artworks: List<ArtworkEntity>,
        history: List<RecognitionHistoryEntity>
    ): String {
        val scannedNames = history.map { it.artworkName }.distinct().take(3)
        val suggestedArtworks = artworks
            .filterNot { artwork -> scannedNames.any { it.equals(artwork.name, ignoreCase = true) } }
            .take(3)
        val artistLine = suggestedArtworks
            .map { "${it.name} (${it.artist})" }
            .joinToString("; ")
            .ifBlank { museum.highlightExhibits }
        val historyLine = if (scannedNames.isEmpty()) {
            getString(R.string.home_recommendations_no_history)
        } else {
            getString(R.string.home_recommendations_history_basis, scannedNames.joinToString(", "))
        }
        val style = MMKV.defaultMMKV().decodeString(AppConstants.KEY_GUIDE_STYLE, AppConstants.DEFAULT_GUIDE_STYLE)
        val role = MMKV.defaultMMKV().decodeString(AppConstants.KEY_EXPERT_ROLE, AppConstants.DEFAULT_EXPERT_ROLE)

        return getString(
            R.string.home_recommendations_body,
            historyLine,
            artistLine,
            museum.tags.replace(",", ", "),
            museum.recommendedRoute,
            role,
            style
        )
    }

    private data class HomeData(
        val museum: MuseumEntity?,
        val artworks: List<ArtworkEntity>,
        val history: List<RecognitionHistoryEntity>
    )
}
