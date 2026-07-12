package com.school.museum

import android.app.AlertDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.school.museum.data.local.MuseumEntity
import com.tencent.mmkv.MMKV
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsActivity : AppCompatActivity() {

    private lateinit var backButton: ImageButton
    private lateinit var museumSelector: AutoCompleteTextView
    private lateinit var topicSelector: AutoCompleteTextView
    private lateinit var styleSelector: AutoCompleteTextView
    private lateinit var roleSelector: AutoCompleteTextView
    private lateinit var qwenRegionSelector: AutoCompleteTextView
    private lateinit var qwenModelSelector: AutoCompleteTextView
    private lateinit var qwenApiKeyInput: EditText
    private lateinit var qwenWorkspaceIdInput: EditText
    private lateinit var klingApiKeyInput: EditText
    private lateinit var klingModelInput: EditText
    private lateinit var klingDurationSelector: AutoCompleteTextView
    private lateinit var klingSynthesisUrlInput: EditText
    private lateinit var klingTaskUrlInput: EditText
    private lateinit var saveButton: Button
    private var museums: List<MuseumEntity> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        backButton = findViewById(R.id.back_button)
        museumSelector = findViewById(R.id.museum_selector)
        topicSelector = findViewById(R.id.topic_selector)
        styleSelector = findViewById(R.id.style_selector)
        roleSelector = findViewById(R.id.role_selector)
        qwenRegionSelector = findViewById(R.id.qwen_region_selector)
        qwenModelSelector = findViewById(R.id.qwen_model_selector)
        qwenApiKeyInput = findViewById(R.id.qwen_api_key_input)
        qwenWorkspaceIdInput = findViewById(R.id.qwen_workspace_id_input)
        klingApiKeyInput = findViewById(R.id.kling_api_key_input)
        klingModelInput = findViewById(R.id.kling_model_input)
        klingDurationSelector = findViewById(R.id.kling_duration_selector)
        klingSynthesisUrlInput = findViewById(R.id.kling_synthesis_url_input)
        klingTaskUrlInput = findViewById(R.id.kling_task_url_input)
        saveButton = findViewById(R.id.button_save_settings)

        backButton.setOnClickListener {
            finish()
        }

        setupStaticSelectors()
        loadSettings()

        saveButton.setOnClickListener {
            saveSettings()
        }
    }

    private fun setupStaticSelectors() {
        configureSelectionField(
            field = topicSelector,
            title = getString(R.string.settings_interest_topic),
            options = resources.getStringArray(R.array.interest_topic_options).toList()
        )
        configureSelectionField(
            field = styleSelector,
            title = getString(R.string.settings_guide_style),
            options = resources.getStringArray(R.array.guide_style_options).toList()
        )
        configureSelectionField(
            field = roleSelector,
            title = getString(R.string.settings_expert_role),
            options = resources.getStringArray(R.array.expert_role_options).toList()
        )
        configureSelectionField(
            field = qwenRegionSelector,
            title = getString(R.string.settings_qwen_region),
            options = resources.getStringArray(R.array.qwen_region_options).toList()
        )
        configureSelectionField(
            field = qwenModelSelector,
            title = getString(R.string.settings_qwen_model),
            options = resources.getStringArray(R.array.qwen_model_options).toList()
        )
        configureSelectionField(
            field = klingDurationSelector,
            title = getString(R.string.settings_kling_duration),
            options = klingDurationOptions()
        )
    }

    private fun loadSettings() {
        lifecycleScope.launch {
            museums = withContext(Dispatchers.IO) {
                (application as App).database.run {
                    ensureSeeded(this@SettingsActivity)
                    museumDao().getAllMuseums()
                }
            }
            museumSelector.setAdapter(
                ArrayAdapter(
                    this@SettingsActivity,
                    android.R.layout.simple_dropdown_item_1line,
                    museums.map { "${it.rank}. ${it.name}" }
                )
            )

            val mmkv = MMKV.defaultMMKV()
            val museumId = mmkv.decodeInt(AppConstants.KEY_CURRENT_MUSEUM_ID, 1)
            val currentMuseum = museums.firstOrNull { it.id == museumId } ?: museums.firstOrNull()
            configureSelectionField(
                field = museumSelector,
                title = getString(R.string.settings_current_museum),
                options = museums.map { "${it.rank}. ${it.name}" }
            )
            museumSelector.setText(currentMuseum?.let { "${it.rank}. ${it.name}" } ?: "", false)
            topicSelector.setText(
                mmkv.decodeString(AppConstants.KEY_INTEREST_TOPIC, AppConstants.DEFAULT_INTEREST_TOPIC),
                false
            )
            styleSelector.setText(
                mmkv.decodeString(AppConstants.KEY_GUIDE_STYLE, AppConstants.DEFAULT_GUIDE_STYLE),
                false
            )
            roleSelector.setText(
                mmkv.decodeString(AppConstants.KEY_EXPERT_ROLE, AppConstants.DEFAULT_EXPERT_ROLE),
                false
            )
            qwenRegionSelector.setText(
                mmkv.decodeString(AppConstants.KEY_QWEN_REGION, AppConstants.DEFAULT_QWEN_REGION),
                false
            )
            qwenModelSelector.setText(
                mmkv.decodeString(AppConstants.KEY_QWEN_MODEL, AppConstants.DEFAULT_QWEN_MODEL),
                false
            )
            qwenApiKeyInput.setText(AppConstants.DEFAULT_QWEN_API_KEY)
            qwenWorkspaceIdInput.setText(mmkv.decodeString(AppConstants.KEY_QWEN_WORKSPACE_ID, ""))
            klingApiKeyInput.setText(AppConstants.DEFAULT_KLING_API_KEY)
            klingModelInput.setText(mmkv.decodeString(AppConstants.KEY_KLING_MODEL, AppConstants.DEFAULT_KLING_MODEL))
            klingDurationSelector.setText(
                mmkv.decodeInt(
                    AppConstants.KEY_KLING_VIDEO_DURATION_SECONDS,
                    AppConstants.DEFAULT_KLING_VIDEO_DURATION_SECONDS
                ).coerceIn(
                    AppConstants.MIN_KLING_VIDEO_DURATION_SECONDS,
                    AppConstants.MAX_KLING_V3_VIDEO_DURATION_SECONDS
                ).toString(),
                false
            )
            klingSynthesisUrlInput.setText(mmkv.decodeString(AppConstants.KEY_KLING_SYNTHESIS_URL, AppConstants.DEFAULT_KLING_SYNTHESIS_URL))
            klingTaskUrlInput.setText(mmkv.decodeString(AppConstants.KEY_KLING_TASK_QUERY_URL_BASE, AppConstants.DEFAULT_KLING_TASK_QUERY_URL_BASE))
        }
    }

    private fun saveSettings() {
        val mmkv = MMKV.defaultMMKV()
        val museumSelection = museumSelector.text.toString()
        val selectedMuseum = museums.firstOrNull { "${it.rank}. ${it.name}" == museumSelection }
        (selectedMuseum ?: museums.firstOrNull())?.let { mmkv.encode(AppConstants.KEY_CURRENT_MUSEUM_ID, it.id) }
        mmkv.encode(AppConstants.KEY_INTEREST_TOPIC, topicSelector.text.toString().ifBlank { AppConstants.DEFAULT_INTEREST_TOPIC })
        mmkv.encode(AppConstants.KEY_GUIDE_STYLE, styleSelector.text.toString().ifBlank { AppConstants.DEFAULT_GUIDE_STYLE })
        mmkv.encode(AppConstants.KEY_EXPERT_ROLE, roleSelector.text.toString().ifBlank { AppConstants.DEFAULT_EXPERT_ROLE })
        mmkv.encode(AppConstants.KEY_QWEN_REGION, qwenRegionSelector.text.toString().ifBlank { AppConstants.DEFAULT_QWEN_REGION })
        mmkv.encode(AppConstants.KEY_QWEN_MODEL, qwenModelSelector.text.toString().ifBlank { AppConstants.DEFAULT_QWEN_MODEL })
        mmkv.encode(AppConstants.KEY_QWEN_API_KEY, AppConstants.DEFAULT_QWEN_API_KEY)
        mmkv.encode(AppConstants.KEY_QWEN_WORKSPACE_ID, qwenWorkspaceIdInput.text.toString().trim())
        mmkv.encode(AppConstants.KEY_KLING_API_KEY, AppConstants.DEFAULT_KLING_API_KEY)
        mmkv.encode(AppConstants.KEY_KLING_MODEL, klingModelInput.text.toString().trim().ifBlank { AppConstants.DEFAULT_KLING_MODEL })
        mmkv.encode(AppConstants.KEY_KLING_VIDEO_DURATION_SECONDS, selectedKlingDuration())
        mmkv.encode(AppConstants.KEY_KLING_SYNTHESIS_URL, klingSynthesisUrlInput.text.toString().trim().ifBlank { AppConstants.DEFAULT_KLING_SYNTHESIS_URL })
        mmkv.encode(AppConstants.KEY_KLING_TASK_QUERY_URL_BASE, normalizeBaseUrl(klingTaskUrlInput.text.toString()))
        Toast.makeText(this, getString(R.string.settings_saved), Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun normalizeBaseUrl(value: String): String {
        val trimmed = value.trim().ifBlank { AppConstants.DEFAULT_KLING_TASK_QUERY_URL_BASE }
        return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
    }

    private fun selectedKlingDuration(): Int =
        klingDurationSelector.text.toString().toIntOrNull()
            ?.coerceIn(
                AppConstants.MIN_KLING_VIDEO_DURATION_SECONDS,
                AppConstants.MAX_KLING_V3_VIDEO_DURATION_SECONDS
            )
            ?: AppConstants.DEFAULT_KLING_VIDEO_DURATION_SECONDS

    private fun klingDurationOptions(): List<String> =
        (AppConstants.MIN_KLING_VIDEO_DURATION_SECONDS..AppConstants.MAX_KLING_V3_VIDEO_DURATION_SECONDS step 5)
            .map { it.toString() }

    private fun configureSelectionField(
        field: AutoCompleteTextView,
        title: String,
        options: List<String>
    ) {
        field.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, options))
        field.threshold = 0
        field.isFocusable = false
        field.isCursorVisible = false
        field.keyListener = null
        field.setOnClickListener {
            showSelectionDialog(title, options, field)
        }
    }

    private fun showSelectionDialog(
        title: String,
        options: List<String>,
        field: AutoCompleteTextView
    ) {
        if (options.isEmpty()) {
            Toast.makeText(this, getString(R.string.settings_no_options), Toast.LENGTH_SHORT).show()
            return
        }
        val checkedIndex = options.indexOf(field.text.toString()).takeIf { it >= 0 } ?: -1
        AlertDialog.Builder(this)
            .setTitle(title)
            .setSingleChoiceItems(options.toTypedArray(), checkedIndex) { dialog, which ->
                field.setText(options[which], false)
                dialog.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }
}
