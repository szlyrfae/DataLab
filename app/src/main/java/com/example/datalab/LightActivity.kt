package com.example.datalab

import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.datalab.databinding.ActivityLightBinding

class LightActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var binding: ActivityLightBinding
    private lateinit var sensorManager: SensorManager
    private var light: Sensor? = null
    private var isDark = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLightBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarPadding()

        // Sensor pattern, step 1: get the SensorManager.
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        // Sensor pattern, step 2: get the sensor we need.
        light = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        if (light == null) binding.tvLux.text = "No light sensor"
        applyTheme()
    }

    // Sensor pattern, step 3: register the listener while the screen is visible.
    override fun onResume() {
        super.onResume()
        light?.also {
            sensorManager.registerListener(
                this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    // Sensor pattern, step 5: unregister the listener when the screen is not visible.
    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    // Sensor pattern, step 4: receive and interpret sensor events.
    override fun onSensorChanged(event: SensorEvent) {
        val lux = event.values[0]
        Log.d("LightLab", "lux = $lux")
        binding.tvLux.text = "%.0f lx".format(lux)

        val newDark = decideDark(lux)
        if (newDark != isDark) {
            isDark = newDark
            applyTheme()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {}

    // Hysteresis (Q3): dark below 40 lx, light above 60 lx, no change in between.
    private fun decideDark(lux: Float): Boolean = when {
        lux < 40f -> true
        lux > 60f -> false
        else -> isDark
    }

    private fun applyTheme() {
        val background = if (isDark) Color.BLACK else Color.WHITE
        val foreground = if (isDark) Color.WHITE else Color.BLACK
        binding.root.setBackgroundColor(background)
        binding.tvLux.setTextColor(foreground)
        binding.tvTheme.setTextColor(foreground)
        binding.tvTheme.text = if (isDark) "Dark theme" else "Light theme"
    }
}
