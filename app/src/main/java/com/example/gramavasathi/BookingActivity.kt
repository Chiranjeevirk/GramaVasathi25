package com.example.gramavasathi

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.*

class BookingActivity : AppCompatActivity() {

    private lateinit var textView: TextView
    private lateinit var dbRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking)

        // 🔹 Connect XML TextView
        textView = findViewById(R.id.txtBookings)

        // 🔹 Firebase reference → Bookings node
        dbRef = FirebaseDatabase.getInstance().getReference("Bookings")

        // 🔥 Fetch data from Firebase
        loadBookings()
    }

    private fun loadBookings() {

        dbRef.addValueEventListener(object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                if (!snapshot.exists()) {
                    textView.text = "No bookings found"
                    return
                }

                val result = StringBuilder()

                for (bookingSnap in snapshot.children) {

                    val name = bookingSnap.child("name").value?.toString() ?: "No Name"
                    val date = bookingSnap.child("date").value?.toString() ?: "No Date"
                    val farm = bookingSnap.child("farmName").value?.toString() ?: "No Farm Details"

                    result.append("🌾 Farm: $farm\n")
                    result.append("👤 Name: $name\n")
                    result.append("📅 Date: $date\n")
                    result.append("----------------------\n\n")
                }

                textView.text = result.toString()
            }

            override fun onCancelled(error: DatabaseError) {
                textView.text = "Error: ${error.message}"
            }
        })
    }
}