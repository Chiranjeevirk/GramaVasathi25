package com.example.gramavasathi

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val edtFullName = findViewById<EditText>(R.id.edtFullName)
        val edtEmail = findViewById<EditText>(R.id.edtEmail)
        val edtUsername = findViewById<EditText>(R.id.edtUsername)
        val edtPassword = findViewById<EditText>(R.id.edtPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val txtLoginLink = findViewById<TextView>(R.id.txtLoginLink)

        btnRegister.setOnClickListener {
            val name = edtFullName.text.toString()
            val email = edtEmail.text.toString()
            val user = edtUsername.text.toString()
            val pass = edtPassword.text.toString()

            if (name.isNotEmpty() && email.isNotEmpty() && user.isNotEmpty() && pass.isNotEmpty()) {
                // Simulated registration logic
                Toast.makeText(this, "Registration Successful! Please login.", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

        txtLoginLink.setOnClickListener {
            finish()
        }
    }
}
