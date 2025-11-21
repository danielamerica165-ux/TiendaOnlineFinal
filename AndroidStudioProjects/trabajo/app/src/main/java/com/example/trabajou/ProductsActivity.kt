package com.example.trabajou

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class ProductsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_products)

        val btnCart = findViewById<Button>(R.id.btnCart)
        val btnLogout = findViewById<Button>(R.id.btnLogout)
        val productList = findViewById<LinearLayout>(R.id.productList)

        val db = DatabaseHelper(this)
        val products = db.getProducts()

        products.forEach { product ->
            val productView = TextView(this).apply {
                text = "${product.name} - $${product.price}"
                setPadding(30, 20, 30, 20)
                textSize = 16f
                setBackgroundResource(android.R.drawable.edit_text)
            }

            val addButton = Button(this).apply {
                text = "Agregar al carrito"
                setOnClickListener {
                    if (db.addToCart(product.id)) {
                        Toast.makeText(this@ProductsActivity, "${product.name} agregado al carrito", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            productList.addView(productView)
            productList.addView(addButton)
        }

        btnCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        btnLogout.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}