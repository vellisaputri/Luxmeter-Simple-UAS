package com.example.luxmetersimple

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.*

class AppDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "LuxmeterSimple.db"
        private const val DATABASE_VERSION = 2

        const val TABLE_HISTORY = "riwayat_lux"
        const val COL_ID = "id"
        const val COL_LUX = "lux_value"
        const val COL_TIMESTAMP = "timestamp"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = ("CREATE TABLE $TABLE_HISTORY (" +
                "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_LUX REAL, " +
                "$COL_TIMESTAMP TEXT)")
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_HISTORY")
        onCreate(db)
    }

    // Fungsi simpan data (digunakan manual maupun otomatis)
    fun saveLuxData(lux: Float): Long {
        val db = this.writableDatabase
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val values = ContentValues().apply {
            put(COL_LUX, lux)
            put(COL_TIMESTAMP, sdf.format(Date()))
        }
        val result = db.insert(TABLE_HISTORY, null, values)
        db.close()
        return result
    }

    // Mengambil semua riwayat (Terbaru di atas)
    fun getAllHistory(): List<String> {
        val list = mutableListOf<String>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_HISTORY ORDER BY $COL_ID DESC", null)
        if (cursor.moveToFirst()) {
            do {
                val lux = cursor.getFloat(cursor.getColumnIndexOrThrow(COL_LUX))
                val time = cursor.getString(cursor.getColumnIndexOrThrow(COL_TIMESTAMP))
                list.add("$lux Lux - $time")
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    // Mengambil data terfilter (untuk halaman History)
    fun getFilteredHistory(start: String, end: String): List<String> {
        val list = mutableListOf<String>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_HISTORY WHERE $COL_TIMESTAMP BETWEEN ? AND ? ORDER BY $COL_ID DESC", arrayOf(start, end))
        if (cursor.moveToFirst()) {
            do {
                val lux = cursor.getFloat(cursor.getColumnIndexOrThrow(COL_LUX))
                val time = cursor.getString(cursor.getColumnIndexOrThrow(COL_TIMESTAMP))
                list.add("$lux Lux - $time")
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }
}
