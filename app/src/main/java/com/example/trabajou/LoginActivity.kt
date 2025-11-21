package com.example.trabajou

import android.content.Intent
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast

class LoginActivity : AppCompatActivity() {

    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvRegister = findViewById<TextView>(R.id.tvRegister)

        sharedPreferences = getSharedPreferences("user_session", MODE_PRIVATE)

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show()
            } else {
                val db = DatabaseHelper(this)
                if (db.checkUser(email, password)) {
                    // Guardar sesión del usuario
                    saveUserSession(email)

                    Toast.makeText(this, "Login exitoso", Toast.LENGTH_SHORT).show()

                    // Pasar el email a la siguiente actividad
                    val intent = Intent(this, ProductsActivity::class.java)
                    intent.putExtra("USER_EMAIL", email)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show()
                }
            }
        }

        tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun saveUserSession(email: String) {
        val editor = sharedPreferences.edit()
        editor.putString("user_email", email)
        editor.putBoolean("is_logged_in", true)
        editor.apply()
    }

    companion object {
        fun getCurrentUserEmail(sharedPreferences: SharedPreferences): String {
            return sharedPreferences.getString("user_email", "") ?: ""
        }

        fun isUserLoggedIn(sharedPreferences: SharedPreferences): Boolean {
            return sharedPreferences.getBoolean("is_logged_in", false)
        }

        fun canUserModifyUsers(sharedPreferences: SharedPreferences): Boolean {
            val email = getCurrentUserEmail(sharedPreferences)
            return email == "test"
        }
    }
}