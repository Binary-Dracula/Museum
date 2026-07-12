package com.school.museum

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.tencent.mmkv.MMKV
import java.util.Calendar
import kotlin.math.max

class RegisterActivity : AppCompatActivity() {

    // UI component references
    private lateinit var editTextFullName: EditText
    private lateinit var editTextEmail: EditText
    private lateinit var editTextPassword: EditText
    private lateinit var textViewRegion: TextView
    private lateinit var textViewYear: TextView
    private lateinit var textViewMonth: TextView
    private lateinit var textViewDay: TextView
    private lateinit var radioGroupGender: RadioGroup
    private lateinit var textViewInterests: TextView
    private lateinit var buttonRegister: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        // Initialize views
        editTextFullName = findViewById(R.id.editTextFullName)
        editTextEmail = findViewById(R.id.editTextEmail)
        editTextPassword = findViewById(R.id.editTextPassword)
        textViewRegion = findViewById(R.id.textViewRegion)
        textViewYear = findViewById(R.id.textViewYear)
        textViewMonth = findViewById(R.id.textViewMonth)
        textViewDay = findViewById(R.id.textViewDay)
        radioGroupGender = findViewById(R.id.radioGroupGender)
        textViewInterests = findViewById(R.id.textViewInterests)
        buttonRegister = findViewById(R.id.buttonRegister)

        // Set default gender to Male
        radioGroupGender.check(R.id.radioButtonMale)

        setupClickListeners()

        // Set default Region and Interests so registration works without extra selections.
        val regions = resources.getStringArray(R.array.region_options)
        if (regions.isNotEmpty()) {
            textViewRegion.text = regions[0]
        }
        val interests = resources.getStringArray(R.array.interests_options)
        if (interests.isNotEmpty()) {
            textViewInterests.text = interests[0]
        }
    }

    private fun setupClickListeners() {
        textViewRegion.setOnClickListener {
            showRegionDialog()
        }

        val birthDateClickListener = { _: View -> showDatePickerDialog() }
        textViewYear.setOnClickListener(birthDateClickListener)
        textViewMonth.setOnClickListener(birthDateClickListener)
        textViewDay.setOnClickListener(birthDateClickListener)

        textViewInterests.setOnClickListener {
            showInterestsDialog()
        }

        buttonRegister.setOnClickListener {
            if (validateInput()) {
                saveUserData()
                Toast.makeText(this, "Registration Successful!", Toast.LENGTH_LONG).show()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
        }
    }

    private fun showRegionDialog() {
        val regions = resources.getStringArray(R.array.region_options)
        AlertDialog.Builder(this)
            .setTitle("Select Region")
            .setItems(regions) { _, which ->
                textViewRegion.text = regions[which]
            }
            .show()
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
            textViewYear.text = selectedYear.toString()
            textViewMonth.text = (selectedMonth + 1).toString() // Month is 0-based
            textViewDay.text = selectedDay.toString()
        }, year, month, day).show()
    }

    private fun showInterestsDialog() {
        val interests = resources.getStringArray(R.array.interests_options)
        AlertDialog.Builder(this)
            .setTitle("Select Interest")
            .setItems(interests) { _, which ->
                textViewInterests.text = interests[which]
            }
            .show()
    }

    private fun validateInput(): Boolean {
        val password = editTextPassword.text.toString().trim()

        if (editTextFullName.text.isBlank() ||
            editTextEmail.text.isBlank() ||
            password.isEmpty() ||
            textViewYear.text.contentEquals(getString(R.string.register_year)) ||
            radioGroupGender.checkedRadioButtonId == -1 ||
            textViewRegion.text.isBlank() ||
            textViewInterests.text.isBlank()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return false
        }
        
        return true
    }

    private fun saveUserData() {
        val mmkv = MMKV.defaultMMKV()
        val selectedGenderId = radioGroupGender.checkedRadioButtonId
        val gender = if (selectedGenderId != -1) findViewById<RadioButton>(selectedGenderId).text.toString() else "Not Specified"
        val birthDate = "${textViewYear.text}-${textViewMonth.text}-${textViewDay.text}"
        val password = editTextPassword.text.toString().trim()
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val age = max(5, currentYear - textViewYear.text.toString().toInt())

        val fullName = editTextFullName.text.toString().trim()
        mmkv.encode(AppConstants.KEY_USER_USERNAME, fullName)
        mmkv.encode(AppConstants.KEY_USER_PASSWORD, password)
        mmkv.encode(AppConstants.KEY_LAST_LOGIN_EMAIL, editTextEmail.text.toString())
        mmkv.encode("KEY_REGION", textViewRegion.text.toString())
        mmkv.encode("KEY_BIRTH_DATE", birthDate)
        mmkv.encode("KEY_GENDER", gender)
        mmkv.encode("KEY_INTERESTS", textViewInterests.text.toString())
        mmkv.encode(AppConstants.KEY_USER_AGE, age)
        mmkv.encode(AppConstants.KEY_GUIDE_STYLE, AppConstants.DEFAULT_GUIDE_STYLE)
        mmkv.encode(AppConstants.KEY_EXPERT_ROLE, AppConstants.DEFAULT_EXPERT_ROLE)
        mmkv.encode(AppConstants.KEY_INTEREST_TOPIC, AppConstants.DEFAULT_INTEREST_TOPIC)
        if (!mmkv.containsKey(AppConstants.KEY_CURRENT_MUSEUM_ID)) {
            mmkv.encode(AppConstants.KEY_CURRENT_MUSEUM_ID, AppConstants.DEFAULT_MUSEUM_ID)
        }

        // Set a default spoken language from the selected region.
        val region = textViewRegion.text.toString()
        val language = when {
            region.contains("China") -> "Chinese"
            region.contains("Japan") -> "Japanese"
            region.contains("France") -> "French"
            region.contains("United States") || region.contains("United Kingdom") -> "English"
            else -> "English"
        }
        mmkv.encode(AppConstants.KEY_USER_LANGUAGE, language)

        Log.d("RegisterActivity", "User data saved: " +
            "Username=${editTextFullName.text}, Password=[STORED], Email=${editTextEmail.text}, Region=${textViewRegion.text}, " +
            "BirthDate=$birthDate, Gender=$gender, Interests=${textViewInterests.text}, Language=$language, Age=$age")
    }
}
