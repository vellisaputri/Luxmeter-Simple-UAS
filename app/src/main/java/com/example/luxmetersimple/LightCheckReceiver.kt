package com.example.luxmetersimple

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.core.app.NotificationCompat

class LightCheckReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

        // Membaca sensor sekejap di background
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val lux = event?.values?.get(0) ?: 0f
                checkAndNotify(context, lux)
                sensorManager.unregisterListener(this)
            }
            override fun onAccuracyChanged(s: Sensor?, a: Int) {}
        }
        sensorManager.registerListener(listener, lightSensor, SensorManager.SENSOR_DELAY_NORMAL)
    }

    private fun checkAndNotify(context: Context, lux: Float) {
        var msg = ""
        if (lux < 1000) {
            msg = "Peringatan! Tanaman Anda kekurangan cahaya ($lux LUX). Segera pindahkan!"
        } else if (lux > 5000) {
            msg = "Peringatan! Tanaman Anda kelebihan cahaya ($lux LUX). Terlalu silau!"
        }

        if (msg.isNotEmpty()) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val chanId = "plant_care_notif"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val chan = NotificationChannel(chanId, "Smart Plant Care", NotificationManager.IMPORTANCE_HIGH)
                nm.createNotificationChannel(chan)
            }

            val builder = NotificationCompat.Builder(context, chanId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Smart Plant Care")
                .setContentText(msg)
                .setColor(Color.YELLOW)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)

            nm.notify(System.currentTimeMillis().toInt(), builder.build())
        }
    }
}
