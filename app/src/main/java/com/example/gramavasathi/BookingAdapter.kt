package com.example.gramavasathi

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.FirebaseDatabase

class BookingAdapter(
    private val list: ArrayList<Booking>
) : RecyclerView.Adapter<BookingAdapter.ViewHolder>() {

    // 🔥 Firebase reference
    private val dbRef = FirebaseDatabase.getInstance().getReference("Bookings")

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtFarmName: TextView = itemView.findViewById(R.id.txtFarmName)
        val txtName: TextView = itemView.findViewById(R.id.txtName)
        val txtDate: TextView = itemView.findViewById(R.id.txtDate)
        val btnEdit: Button = itemView.findViewById(R.id.btnEdit)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_booking, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val booking = list[position]

        // 🔹 Set data
        holder.txtFarmName.text = booking.farmName
        holder.txtName.text = "Guest: ${booking.name}"
        holder.txtDate.text = "Date: ${booking.date}"

        // =========================
        // 🔴 DELETE FUNCTION
        // =========================
        holder.btnDelete.setOnClickListener {

            AlertDialog.Builder(holder.itemView.context)
                .setTitle("Delete Booking")
                .setMessage("Are you sure you want to delete this booking?")
                .setPositiveButton("Yes") { _, _ ->

                    if (booking.id.isNotEmpty()) {
                        dbRef.child(booking.id).removeValue()
                            .addOnSuccessListener {
                                Toast.makeText(
                                    holder.itemView.context,
                                    "Deleted successfully",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            .addOnFailureListener {
                                Toast.makeText(
                                    holder.itemView.context,
                                    "Delete failed",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    }
                }
                .setNegativeButton("No", null)
                .show()
        }

        // =========================
        // ✏️ EDIT FUNCTION
        // =========================
        holder.btnEdit.setOnClickListener {

            val context = holder.itemView.context

            val dialogView = LayoutInflater.from(context)
                .inflate(R.layout.dialog_edit, null)

            val edtName = dialogView.findViewById<EditText>(R.id.edtName)
            val edtDate = dialogView.findViewById<EditText>(R.id.edtDate)
            val btnUpdate = dialogView.findViewById<Button>(R.id.btnUpdate)

            // 🔹 Pre-fill old data
            edtName.setText(booking.name)
            edtDate.setText(booking.date)

            val dialog = AlertDialog.Builder(context)
                .setView(dialogView)
                .create()

            btnUpdate.setOnClickListener {

                val newName = edtName.text.toString().trim()
                val newDate = edtDate.text.toString().trim()

                if (newName.isNotEmpty() && newDate.isNotEmpty()) {

                    val updateMap = HashMap<String, Any>()
                    updateMap["name"] = newName
                    updateMap["date"] = newDate

                    dbRef.child(booking.id).updateChildren(updateMap)
                        .addOnSuccessListener {
                            Toast.makeText(context, "Updated successfully", Toast.LENGTH_SHORT).show()
                            dialog.dismiss()
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Update failed", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    Toast.makeText(context, "Fields cannot be empty", Toast.LENGTH_SHORT).show()
                }
            }

            dialog.show()
        }
    }
}