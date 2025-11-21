package com.example.trabajou

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class CartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        val btnBack = findViewById<Button>(R.id.btnBack)
        val btnCheckout = findViewById<Button>(R.id.btnCheckout)
        val cartItems = findViewById<LinearLayout>(R.id.cartItems)
        val tvTotal = findViewById<TextView>(R.id.tvTotal)

        val db = DatabaseHelper(this)
        val items = db.getCartItems()
        var total = 0.0

        if (items.isEmpty()) {
            val emptyText = TextView(this).apply {
                text = "Carrito vacío"
                textSize = 16f
                setPadding(20, 20, 20, 20)
            }
            cartItems.addView(emptyText)
        } else {
            items.forEach { product ->
                val itemView = TextView(this).apply {
                    text = "${product.name} - $${product.price}"
                    setPadding(30, 15, 30, 15)
                    textSize = 16f
                    setBackgroundResource(android.R.drawable.edit_text)
                }
                cartItems.addView(itemView)
                total += product.price
            }
        }

        tvTotal.text = "Total: $${String.format("%.2f", total)}"

        btnBack.setOnClickListener {
            finish()
        }

        btnCheckout.setOnClickListener {
            if (items.isNotEmpty()) {
                db.clearCart()
                Toast.makeText(this, "¡Compra exitosa! Total: $${String.format("%.2f", total)}", Toast.LENGTH_LONG).show()
                startActivity(Intent(this, ProductsActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Carrito vacío", Toast.LENGTH_SHORT).show()
            }
        }
    }
}