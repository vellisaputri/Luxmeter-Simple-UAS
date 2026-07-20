package com.example.luxmetersimple

import android.app.DatePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.luxmetersimple.databinding.FragmentHistoryBinding
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import java.util.*

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: AppDatabaseHelper
    
    private var startDateStr = ""
    private var endDateStr = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = AppDatabaseHelper(requireContext())
        
        loadHistoryData()

        binding.btnStartDate.setOnClickListener { showDatePicker { date -> 
            startDateStr = date; binding.btnStartDate.text = date 
        }}
        binding.btnEndDate.setOnClickListener { showDatePicker { date -> 
            endDateStr = date; binding.btnEndDate.text = date 
        }}

        binding.btnFilter.setOnClickListener {
            if (startDateStr.isNotEmpty() && endDateStr.isNotEmpty()) {
                loadFilteredData("$startDateStr 00:00:00", "$endDateStr 23:59:59")
            } else {
                Toast.makeText(requireContext(), "Pilih rentang tanggal dahulu", Toast.LENGTH_SHORT).show()
                loadHistoryData()
            }
        }
    }

    private fun loadHistoryData() {
        val historyList = dbHelper.getAllHistory()
        binding.listViewHistory.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, historyList)
        updateChartAndStats(historyList)
    }

    private fun loadFilteredData(start: String, end: String) {
        val filtered = dbHelper.getFilteredHistory(start, end)
        binding.listViewHistory.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, filtered)
        updateChartAndStats(filtered)
    }

    private fun updateChartAndStats(data: List<String>) {
        val entries = mutableListOf<Entry>()
        var peak = 0f
        var min = Float.MAX_VALUE
        
        // Memproses data string "LUX Lux - Timestamp"
        data.reversed().forEachIndexed { index, s ->
            val luxValue = s.split(" ")[0].toFloatOrNull() ?: 0f
            entries.add(Entry(index.toFloat(), luxValue))
            
            if (luxValue > peak) peak = luxValue
            if (luxValue < min) min = luxValue
        }

        if (data.isEmpty()) min = 0f

        // Set Statistik ke TextView
        binding.tvPeakLux.text = "${String.format("%.1f", peak)} Lux"
        binding.tvMinLux.text = if (min == Float.MAX_VALUE) "0 Lux" else "${String.format("%.1f", min)} Lux"

        // Styling Grafik Premium
        val dataSet = LineDataSet(entries, "Tren Intensitas Cahaya").apply {
            color = Color.parseColor("#FFCA28") // Kuning Matahari
            setDrawFilled(true)
            fillColor = Color.parseColor("#FFCA28")
            fillAlpha = 50 // Gradasi transparan
            lineWidth = 3f
            circleRadius = 4f
            setCircleColor(Color.WHITE)
            mode = LineDataSet.Mode.CUBIC_BEZIER
            valueTextColor = Color.WHITE
            valueTextSize = 0f
        }
        
        binding.historyChart.apply {
            this.data = LineData(dataSet)
            description.isEnabled = false
            xAxis.textColor = Color.WHITE
            axisLeft.textColor = Color.WHITE
            axisRight.isEnabled = false
            legend.textColor = Color.WHITE
            animateX(1000)
            invalidate()
        }
    }

    private fun showDatePicker(onDateSelected: (String) -> Unit) {
        val c = Calendar.getInstance()
        DatePickerDialog(requireContext(), { _, y, m, d ->
            val date = String.format("%04d-%02d-%02d", y, m + 1, d)
            onDateSelected(date)
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
