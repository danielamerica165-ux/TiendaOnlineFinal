package com.example.trabajou

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "TiendaDB", null, 1) {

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

        // Usuario demo
        val userValues = ContentValues()
        userValues.put("nombre", "Usuario Demo")
        userValues.put("email", "demo@test.com")
        userValues.put("password", "123456")
        db.insert("usuarios", null, userValues)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS usuarios")
        db.execSQL("DROP TABLE IF EXISTS productos")
        db.execSQL("DROP TABLE IF EXISTS carrito")
        onCreate(db)
    }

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
}

data class Product(val id: Int, val name: String, val price: Double)