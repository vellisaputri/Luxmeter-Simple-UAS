package com.example.luxmetersimple

import android.app.DatePickerDialog
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.luxmetersimple.databinding.ActivityMainBinding
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sensorManager: SensorManager
    private var lightSensor: Sensor? = null
    private lateinit var dbHelper: DatabaseHelper
    private var currentLux: Float = 0f

    // Untuk Grafik
    private lateinit var lineDataSet: LineDataSet
    private lateinit var lineData: LineData
    private var chartIndex = 0f

    // Untuk Auto-Save
    private val handler = Handler(Looper.getMainLooper())
    private var autoSaveRunnable: Runnable? = null

    // Untuk Filter
    private var startDateStr = ""
    private var endDateStr = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

        initChart()
        loadHistoryData()

        if (lightSensor == null) {
            binding.tvLuxValue.text = "Sensor Tidak Ada"
        }

        // Tombol Simpan Manual
        binding.btnSave.setOnClickListener {
            saveDataToDb()
        }

        // Logika Auto-Save Toggle
        binding.btnAutoSave.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                startAutoSave()
            } else {
                stopAutoSave()
            }
        }

        // Tombol Pilih Tanggal
        binding.btnStartDate.setOnClickListener { showDatePicker { date -> 
            startDateStr = date
            binding.btnStartDate.text = date
        }}
        binding.btnEndDate.setOnClickListener { showDatePicker { date -> 
            endDateStr = date
            binding.btnEndDate.text = date
        }}

        // Tombol Filter
        binding.btnFilter.setOnClickListener {
            if (startDateStr.isNotEmpty() && endDateStr.isNotEmpty()) {
                val filteredList = dbHelper.ambilDataBerdasarkanWaktu("$startDateStr 00:00:00", "$endDateStr 23:59:59")
                val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, filteredList)
                binding.listViewHistory.adapter = adapter
            } else {
                Toast.makeText(this, "Pilih rentang tanggal dahulu", Toast.LENGTH_SHORT).show()
                loadHistoryData()
            }
        }
    }

    private fun initChart() {
        val entries = mutableListOf<Entry>()
        lineDataSet = LineDataSet(entries, "Intensitas Cahaya (Lux)")
        lineDataSet.color = Color.BLUE
        lineDataSet.setDrawCircles(false)
        lineDataSet.setDrawValues(false)
        lineDataSet.lineWidth = 2f

        lineData = LineData(lineDataSet)
        binding.realtimeChart.data = lineData
        binding.realtimeChart.description.text = "Waktu"
        binding.realtimeChart.invalidate()
    }

    private fun loadHistoryData() {
        val historyList = dbHelper.getAllData()
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, historyList)
        binding.listViewHistory.adapter = adapter
    }

    private fun saveDataToDb() {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        dbHelper.insertData(currentLux, timestamp)
        Toast.makeText(this, "Data Disimpan: $currentLux Lux", Toast.LENGTH_SHORT).show()
        loadHistoryData()
    }

    private fun startAutoSave() {
        stopAutoSave() // Hentikan jika sebelumnya sudah jalan
        val intervalSeconds = binding.etInterval.text.toString().toLongOrNull() ?: 5L
        autoSaveRunnable = object : Runnable {
            override fun run() {
                saveDataToDb()
                handler.postDelayed(this, intervalSeconds * 1000)
            }
        }
        handler.post(autoSaveRunnable!!)
        Toast.makeText(this, "Auto-Save Aktif ($intervalSeconds detik)", Toast.LENGTH_SHORT).show()
    }

    private fun stopAutoSave() {
        autoSaveRunnable?.let { handler.removeCallbacks(it) }
        Toast.makeText(this, "Auto-Save Dimatikan", Toast.LENGTH_SHORT).show()
    }

    private fun showDatePicker(onDateSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(this, { _, year, month, dayOfMonth ->
            val selectedDate = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
            onDateSelected(selectedDate)
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_LIGHT) {
            currentLux = event.values[0]
            binding.tvLuxValue.text = "$currentLux Lux"

            // Update Grafik secara Real-time
            lineData.addEntry(Entry(chartIndex, currentLux), 0)
            lineData.notifyDataChanged()
            binding.realtimeChart.apply {
                notifyDataSetChanged()
                setVisibleXRangeMaximum(50f)
                moveViewToX(chartIndex)
            }
            chartIndex++
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onResume() {
        super.onResume()
        lightSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
        stopAutoSave()
    }
}
