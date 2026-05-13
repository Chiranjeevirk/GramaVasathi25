package com.example.gramavasathi

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase
import java.util.Calendar

class FarmDetailActivity : AppCompatActivity() {

    private var selectedDate: String = ""
    private var farmName: String = ""
    private var farmPrice: Int = 0

    private val upiResultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK || (result.data != null && result.data?.getStringExtra("response") != null)) {
            val edtName = findViewById<EditText>(R.id.edtName)
            val userName = edtName.text.toString().trim()
            Toast.makeText(this, "Payment Successful! Confirming...", Toast.LENGTH_SHORT).show()
            confirmBooking(userName)
        } else {
            Toast.makeText(this, "Payment Cancelled or Failed", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_farm_detail)

        val txtName = findViewById<TextView>(R.id.txtFarmName)
        val txtLocation = findViewById<TextView>(R.id.txtLocation)
        val txtPrice = findViewById<TextView>(R.id.txtPriceDetail)
        val btnViewMap = findViewById<Button>(R.id.btnViewMap)
        val ratingBar = findViewById<RatingBar>(R.id.ratingBarDetail)
        val txtDesc = findViewById<TextView>(R.id.txtDescription)
        val imgMain = findViewById<ImageView>(R.id.imgMainFarm)
        val layoutGallery = findViewById<LinearLayout>(R.id.layoutGallery)
        val calendarView = findViewById<CalendarView>(R.id.calendarView)
        val edtName = findViewById<EditText>(R.id.edtName)
        val btnBook = findViewById<Button>(R.id.btnBook)
        val btnUPI = findViewById<Button>(R.id.btnUPI)
        val btnView = findViewById<Button>(R.id.btnView)

        val dbRef = FirebaseDatabase.getInstance().getReference("Bookings")

        // Set default date to today
        val cal = Calendar.getInstance()
        selectedDate = "${cal.get(Calendar.DAY_OF_MONTH)}/${cal.get(Calendar.MONTH) + 1}/${cal.get(Calendar.YEAR)}"

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            selectedDate = "$dayOfMonth/${month + 1}/$year"
        }

        btnView.setOnClickListener {
            startActivity(Intent(this, BookingListActivity::class.java))
        }

        // Get data from Intent
        farmName = intent.getStringExtra("farmName") ?: "Farm Name"
        val farmDesc = intent.getStringExtra("farmDesc")
        val farmLoc = intent.getStringExtra("farmLocation") ?: "Location"
        val farmImg = intent.getStringExtra("farmImage")
        val farmRating = intent.getFloatExtra("farmRating", 0.0f)
        farmPrice = intent.getIntExtra("farmPrice", 0)
        val farmGallery = intent.getStringExtra("farmGallery")

        txtName.text = farmName
        txtDesc.text = farmDesc ?: "Farm Description"
        txtLocation.text = farmLoc
        txtPrice.text = "₹$farmPrice"
        ratingBar.rating = farmRating

        // Dynamic Gallery
        if (farmGallery != null && farmGallery.isNotEmpty()) {
            layoutGallery.removeAllViews()
            val images = farmGallery.split(",")
            for (imgName in images) {
                val resId = resources.getIdentifier(imgName.trim(), "drawable", packageName)
                if (resId != 0) {
                    val imageView = ImageView(this)
                    val params = LinearLayout.LayoutParams(
                        (280 * resources.displayMetrics.density).toInt(),
                        LinearLayout.LayoutParams.MATCH_PARENT
                    )
                    params.setMargins(0, 0, (8 * resources.displayMetrics.density).toInt(), 0)
                    imageView.layoutParams = params
                    imageView.scaleType = ImageView.ScaleType.CENTER_CROP
                    imageView.setImageResource(resId)
                    layoutGallery.addView(imageView)
                }
            }
        }

        // Map logic
        btnViewMap.setOnClickListener {
            val gmmIntentUri = Uri.parse("geo:0,0?q=${Uri.encode(farmLoc)}")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")
            startActivity(mapIntent)
        }

        // Main Image logic
        if (farmImg != null) {
            val resId = resources.getIdentifier(farmImg, "drawable", packageName)
            if (resId != 0) {
                imgMain.setImageResource(resId)
            }
        }

        // UPI Payment Logic
        btnUPI.setOnClickListener {
            val userName = edtName.text.toString().trim()
            if (userName.isEmpty()) {
                Toast.makeText(this, "Please enter your name first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val upiId = "gramavasathi@upi" 
            val note = "Booking for $farmName"
            val amount = farmPrice.toString()
            
            val uri = Uri.parse("upi://pay").buildUpon()
                .appendQueryParameter("pa", upiId)
                .appendQueryParameter("pn", "GramaVasathi")
                .appendQueryParameter("tn", note)
                .appendQueryParameter("am", amount)
                .appendQueryParameter("cu", "INR")
                .build()

            val upiIntent = Intent(Intent.ACTION_VIEW)
            upiIntent.data = uri

            val chooser = Intent.createChooser(upiIntent, "Pay with...")
            if (null != chooser.resolveActivity(packageManager)) {
                upiResultLauncher.launch(chooser)
            } else {
                Toast.makeText(this, "No UPI app found, please install one", Toast.LENGTH_SHORT).show()
            }
        }

        // Pay Later Logic
        btnBook.setOnClickListener {
            val userName = edtName.text.toString().trim()
            if (userName.isEmpty()) {
                Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            confirmBooking(userName)
        }
    }

    private fun confirmBooking(userName: String) {
        val dbRef = FirebaseDatabase.getInstance().getReference("Bookings")
        val bookingId = dbRef.push().key
        if (bookingId != null) {
            val booking = Booking(bookingId, userName, selectedDate, farmName)
            dbRef.child(bookingId).setValue(booking)
                .addOnSuccessListener {
                    Toast.makeText(this, "Booking Confirmed! ✅", Toast.LENGTH_LONG).show()
                    findViewById<EditText>(R.id.edtName).text.clear()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}