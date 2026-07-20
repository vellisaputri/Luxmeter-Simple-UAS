package com.example.luxmetersimple

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "SmartPlantCareDB"
        private const val DATABASE_VERSION = 2 // Update versi untuk tabel baru

        // Tabel Riwayat Sensor
        private const val TABLE_HISTORY = "catatan_cahaya"
        private const val COLUMN_ID = "id"
        private const val COLUMN_LUX = "nilai_lux"
        private const val COLUMN_WAKTU = "waktu"

        // Tabel Koleksi Tanaman
        private const val TABLE_PLANTS = "koleksi_tanaman"
        private const val COLUMN_P_ID = "id"
        private const val COLUMN_P_NAME = "nama_tanaman"
        private const val COLUMN_P_LOCATION = "lokasi"
        private const val COLUMN_P_IDEAL = "lux_ideal"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createHistoryTable = ("CREATE TABLE $TABLE_HISTORY (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_LUX REAL, " +
                "$COLUMN_WAKTU TEXT)")
        
        val createPlantsTable = ("CREATE TABLE $TABLE_PLANTS (" +
                "$COLUMN_P_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_P_NAME TEXT, " +
                "$COLUMN_P_LOCATION TEXT, " +
                "$COLUMN_P_IDEAL TEXT)")

        db?.execSQL(createHistoryTable)
        db?.execSQL(createPlantsTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            val createPlantsTable = ("CREATE TABLE $TABLE_PLANTS (" +
                    "$COLUMN_P_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "$COLUMN_P_NAME TEXT, " +
                    "$COLUMN_P_LOCATION TEXT, " +
                    "$COLUMN_P_IDEAL TEXT)")
            db?.execSQL(createPlantsTable)
        }
    }

    // --- Operasi Tabel Riwayat ---
    fun insertData(lux: Float, waktu: String): Long {
        val db = this.writableDatabase
        val contentValues = ContentValues()
        contentValues.put(COLUMN_LUX, lux)
        contentValues.put(COLUMN_WAKTU, waktu)
        return db.insert(TABLE_HISTORY, null, contentValues).also { db.close() }
    }

    fun getAllData(): List<String> {
        val listData = mutableListOf<String>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_HISTORY ORDER BY $COLUMN_ID DESC", null)
        if (cursor.moveToFirst()) {
            do {
                val lux = cursor.getFloat(cursor.getColumnIndexOrThrow(COLUMN_LUX))
                val waktu = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WAKTU))
                listData.add("$lux Lux - $waktu")
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return listData
    }

    fun ambilDataBerdasarkanWaktu(waktuMulai: String, waktuSelesai: String): List<String> {
        val listData = mutableListOf<String>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_HISTORY WHERE $COLUMN_WAKTU BETWEEN ? AND ? ORDER BY $COLUMN_ID DESC", arrayOf(waktuMulai, waktuSelesai))
        if (cursor.moveToFirst()) {
            do {
                val lux = cursor.getFloat(cursor.getColumnIndexOrThrow(COLUMN_LUX))
                val waktu = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WAKTU))
                listData.add("$lux Lux - $waktu")
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return listData
    }

    // --- Operasi Tabel Tanaman ---
    fun insertPlant(name: String, location: String, ideal: String): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_P_NAME, name)
            put(COLUMN_P_LOCATION, location)
            put(COLUMN_P_IDEAL, ideal)
        }
        return db.insert(TABLE_PLANTS, null, values).also { db.close() }
    }

    fun getAllPlants(): List<Plant> {
        val plants = mutableListOf<Plant>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PLANTS", null)
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_P_ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_P_NAME))
                val loc = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_P_LOCATION))
                val ideal = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_P_IDEAL))
                plants.add(Plant(id, name, loc, ideal))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return plants
    }
}

data class Plant(val id: Int, val name: String, val location: String, val idealLux: String)
