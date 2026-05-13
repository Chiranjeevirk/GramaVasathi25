package com.example.gramavasathi

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Find views
        val cardFarms = findViewById<MaterialCardView>(R.id.cardFarms)
        val cardExperiences = findViewById<MaterialCardView>(R.id.cardExperiences)
        val cardCulture = findViewById<MaterialCardView>(R.id.cardCulture)
        val cardAI = findViewById<MaterialCardView>(R.id.cardAI)
        val cardQuickPay = findViewById<MaterialCardView>(R.id.cardQuickPay)
        
        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        val btnHost = findViewById<Button>(R.id.btnHost)
        val btnAdminViewBookings = findViewById<Button>(R.id.btnAdminViewBookings)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        val pref = getSharedPreferences("USER", MODE_PRIVATE)
        val isLoggedIn = pref.getBoolean("isLoggedIn", false)
        val isAdmin = pref.getBoolean("isAdmin", false)

        if (!isLoggedIn) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // Show Admin features if logged in as admin
        btnAdminViewBookings.visibility = if (isAdmin) android.view.View.VISIBLE else android.view.View.GONE
        btnLogout.visibility = android.view.View.VISIBLE

        // Click listeners
        cardFarms.setOnClickListener {
            startActivity(Intent(this, FarmListActivity::class.java))
        }

        cardExperiences.setOnClickListener {
            startActivity(Intent(this, ExperienceListActivity::class.java))
        }

        cardCulture.setOnClickListener {
            startActivity(Intent(this, CulturalGuideActivity::class.java))
        }

        cardAI.setOnClickListener {
            startActivity(Intent(this, AssistantActivity::class.java))
        }

        cardQuickPay.setOnClickListener {
            // Show QR in a dialog for easy scanning
            val dialog = android.app.AlertDialog.Builder(this).create()
            val img = android.widget.ImageView(this)
            img.setImageResource(R.drawable.whatsapp_image_2026_05_10_at_10_36_44_pm)
            img.scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
            img.setPadding(40, 40, 40, 40)
            dialog.setView(img)
            dialog.show()
        }

        btnHost.setOnClickListener {
            startActivity(Intent(this, HostTrainingActivity::class.java))
        }

        btnAdminViewBookings.setOnClickListener {
            startActivity(Intent(this, BookingListActivity::class.java))
        }

        btnLogout.setOnClickListener {
            pref.edit().clear().apply()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_logout) {
            val pref = getSharedPreferences("USER", MODE_PRIVATE)
            pref.edit().clear().apply()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
