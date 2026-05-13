package com.example.gramavasathi

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import com.google.android.material.chip.ChipGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class FarmListActivity : AppCompatActivity() {

    private lateinit var dbRef: DatabaseReference
    private lateinit var adapter: FarmAdapter
    private var farmList = mutableListOf<Farm>()
    private var filteredList = mutableListOf<Farm>()
    private var currentSearchQuery: String = ""
    private var selectedPriceRange: String = "All"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_farm_list)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        val rvFarms = findViewById<RecyclerView>(R.id.rvFarms)
        val searchView = findViewById<SearchView>(R.id.searchView)
        val chipGroup = findViewById<ChipGroup>(R.id.chipGroupPrice)

        rvFarms.layoutManager = LinearLayoutManager(this)
        adapter = FarmAdapter(filteredList)
        rvFarms.adapter = adapter

        dbRef = FirebaseDatabase.getInstance().getReference("Farms")
        
        loadFarms()

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                currentSearchQuery = newText ?: ""
                applyFilters()
                return true
            }
        })

        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: R.id.chipAll
            selectedPriceRange = when (checkedId) {
                R.id.chipLow -> "Low"
                R.id.chipMid -> "Mid"
                R.id.chipHigh -> "High"
                else -> "All"
            }
            applyFilters()
        }
    }

    private fun applyFilters() {
        val q = currentSearchQuery.lowercase()
        filteredList.clear()
        
        for (farm in farmList) {
            val matchesSearch = q.isEmpty() || 
                    farm.name.lowercase().contains(q) || 
                    farm.activities.lowercase().contains(q) ||
                    farm.city.lowercase().contains(q)
            
            val matchesPrice = when (selectedPriceRange) {
                "Low" -> farm.price < 1000
                "Mid" -> farm.price in 1000..1500
                "High" -> farm.price > 1500
                else -> true
            }

            if (matchesSearch && matchesPrice) {
                filteredList.add(farm)
            }
        }
        adapter.notifyDataSetChanged()
    }

    private fun loadFarms() {
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                farmList.clear()
                var needsSeeding = !snapshot.exists()
                
                if (snapshot.exists()) {
                    for (farmSnap in snapshot.children) {
                        val farm = farmSnap.getValue(Farm::class.java)
                        if (farm != null) {
                            farmList.add(farm)
                            // Force update if river gallery or halli gallery is missing or outdated
                            if (farm.id == "f5" && !farm.gallery.contains("river3")) needsSeeding = true
                            if (farm.id == "f1" && !farm.gallery.contains("halli1")) needsSeeding = true
                            if (farm.id == "f4" && !farm.gallery.contains("coffe1")) needsSeeding = true
                        }
                    }
                    if (snapshot.childrenCount < 5) needsSeeding = true
                }

                if (needsSeeding) {
                    seedData()
                } else {
                    applyFilters()
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun seedData() {
        val initialFarms = listOf(
            Farm("f1", "Halli Mane Farm", "Traditional village experience", "Animal Feeding, Village Games", "hallimane", "Karnataka", "Hassan", "Belur", 4.8f, 950, "halli1,halli2,halli3"),
            Farm("f2", "Green Valley Stay", "Eco-friendly organic stay in the hills", "Dairy Processing, Poultry Farming", "green_valle_stay", "Karnataka", "Hassan", "Sakleshpur", 4.5f, 1400, "green_valle_stay,green1,green2"),
            Farm("f3", "Sunrise Agro Stay", "Watch the sunrise over lush green fields", "Bullock Cart Ride, Folk Dance, Food Tasting", "sunrise_agro_stay", "Karnataka", "Hassan", "Hassan City", 4.2f, 1800, "sunrise_agro_stay,agro1,agro2"),
            Farm("f4", "Coffee Estate Homestay", "Live amidst the aroma of fresh coffee beans and lush greenery.", "Coffee Picking, Nature Walk", "farm2", "Karnataka", "Hassan", "Sakleshpur Border", 4.7f, 2200, "coffe1,coffee2,coffee3"),
            Farm("f5", "River Side Retreat", "Calm and peaceful stay near the Hemavathi river backwaters.", "Fishing, Village Games", "river1", "Karnataka", "Hassan", "Gorur", 4.6f, 1600, "river1,river2,river3")
        )
        for (f in initialFarms) {
            dbRef.child(f.id).setValue(f)
        }
    }

    data class Farm(
        val id: String = "",
        val name: String = "",
        val description: String = "",
        val activities: String = "",
        val image: String = "",
        val state: String = "",
        val district: String = "",
        val city: String = "",
        val rating: Float = 0.0f,
        val price: Int = 0,
        val gallery: String = ""
    )

    class FarmAdapter(private val list: List<Farm>) : RecyclerView.Adapter<FarmAdapter.FarmViewHolder>() {
        class FarmViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val name: TextView = itemView.findViewById(R.id.txtFarmName)
            val location: TextView = itemView.findViewById(R.id.txtLocation)
            val ratingBar: RatingBar = itemView.findViewById(R.id.ratingBar)
            val activities: TextView = itemView.findViewById(R.id.txtActivities)
            val price: TextView = itemView.findViewById(R.id.txtPrice)
            val desc: TextView = itemView.findViewById(R.id.txtFarmDesc)
            val img: ImageView = itemView.findViewById(R.id.imgFarm)
            val btn: Button = itemView.findViewById(R.id.btnDetails)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FarmViewHolder {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_farm, parent, false)
            return FarmViewHolder(v)
        }

        override fun onBindViewHolder(holder: FarmViewHolder, position: Int) {
            val farm = list[position]
            holder.name.text = farm.name
            holder.location.text = "${farm.city}, ${farm.district}, ${farm.state}"
            holder.ratingBar.rating = farm.rating
            holder.activities.text = "Activities: ${farm.activities}"
            holder.price.text = "₹${farm.price} / night"
            holder.desc.text = farm.description

            // Load image from resource name
            val resId = holder.itemView.context.resources.getIdentifier(farm.image, "drawable", holder.itemView.context.packageName)
            if (resId != 0) {
                holder.img.setImageResource(resId)
            }

            holder.btn.setOnClickListener {
                val intent = Intent(it.context, FarmDetailActivity::class.java)
                intent.putExtra("farmName", farm.name)
                intent.putExtra("farmDesc", farm.description)
                intent.putExtra("farmLocation", "${farm.city}, ${farm.district}, ${farm.state}")
                intent.putExtra("farmImage", farm.image)
                intent.putExtra("farmRating", farm.rating)
                intent.putExtra("farmPrice", farm.price)
                intent.putExtra("farmGallery", farm.gallery)
                it.context.startActivity(intent)
            }
        }
        override fun getItemCount(): Int = list.size
    }
}