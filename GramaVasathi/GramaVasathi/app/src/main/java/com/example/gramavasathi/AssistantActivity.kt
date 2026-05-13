package com.example.gramavasathi

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class AssistantActivity : AppCompatActivity() {

    private val messages = mutableListOf<ChatMessage>()
    private lateinit var adapter: ChatAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assistant)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        val rvChat = findViewById<RecyclerView>(R.id.rvChat)
        val edtMessage = findViewById<EditText>(R.id.edtMessage)
        val btnSend = findViewById<ImageButton>(R.id.btnSend)

        adapter = ChatAdapter(messages)
        rvChat.layoutManager = LinearLayoutManager(this)
        rvChat.adapter = adapter

        // Welcome message
        addMessage("Hello! I am your Grama AI. How can I help you explore rural life today?", false)

        btnSend.setOnClickListener {
            val text = edtMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                addMessage(text, true)
                edtMessage.text.clear()
                getAIResponse(text)
                rvChat.scrollToPosition(messages.size - 1)
            }
        }
    }

    private fun addMessage(text: String, isUser: Boolean) {
        messages.add(ChatMessage(text, isUser))
        adapter.notifyItemInserted(messages.size - 1)
    }

    private fun getAIResponse(userText: String) {
        val text = userText.lowercase()
        val response = when {
            text.contains("book") || text.contains("stay") || text.contains("reserve") -> 
                "To book a homestay, go to the 'View Farm Stays' section, select your favorite farm, choose a date on the calendar, and click 'Book Now'!"
            
            text.contains("farm") || text.contains("list") -> 
                "We have verified farm stays in Hassan, Karnataka (Belur, Sakleshpur). You can view them all by clicking 'View Farm Stays' on the dashboard."
            
            text.contains("price") || text.contains("cost") || text.contains("cheap") || text.contains("expensive") -> 
                "Our stays range from ₹950 to ₹2200 per night. You can use the price filters in the farm list to find something that fits your budget."
            
            text.contains("experience") || text.contains("activity") || text.contains("do") -> 
                "You can enjoy Animal Feeding, Coffee Picking, Village Games, and more! Check out the 'Farm Experiences' section for the full list."
            
            text.contains("culture") || text.contains("greet") || text.contains("wear") || text.contains("tradition") -> 
                "Our Cultural Guide has great tips! For example, always greet locals with 'Namaskara' and wear modest clothing to respect traditions."
            
            text.contains("location") || text.contains("where") || text.contains("hassan") || text.contains("karnataka") -> 
                "Most of our homestays are located in the Hassan district of Karnataka, including beautiful spots in Belur, Sakleshpur, and Gorur."
            
            text == "yes" || text == "ok" || text == "sure" -> 
                "Great! Is there anything else you'd like to know? I can help with booking info, prices, or cultural tips."
            
            text.contains("hello") || text.contains("hi") || text.contains("hey") -> 
                "Namaskara! I'm here to help you plan your perfect rural getaway. What's on your mind?"
            
            else -> "I'm still learning! You can ask me about 'how to book', 'prices', 'farm locations', or 'cultural tips'. What would you like to know more about?"
        }
        
        // Simulate delay
        findViewById<View>(android.R.id.content).postDelayed({
            addMessage(response, false)
            findViewById<RecyclerView>(R.id.rvChat).scrollToPosition(messages.size - 1)
        }, 800)
    }

    data class ChatMessage(val text: String, val isUser: Boolean)

    class ChatAdapter(private val list: List<ChatMessage>) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        override fun getItemViewType(position: Int): Int = if (list[position].isUser) 1 else 0

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val layout = if (viewType == 1) R.layout.item_chat_user else R.layout.item_chat_ai
            val view = LayoutInflater.from(parent.context).inflate(layout, parent, false)
            return object : RecyclerView.ViewHolder(view) {}
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            val msg = list[position]
            holder.itemView.findViewById<TextView>(R.id.txtChat).text = msg.text
        }

        override fun getItemCount(): Int = list.size
    }
}