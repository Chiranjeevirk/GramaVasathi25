package com.example.gramavasathi

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class HostTrainingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_host_training)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        val cbSheets = findViewById<CheckBox>(R.id.cbSheets)
        val cbWater = findViewById<CheckBox>(R.id.cbWater)
        val cbToilet = findViewById<CheckBox>(R.id.cbToilet)
        val cbFood = findViewById<CheckBox>(R.id.cbFood)
        val btnCalculate = findViewById<Button>(R.id.btnCalculateScore)
        val txtResult = findViewById<TextView>(R.id.txtScoreResult)
        val txtFeedback = findViewById<TextView>(R.id.txtScoreFeedback)
        val btnStartTraining = findViewById<Button>(R.id.btnStartTraining)

        btnCalculate.setOnClickListener {
            var score = 0
            if (cbSheets.isChecked) score += 25
            if (cbWater.isChecked) score += 25
            if (cbToilet.isChecked) score += 25
            if (cbFood.isChecked) score += 25

            txtResult.text = getString(R.string.host_score, score)
            txtResult.visibility = View.VISIBLE

            val feedback = when {
                score == 100 -> getString(R.string.score_excellent)
                score >= 50 -> getString(R.string.score_good)
                else -> getString(R.string.score_low)
            }
            txtFeedback.text = feedback
            txtFeedback.visibility = View.VISIBLE
        }

        btnStartTraining.setOnClickListener {
            val intent = Intent(this, TrainingVideoActivity::class.java)
            startActivity(intent)
        }
    }
}