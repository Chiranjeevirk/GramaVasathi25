package com.example.gramavasathi

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ExperienceListActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_experience_list)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        val rvExperiences = findViewById<RecyclerView>(R.id.rvExperiences)
        rvExperiences.layoutManager = GridLayoutManager(this, 2)

        val experiences = listOf(
            Experience("Animal Feeding", "Get hands-on experience in feeding various farm animals.", R.drawable.animal_feeding),
            Experience("Dairy Processing", "Learn how milk is processed into various dairy products.", R.drawable.dairy_processing),
            Experience("Poultry Farming", "Explore the daily life and management of a poultry farm.", R.drawable.poultary_farming),
            Experience("Bullock Cart Ride", "Experience the traditional mode of village transport.", R.drawable.bullock_cart_ride),
            Experience("Village Games", "Engage in traditional games played in the heart of the village.", R.drawable.village_games),
            Experience("Folk Dance", "Witness and participate in vibrant local folk dance performances.", R.drawable.folk_dance),
            Experience("Food Tasting", "Relish the authentic flavors of traditional village cuisine.", R.drawable.traditional_food_tasting),
        )

        rvExperiences.adapter = ExperienceAdapter(experiences)
    }

    data class Experience(val title: String, val description: String, val imageResId: Int)

    class ExperienceAdapter(private val list: List<Experience>) :
        RecyclerView.Adapter<ExperienceAdapter.ExpViewHolder>() {

        class ExpViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val txtTitle: TextView = itemView.findViewById(R.id.txtExpTitle)
            val txtDesc: TextView = itemView.findViewById(R.id.txtExpDesc)
            val imgExp: ImageView = itemView.findViewById(R.id.imgExp)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_experience, parent, false)
            return ExpViewHolder(view)
        }

        override fun onBindViewHolder(holder: ExpViewHolder, position: Int) {
            val exp = list[position]
            holder.txtTitle.text = exp.title
            holder.txtDesc.text = exp.description
            holder.imgExp.setImageResource(exp.imageResId)
        }

        override fun getItemCount(): Int = list.size
    }
}