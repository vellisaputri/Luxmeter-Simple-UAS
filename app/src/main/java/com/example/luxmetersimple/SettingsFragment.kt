package com.example.luxmetersimple

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.luxmetersimple.databinding.FragmentSettingsBinding
import java.util.*

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSetAlarm.setOnClickListener {
            val hour = binding.timePicker.hour
            val minute = binding.timePicker.minute
            AlarmUtils.setDailyAlarm(requireContext(), hour, minute)
            Toast.makeText(context, "Pengingat Aktif: $hour:$minute", Toast.LENGTH_SHORT).show()
        }

        binding.btnCancelAlarm.setOnClickListener {
            AlarmUtils.cancelAlarm(requireContext())
            Toast.makeText(context, "Pengingat Dimatikan", Toast.LENGTH_SHORT).show()
        }

        binding.btnLogout.setOnClickListener {
            requireActivity().finish()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
