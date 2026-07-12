package com.school.museum

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView // Import TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.tencent.mmkv.MMKV

class LoginActivity : AppCompatActivity() {

    private lateinit var editTextUsername: EditText
    private lateinit var editTextPassword: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        editTextUsername = findViewById(R.id.editTextUsername)
        editTextPassword = findViewById(R.id.editTextPassword)
        val buttonLogin = findViewById<Button>(R.id.buttonLogin)
        val textViewGoToRegister = findViewById<TextView>(R.id.buttonGoToRegister) // Changed from Button to TextView

        // Auto-fill from MMKV
        val mmkv = MMKV.defaultMMKV()
        val storedEmail = mmkv.decodeString(AppConstants.KEY_LAST_LOGIN_EMAIL)
        val storedPassword = mmkv.decodeString(AppConstants.KEY_USER_PASSWORD) // Retrieve stored password

        if (!storedEmail.isNullOrEmpty()) {
            editTextUsername.setText(storedEmail)
        }
        if (!storedPassword.isNullOrEmpty()) {
            editTextPassword.setText(storedPassword) // Auto-fill password
        }

        buttonLogin.setOnClickListener {
            val enteredUsername = editTextUsername.text.toString().trim()
            val enteredPassword = editTextPassword.text.toString().trim()

            if (enteredUsername.isEmpty() || enteredPassword.isEmpty()) {
                Toast.makeText(this, "Please enter username and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Retrieve stored credentials again for validation
            // (Could also store them in activity variables if preferred after first read)
            val validatedEmail = mmkv.decodeString(AppConstants.KEY_LAST_LOGIN_EMAIL)
            val validatedPassword = mmkv.decodeString(AppConstants.KEY_USER_PASSWORD)

            if (enteredUsername == validatedEmail && enteredPassword == validatedPassword) {
                mmkv.encode(AppConstants.KEY_LAST_LOGIN_EMAIL, enteredUsername)
                Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, HomeActivity::class.java))
                finish() // Finish LoginActivity so user can't go back to it
            } else {
                Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show()
            }
        }

        textViewGoToRegister.setOnClickListener { // Changed from buttonGoToRegister
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
