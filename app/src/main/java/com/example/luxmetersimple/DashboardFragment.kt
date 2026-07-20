package com.example.luxmetersimple

import android.content.Context
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.luxmetersimple.databinding.FragmentDashboardBinding
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import java.text.SimpleDateFormat
import java.util.*

class DashboardFragment : Fragment(), SensorEventListener {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private lateinit var sensorManager: SensorManager
    private var lightSensor: Sensor? = null
    private lateinit var dbHelper: AppDatabaseHelper
    
    private var currentLux: Float = 0f
    
    // Logika Auto-Save dengan Handler
    private val handler = Handler(Looper.getMainLooper())
    private var saveInterval: Long = 10000 // Default 10 detik
    private val autoSaveRunnable = object : Runnable {
        override fun run() {
            if (binding.switchAutoSave.isChecked) {
                saveData()
                handler.postDelayed(this, saveInterval)
            }
        }
    }

    private lateinit var lineDataSet: LineDataSet
    private lateinit var lineData: LineData
    private var chartIndex = 0f

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = AppDatabaseHelper(requireContext())
        sensorManager = requireContext().getSystemService(Context.SENSOR_SERVICE) as SensorManager
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

        initChart()
        setupControls()

        // Tombol Simpan Manual
        binding.btnSave.setOnClickListener {
            saveData(isManual = true)
        }
    }

    private fun setupControls() {
        // Switch ON/OFF Auto-Save
        binding.switchAutoSave.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                startAutoSave()
                Toast.makeText(context, "Simpan otomatis aktif", Toast.LENGTH_SHORT).show()
            } else {
                stopAutoSave()
                Toast.makeText(context, "Simpan otomatis mati", Toast.LENGTH_SHORT).show()
            }
        }

        // Pilihan Interval
        binding.chipGroupInterval.setOnCheckedChangeListener { _, checkedId ->
            saveInterval = when (checkedId) {
                R.id.chip5s -> 5000L
                R.id.chip10s -> 10000L
                R.id.chip30s -> 30000L
                R.id.chip1m -> 60000L
                else -> 10000L
            }
            // Jika sedang ON, restart timer dengan interval baru
            if (binding.switchAutoSave.isChecked) {
                restartAutoSave()
            }
        }
    }

    private fun startAutoSave() {
        handler.removeCallbacks(autoSaveRunnable)
        handler.postDelayed(autoSaveRunnable, saveInterval)
    }

    private fun restartAutoSave() {
        handler.removeCallbacks(autoSaveRunnable)
        handler.postDelayed(autoSaveRunnable, saveInterval)
        Toast.makeText(context, "Interval diperbarui: ${saveInterval/1000} detik", Toast.LENGTH_SHORT).show()
    }

    private fun stopAutoSave() {
        handler.removeCallbacks(autoSaveRunnable)
    }

    private fun saveData(isManual: Boolean = false) {
        val result = dbHelper.saveLuxData(currentLux)
        if (isManual && result != -1L) {
            Toast.makeText(context, "Data ${String.format("%.1f", currentLux)} Lux Tersimpan!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun initChart() {
        lineDataSet = LineDataSet(mutableListOf(), "Real-time Lux")
        lineDataSet.apply {
            color = Color.parseColor("#FFCA28")
            setDrawCircles(false)
            setDrawValues(false)
            lineWidth = 2f
            mode = LineDataSet.Mode.CUBIC_BEZIER
        }
        lineData = LineData(lineDataSet)
        binding.realtimeChart.data = lineData
        binding.realtimeChart.apply {
            description.isEnabled = false
            xAxis.isEnabled = false
            axisLeft.textColor = Color.WHITE
            axisRight.isEnabled = false
            legend.isEnabled = false
            setTouchEnabled(false)
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_LIGHT) {
            currentLux = event.values[0]
            binding.tvLuxValue.text = String.format("%.1f Lux", currentLux)

            // Update Grafik
            lineData.addEntry(Entry(chartIndex++, currentLux), 0)
            lineData.notifyDataChanged()
            binding.realtimeChart.apply {
                notifyDataSetChanged()
                setVisibleXRangeMaximum(50f)
                moveViewToX(chartIndex)
            }
            
            val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            binding.tvLastUpdate.text = "Update terakhir: ${sdf.format(Date())}"
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onResume() {
        super.onResume()
        lightSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
        // Cek jika harus mulai auto-save
        if (binding.switchAutoSave.isChecked) {
            startAutoSave()
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
        stopAutoSave()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        stopAutoSave()
        _binding = null
    }
}
