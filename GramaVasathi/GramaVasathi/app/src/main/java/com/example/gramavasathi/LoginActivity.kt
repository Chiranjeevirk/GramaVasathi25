package com.example.gramavasathi

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔄 Check if already logged in
        val pref = getSharedPreferences("USER", MODE_PRIVATE)
        if (pref.getBoolean("isLoggedIn", false)) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        setContentView(R.layout.activity_login)

        val edtUsername = findViewById<EditText>(R.id.edtUsername)
        val edtPassword = findViewById<EditText>(R.id.edtPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val txtRegisterLink = findViewById<TextView>(R.id.txtRegisterLink)
        val txtAdminLogin = findViewById<TextView>(R.id.txtAdminLogin)

        val txtHeaderTitle = findViewById<TextView>(R.id.txtHeaderTitle)
        val tilUsername = findViewById<com.google.android.material.textfield.TextInputLayout>(R.id.tilUsername)

        var isAdminMode = false

        txtAdminLogin.setOnClickListener {
            isAdminMode = !isAdminMode
            if (isAdminMode) {
                txtHeaderTitle.text = "ADMIN LOGIN"
                edtUsername.hint = "Admin Email"
                txtAdminLogin.text = "User Login"
            } else {
                txtHeaderTitle.text = "USER LOGIN"
                edtUsername.hint = "Username"
                txtAdminLogin.text = "Admin Login"
            }
        }

        txtRegisterLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        btnLogin.setOnClickListener {

            val username = edtUsername.text.toString()
            val password = edtPassword.text.toString()

            if (isAdminMode) {
                // 🔐 SIMPLE ADMIN LOGIN
                if (username == "admin" && password == "1234") {
                    pref.edit().putBoolean("isLoggedIn", true).putBoolean("isAdmin", true).apply()
                    Toast.makeText(this, "Admin Login Success", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this, "Invalid Admin Credentials", Toast.LENGTH_SHORT).show()
                }
            } else {
                // 👤 SIMPLE USER LOGIN
                if (username.isNotEmpty() && password.isNotEmpty()) {
                    pref.edit().putBoolean("isLoggedIn", true).putBoolean("isAdmin", false).apply()
                    Toast.makeText(this, "User Login Success", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this, "Please enter credentials", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
