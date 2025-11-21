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
import android.widget.EditText

class ProductsActivity : AppCompatActivity() {

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var db: DatabaseHelper
    private lateinit var productList: LinearLayout
    private lateinit var btnCart: Button
    private lateinit var btnLogout: Button
    private lateinit var btnAddProduct: Button
    private lateinit var btnViewUsers: Button
    private lateinit var adminButtonsLayout: LinearLayout
    private var currentUserEmail = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_products)

        // Inicializar componentes
        initViews()
        sharedPreferences = getSharedPreferences("user_session", MODE_PRIVATE)
        db = DatabaseHelper(this)

        // Obtener usuario actual
        currentUserEmail = intent.getStringExtra("USER_EMAIL") ?:
                LoginActivity.getCurrentUserEmail(sharedPreferences)

        // Configurar interfaz según permisos
        setupUI()

        // Cargar productos
        loadProducts()

        setupClickListeners()
    }

    private fun initViews() {
        btnCart = findViewById(R.id.btnCart)
        btnLogout = findViewById(R.id.btnLogout)
        productList = findViewById(R.id.productList)
        btnAddProduct = findViewById(R.id.btnAddProduct)
        btnViewUsers = findViewById(R.id.btnViewUsers)
        adminButtonsLayout = findViewById(R.id.adminButtonsLayout)
    }

    private fun setupUI() {
        // Mostrar botones según permisos
        val canModifyUsers = LoginActivity.canUserModifyUsers(sharedPreferences)

        if (canModifyUsers) {
            adminButtonsLayout.visibility = LinearLayout.VISIBLE
        } else {
            adminButtonsLayout.visibility = LinearLayout.GONE
        }
    }

    private fun loadProducts() {
        productList.removeAllViews() // Limpiar lista antes de cargar

        val products = db.getProducts()

        if (products.isEmpty()) {
            val emptyView = TextView(this).apply {
                text = "No hay productos disponibles"
                setPadding(30, 20, 30, 20)
                textSize = 16f
            }
            productList.addView(emptyView)
        } else {
            products.forEach { product ->
                // Contenedor para cada producto
                val productContainer = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(30, 20, 30, 20)
                    setBackgroundResource(android.R.drawable.edit_text)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        setMargins(0, 0, 0, 20)
                    }
                }

                // Vista del producto
                val productView = TextView(this).apply {
                    text = "${product.name} - $${String.format("%.2f", product.price)}"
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

                // Botón Agregar al Carrito (todos los usuarios)
                val addButton = Button(this).apply {
                    text = "Agregar al Carrito"
                    layoutParams = LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                    ).apply {
                        setMargins(0, 0, 10, 0)
                    }
                    setOnClickListener {
                        if (db.addToCart(product.id)) {
                            Toast.makeText(this@ProductsActivity,
                                "${product.name} agregado al carrito",
                                Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@ProductsActivity,
                                "Error al agregar al carrito",
                                Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                // Botones de CRUD (solo para usuario con permisos)
                val canModifyUsers = LoginActivity.canUserModifyUsers(sharedPreferences)
                if (canModifyUsers) {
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
                            showEditProductDialog(product)
                        }
                    }

                    val deleteButton = Button(this).apply {
                        text = "Eliminar"
                        layoutParams = LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            1f
                        )
                        setOnClickListener {
                            showDeleteProductDialog(product)
                        }
                    }

                    buttonContainer.addView(editButton)
                    buttonContainer.addView(deleteButton)
                } else {
                    addButton.layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                }

                buttonContainer.addView(addButton)
                productContainer.addView(productView)
                productContainer.addView(buttonContainer)
                productList.addView(productContainer)
            }
        }
    }

    private fun setupClickListeners() {
        btnCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        btnLogout.setOnClickListener {
            // Limpiar sesión
            val editor = sharedPreferences.edit()
            editor.clear()
            editor.apply()

            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        btnAddProduct.setOnClickListener {
            showAddProductDialog()
        }

        btnViewUsers.setOnClickListener {
            val intent = Intent(this, ViewUsersActivity::class.java)
            intent.putExtra("USER_EMAIL", currentUserEmail)
            startActivity(intent)
        }
    }

    private fun showAddProductDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_product, null)
        val etProductName = dialogView.findViewById<EditText>(R.id.etProductName)
        val etProductPrice = dialogView.findViewById<EditText>(R.id.etProductPrice)

        AlertDialog.Builder(this)
            .setTitle("Agregar Producto")
            .setView(dialogView)
            .setPositiveButton("Agregar") { dialog, which ->
                val name = etProductName.text.toString().trim()
                val priceText = etProductPrice.text.toString().trim()

                if (name.isEmpty() || priceText.isEmpty()) {
                    Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                try {
                    val price = priceText.toDouble()
                    if (price <= 0) {
                        Toast.makeText(this, "El precio debe ser mayor a 0", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }

                    if (db.addProduct(name, price)) {
                        Toast.makeText(this, "Producto agregado", Toast.LENGTH_SHORT).show()
                        loadProducts() // Recargar lista
                    } else {
                        Toast.makeText(this, "Error al agregar producto", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: NumberFormatException) {
                    Toast.makeText(this, "Precio inválido", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showEditProductDialog(product: Product) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_product, null)
        val etProductName = dialogView.findViewById<EditText>(R.id.etProductName)
        val etProductPrice = dialogView.findViewById<EditText>(R.id.etProductPrice)

        etProductName.setText(product.name)
        etProductPrice.setText(product.price.toString())

        AlertDialog.Builder(this)
            .setTitle("Editar Producto")
            .setView(dialogView)
            .setPositiveButton("Guardar") { dialog, which ->
                val name = etProductName.text.toString().trim()
                val priceText = etProductPrice.text.toString().trim()

                if (name.isEmpty() || priceText.isEmpty()) {
                    Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                try {
                    val price = priceText.toDouble()
                    if (price <= 0) {
                        Toast.makeText(this, "El precio debe ser mayor a 0", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }

                    if (db.updateProduct(product.id, name, price)) {
                        Toast.makeText(this, "Producto actualizado", Toast.LENGTH_SHORT).show()
                        loadProducts() // Recargar lista
                    } else {
                        Toast.makeText(this, "Error al actualizar producto", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: NumberFormatException) {
                    Toast.makeText(this, "Precio inválido", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showDeleteProductDialog(product: Product) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Producto")
            .setMessage("¿Está seguro de eliminar '${product.name}'?\nEsta acción no se puede deshacer.")
            .setPositiveButton("Eliminar") { dialog, which ->
                if (db.deleteProduct(product.id)) {
                    Toast.makeText(this, "Producto eliminado", Toast.LENGTH_SHORT).show()
                    loadProducts() // Recargar lista
                } else {
                    Toast.makeText(this, "Error al eliminar producto", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        // Recargar productos si volvemos de otra actividad
        loadProducts()
    }
}