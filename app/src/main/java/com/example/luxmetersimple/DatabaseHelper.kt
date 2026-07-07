package com.example.luxmetersimple

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "LuxmeterDB"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NAME = "catatan_cahaya"
        private const val COLUMN_ID = "id"
        private const val COLUMN_LUX = "nilai_lux"
        private const val COLUMN_WAKTU = "waktu"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTable = ("CREATE TABLE $TABLE_NAME (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_LUX REAL, " +
                "$COLUMN_WAKTU TEXT)")
        db?.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun insertData(lux: Float, waktu: String): Long {
        val db = this.writableDatabase
        val contentValues = ContentValues()
        contentValues.put(COLUMN_LUX, lux)
        contentValues.put(COLUMN_WAKTU, waktu)
        val success = db.insert(TABLE_NAME, null, contentValues)
        db.close()
        return success
    }

    fun getAllData(): List<String> {
        val listData = mutableListOf<String>()
        val db = this.readableDatabase
        val query = "SELECT * FROM $TABLE_NAME ORDER BY $COLUMN_ID DESC"
        val cursor = db.rawQuery(query, null)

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

    // Fungsi baru untuk memfilter data berdasarkan rentang waktu
    // Menggunakan format YYYY-MM-DD agar filtering SQLite akurat
    fun ambilDataBerdasarkanWaktu(waktuMulai: String, waktuSelesai: String): List<String> {
        val listData = mutableListOf<String>()
        val db = this.readableDatabase
        // Menambahkan ' 00:00:00' dan ' 23:59:59' untuk mencakup seluruh hari jika hanya tanggal yang diberikan
        val query = "SELECT * FROM $TABLE_NAME WHERE $COLUMN_WAKTU BETWEEN ? AND ? ORDER BY $COLUMN_ID DESC"
        val cursor = db.rawQuery(query, arrayOf(waktuMulai, waktuSelesai))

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
}
