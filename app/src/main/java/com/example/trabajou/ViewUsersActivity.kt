package com.example.trabajou

import android.content.Intent
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import android.view.ViewGroup
import android.widget.EditText

class ViewUsersActivity : AppCompatActivity() {

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var db: DatabaseHelper
    private lateinit var userList: LinearLayout
    private lateinit var btnBack: Button
    private var currentUserEmail = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_users)

        // Inicializar componentes
        initViews()
        sharedPreferences = getSharedPreferences("user_session", MODE_PRIVATE)
        db = DatabaseHelper(this)

        // Obtener usuario actual
        currentUserEmail = intent.getStringExtra("USER_EMAIL") ?:
                LoginActivity.getCurrentUserEmail(sharedPreferences)

        // Verificar permisos
        if (!LoginActivity.canUserModifyUsers(sharedPreferences)) {
            Toast.makeText(this, "No tiene permisos para modificar usuarios", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        loadUsers()
        setupClickListeners()
    }

    private fun initViews() {
        userList = findViewById(R.id.userList)
        btnBack = findViewById(R.id.btnBack)
    }

    private fun loadUsers() {
        userList.removeAllViews() // Limpiar lista antes de cargar

        val users = db.getAllUsers()

        if (users.isEmpty()) {
            val emptyText = TextView(this).apply {
                text = "No hay usuarios registrados"
                textSize = 16f
                setPadding(20, 20, 20, 20)
            }
            userList.addView(emptyText)
        } else {
            users.forEach { userString ->
                // Extraer información del usuario del string
                val userInfo = parseUserInfo(userString)

                // Contenedor para cada usuario
                val userContainer = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(30, 15, 30, 15)
                    setBackgroundResource(android.R.drawable.edit_text)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        setMargins(0, 0, 0, 10)
                    }
                }

                // Vista del usuario
                val userView = TextView(this).apply {
                    text = userString
                    textSize = 16f
                    setPadding(0, 0, 0, 10)
                }

                // Contenedor para botones
                val buttonContainer = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                }

                // Botón Editar
                val editButton = Button(this).apply {
                    text = "Editar"
                    layoutParams = LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                    ).apply {
                        setMargins(0, 0, 10, 0)
                    }
                    setOnClickListener {
                        userInfo?.let { user ->
                            showEditUserDialog(user.id, user.name, user.email)
                        }
                    }
                }

                // Botón Eliminar
                val deleteButton = Button(this).apply {
                    text = "Eliminar"
                    layoutParams = LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                    )
                    setOnClickListener {
                        userInfo?.let { user ->
                            showDeleteUserDialog(user.id, user.name)
                        }
                    }

                    // Deshabilitar botón eliminar para el usuario actual "test"
                    if (userInfo?.email == "test") {
                        isEnabled = false
                        text = "No eliminable"
                    }
                }

                buttonContainer.addView(editButton)
                buttonContainer.addView(deleteButton)
                userContainer.addView(userView)
                userContainer.addView(buttonContainer)
                userList.addView(userContainer)
            }
        }
    }

    private fun parseUserInfo(userString: String): UserInfo? {
        try {
            // Formato esperado: "ID: 1 - Nombre Usuario (email@ejemplo.com)"
            val idMatch = Regex("ID: (\\d+)").find(userString)
            val nameMatch = Regex("- (.+) \\(").find(userString)
            val emailMatch = Regex("\\(([^)]+)\\)").find(userString)

            if (idMatch != null && nameMatch != null && emailMatch != null) {
                val id = idMatch.groupValues[1].toInt()
                val name = nameMatch.groupValues[1].trim()
                val email = emailMatch.groupValues[1].trim()
                return UserInfo(id, name, email)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun showEditUserDialog(userId: Int, currentName: String, currentEmail: String) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_user, null)
        val etUserName = dialogView.findViewById<EditText>(R.id.etUserName)
        val etUserEmail = dialogView.findViewById<EditText>(R.id.etUserEmail)

        etUserName.setText(currentName)
        etUserEmail.setText(currentEmail)

        AlertDialog.Builder(this)
            .setTitle("Editar Usuario")
            .setView(dialogView)
            .setPositiveButton("Guardar") { dialog, which ->
                val name = etUserName.text.toString().trim()
                val email = etUserEmail.text.toString().trim()

                if (name.isEmpty() || email.isEmpty()) {
                    Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                // Verificar que no se esté editando el email del usuario "test"
                if (currentEmail == "test" && email != "test") {
                    Toast.makeText(this, "No puede modificar el email del usuario admin", Toast.LENGTH_LONG).show()
                    return@setPositiveButton
                }

                if (db.updateUser(userId, name, email)) {
                    Toast.makeText(this, "Usuario actualizado", Toast.LENGTH_SHORT).show()
                    loadUsers() // Recargar lista
                } else {
                    Toast.makeText(this, "Error al actualizar usuario", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showDeleteUserDialog(userId: Int, userName: String) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Usuario")
            .setMessage("¿Está seguro de eliminar al usuario $userName?\nEsta acción no se puede deshacer.")
            .setPositiveButton("Eliminar") { dialog, which ->
                if (db.deleteUser(userId)) {
                    Toast.makeText(this, "Usuario eliminado", Toast.LENGTH_SHORT).show()
                    loadUsers() // Recargar lista
                } else {
                    Toast.makeText(this, "Error al eliminar usuario. No se puede eliminar el usuario admin.", Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    // Clase interna para manejar la información del usuario
    data class UserInfo(val id: Int, val name: String, val email: String)
}