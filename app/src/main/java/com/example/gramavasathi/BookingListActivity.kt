package com.example.gramavasathi

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.firebase.database.*

class BookingListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: BookingAdapter
    private lateinit var bookingList: ArrayList<Booking>
    private lateinit var dbRef: DatabaseReference
    private lateinit var txtEmpty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking_list)

        // 🔝 Toolbar setup
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        // Views
        recyclerView = findViewById(R.id.recyclerView)
        txtEmpty = findViewById(R.id.txtEmpty)

        recyclerView.layoutManager = LinearLayoutManager(this)
        bookingList = ArrayList()
        adapter = BookingAdapter(bookingList)
        recyclerView.adapter = adapter

        // 🔥 Firebase Reference
        dbRef = FirebaseDatabase.getInstance().getReference("Bookings")

        // 🔄 Fetch Data
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                bookingList.clear()

                if (!snapshot.exists()) {
                    txtEmpty.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                    return
                }

                for (snap in snapshot.children) {
                    val booking = snap.getValue(Booking::class.java)
                    if (booking != null) {
                        booking.id = snap.key.toString()
                        bookingList.add(booking)
                    }
                }

                adapter.notifyDataSetChanged()

                txtEmpty.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
            }

            override fun onCancelled(error: DatabaseError) {
                txtEmpty.text = "Failed to load data"
                txtEmpty.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
            }
        })
    }
}