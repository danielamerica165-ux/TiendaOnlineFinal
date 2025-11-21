package com.example.trabajou

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "TiendaDB", null, 2) { // Cambiado a versión 2

    override fun onCreate(db: SQLiteDatabase) {
        // Tabla usuarios
        db.execSQL("CREATE TABLE usuarios (id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT, email TEXT UNIQUE, password TEXT)")

        // Tabla productos
        db.execSQL("CREATE TABLE productos (id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT, precio REAL)")

        // Tabla carrito
        db.execSQL("CREATE TABLE carrito (id INTEGER PRIMARY KEY AUTOINCREMENT, product_id INTEGER, quantity INTEGER DEFAULT 1)")

        // Insertar productos
        val productos = listOf(
            "Smartphone Samsung" to 899.99,
            "Laptop HP" to 1299.99,
            "Tablet iPad" to 599.99,
            "Auriculares Sony" to 199.99,
            "Smartwatch" to 299.99,
            "Cámara DSLR" to 799.99
        )

        productos.forEach { (nombre, precio) ->
            val values = ContentValues()
            values.put("nombre", nombre)
            values.put("precio", precio)
            db.insert("productos", null, values)
        }

        // Usuario demo Y usuario test con permisos especiales
        val demoUser = ContentValues()
        demoUser.put("nombre", "Usuario Demo")
        demoUser.put("email", "demo@test.com")
        demoUser.put("password", "123456")
        db.insert("usuarios", null, demoUser)

        val testUser = ContentValues()
        testUser.put("nombre", "Admin Test")
        testUser.put("email", "test")  // Usuario especial para modificar usuarios
        testUser.put("password", "test123")
        db.insert("usuarios", null, testUser)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            // Migración para la versión 2 - mantener datos existentes
            db.execSQL("DROP TABLE IF EXISTS temp_usuarios")
            db.execSQL("CREATE TABLE temp_usuarios AS SELECT * FROM usuarios")
            db.execSQL("DROP TABLE IF EXISTS usuarios")
            db.execSQL("CREATE TABLE usuarios (id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT, email TEXT UNIQUE, password TEXT)")
            db.execSQL("INSERT INTO usuarios SELECT * FROM temp_usuarios")
            db.execSQL("DROP TABLE IF EXISTS temp_usuarios")

            // Insertar usuario test si no existe
            val cursor = db.rawQuery("SELECT * FROM usuarios WHERE email=?", arrayOf("test"))
            if (cursor.count == 0) {
                val testUser = ContentValues()
                testUser.put("nombre", "Admin Test")
                testUser.put("email", "test")
                testUser.put("password", "test123")
                db.insert("usuarios", null, testUser)
            }
            cursor.close()
        }
    }

    // ========== FUNCIONES EXISTENTES (MANTENIDAS) ==========

    // Usuarios
    fun checkUser(email: String, password: String): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM usuarios WHERE email=? AND password=?", arrayOf(email, password))
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun addUser(name: String, email: String, password: String): Boolean {
        val db = writableDatabase
        val values = ContentValues()
        values.put("nombre", name)
        values.put("email", email)
        values.put("password", password)
        return db.insert("usuarios", null, values) != -1L
    }

    fun getAllUsers(): List<String> {
        val userList = mutableListOf<String>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM usuarios", null)

        while (cursor.moveToNext()) {
            val id = cursor.getInt(0)
            val nombre = cursor.getString(1)
            val email = cursor.getString(2)
            userList.add("ID: $id - $nombre ($email)")
        }
        cursor.close()
        return userList
    }

    // Productos
    fun getProducts(): List<Product> {
        val products = mutableListOf<Product>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM productos", null)

        while (cursor.moveToNext()) {
            val product = Product(
                cursor.getInt(0),
                cursor.getString(1),
                cursor.getDouble(2)
            )
            products.add(product)
        }
        cursor.close()
        return products
    }

    // Carrito
    fun addToCart(productId: Int): Boolean {
        val db = writableDatabase
        val values = ContentValues()
        values.put("product_id", productId)
        values.put("quantity", 1)
        return db.insert("carrito", null, values) != -1L
    }

    fun getCartItems(): List<Product> {
        val cartItems = mutableListOf<Product>()
        val db = readableDatabase
        val cursor = db.rawQuery("""
            SELECT p.* FROM productos p 
            INNER JOIN carrito c ON p.id = c.product_id
        """, null)

        while (cursor.moveToNext()) {
            val product = Product(
                cursor.getInt(0),
                cursor.getString(1),
                cursor.getDouble(2)
            )
            cartItems.add(product)
        }
        cursor.close()
        return cartItems
    }

    fun clearCart(): Boolean {
        val db = writableDatabase
        return db.delete("carrito", null, null) > 0
    }

    // ========== NUEVAS FUNCIONES CRUD CON PERMISOS ==========

    // Función para verificar si el usuario actual puede modificar usuarios
    fun canModifyUsers(currentUserEmail: String): Boolean {
        return currentUserEmail == "test"  // Solo el usuario "test" puede modificar usuarios
    }

    // CRUD para productos (todos los usuarios pueden hacerlo)
    fun addProduct(nombre: String, precio: Double): Boolean {
        val db = writableDatabase
        val values = ContentValues()
        values.put("nombre", nombre)
        values.put("precio", precio)
        return db.insert("productos", null, values) != -1L
    }

    fun updateProduct(id: Int, nombre: String, precio: Double): Boolean {
        val db = writableDatabase
        val values = ContentValues()
        values.put("nombre", nombre)
        values.put("precio", precio)
        return db.update("productos", values, "id=?", arrayOf(id.toString())) > 0
    }

    fun deleteProduct(id: Int): Boolean {
        val db = writableDatabase
        return db.delete("productos", "id=?", arrayOf(id.toString())) > 0
    }

    // CRUD para usuarios (solo usuario "test" puede hacerlo)
    fun updateUser(id: Int, nombre: String, email: String): Boolean {
        val db = writableDatabase
        val values = ContentValues()
        values.put("nombre", nombre)
        values.put("email", email)
        return db.update("usuarios", values, "id=?", arrayOf(id.toString())) > 0
    }

    fun deleteUser(id: Int): Boolean {
        val db = writableDatabase
        // No permitir eliminar al usuario "test"
        val cursor = db.rawQuery("SELECT email FROM usuarios WHERE id=?", arrayOf(id.toString()))
        var canDelete = false
        if (cursor.moveToFirst()) {
            val email = cursor.getString(0)
            canDelete = email != "test"
        }
        cursor.close()

        return if (canDelete) {
            db.delete("usuarios", "id=?", arrayOf(id.toString())) > 0
        } else {
            false
        }
    }

    // Obtener usuario por ID para edición
    fun getUserById(id: Int): User? {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM usuarios WHERE id=?", arrayOf(id.toString()))
        return if (cursor.moveToFirst()) {
            val user = User(
                cursor.getInt(0),
                cursor.getString(1),
                cursor.getString(2),
                cursor.getString(3)
            )
            cursor.close()
            user
        } else {
            cursor.close()
            null
        }
    }

    // Obtener producto por ID para edición
    fun getProductById(id: Int): Product? {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM productos WHERE id=?", arrayOf(id.toString()))
        return if (cursor.moveToFirst()) {
            val product = Product(
                cursor.getInt(0),
                cursor.getString(1),
                cursor.getDouble(2)
            )
            cursor.close()
            product
        } else {
            cursor.close()
            null
        }
    }
}

data class Product(val id: Int, val name: String, val price: Double)
data class User(val id: Int, val name: String, val email: String, val password: String)