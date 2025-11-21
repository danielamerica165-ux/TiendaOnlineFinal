package com.example.trabajou

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class ViewUsersActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_users)

        val userList = findViewById<LinearLayout>(R.id.userList)
        val btnBack = findViewById<Button>(R.id.btnBack)

        val db = DatabaseHelper(this)
        val users = db.getAllUsers()

        if (users.isEmpty()) {
            val emptyText = TextView(this).apply {
                text = "No hay usuarios registrados"
                textSize = 16f
                setPadding(20, 20, 20, 20)
            }
            userList.addView(emptyText)
        } else {
            users.forEach { user ->
                val userView = TextView(this).apply {
                    text = user
                    textSize = 16f
                    setPadding(30, 15, 30, 15)
                    setBackgroundResource(android.R.drawable.edit_text)
                }
                userList.addView(userView)
            }
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}