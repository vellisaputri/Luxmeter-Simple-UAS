package com.example.luxmetersimple

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.luxmetersimple.databinding.FragmentCollectionBinding

class CollectionFragment : Fragment() {

    private var _binding: FragmentCollectionBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: PlantAdapter
    private var plantList = mutableListOf<Plant>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCollectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DatabaseHelper(requireContext())
        
        setupRecyclerView()
        
        binding.fabAddPlant.setOnClickListener {
            showAddPlantDialog()
        }
    }

    private fun setupRecyclerView() {
        plantList = dbHelper.getAllPlants().toMutableList()
        adapter = PlantAdapter(plantList)
        binding.rvPlants.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPlants.adapter = adapter
    }

    private fun showAddPlantDialog() {
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 40, 50, 10)
        }

        val etName = EditText(requireContext()).apply { hint = "Nama Tanaman" }
        val etLocation = EditText(requireContext()).apply { hint = "Lokasi" }
        val etIdeal = EditText(requireContext()).apply { hint = "Rentang Ideal (misal: 1000-3000)" }

        layout.addView(etName)
        layout.addView(etLocation)
        layout.addView(etIdeal)

        AlertDialog.Builder(requireContext())
            .setTitle("Tambah Tanaman Baru")
            .setView(layout)
            .setPositiveButton("Simpan") { _, _ ->
                val name = etName.text.toString()
                val loc = etLocation.text.toString()
                val ideal = etIdeal.text.toString()
                if (name.isNotEmpty()) {
                    dbHelper.insertPlant(name, loc, ideal)
                    setupRecyclerView()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
