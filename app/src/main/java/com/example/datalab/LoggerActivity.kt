package com.example.datalab

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.os.Bundle
import android.os.Looper
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.datalab.databinding.ActivityLoggerBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlin.math.sqrt

class LoggerActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var binding: ActivityLoggerBinding
    private lateinit var sensorManager: SensorManager
    private lateinit var locationClient: FusedLocationProviderClient
    private var accelerometer: Sensor? = null

    private val readings = mutableListOf<Reading>()
    private var lastAccelMs = 0L

    private val askLocation = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result -> startLogging(withLocation = result.values.any { it }) }

    // Challenge: export the log as CSV without needing a storage permission.
    private val createCsv = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> if (uri != null) exportCsv(uri) }

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val loc = result.lastLocation ?: return
            // TODO 1: add three readings: "lat", "lon" and "acc_m" (accuracy)
            addReading("lat", loc.latitude)
            addReading("lon", loc.longitude)
            addReading("acc_m", loc.accuracy.toDouble())
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoggerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarPadding()

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        locationClient = LocationServices.getFusedLocationProviderClient(this)

        binding.btnStart.setOnClickListener { onStartClicked() }
        binding.btnStop.setOnClickListener { stopLogging() }
        binding.btnExport.setOnClickListener { createCsv.launch("datalog.csv") }
    }

    override fun onPause() {
        super.onPause()
        stopLogging()
    }

    private fun onStartClicked() {
        if (hasLocationPermission()) {
            startLogging(withLocation = true)
        } else {
            showRationale()
        }
    }

    private fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    private fun showRationale() {
        AlertDialog.Builder(this)
            .setTitle("Why is location needed?")
            .setMessage("Location is logged with acceleration. " +
                "The data stays on this phone.")
            .setPositiveButton("Continue") { _, _ ->
                askLocation.launch(arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION))
            }
            .setNegativeButton("Without location") { _, _ ->
                startLogging(withLocation = false)
            }
            .show()
    }

    @SuppressLint("MissingPermission")
    private fun startLogging(withLocation: Boolean) {
        // TODO 2: register accelerometer with SENSOR_DELAY_NORMAL
        accelerometer?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        if (withLocation) {
            val request = LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY, 5_000L).build()
            locationClient.requestLocationUpdates(
                request, locationCallback, Looper.getMainLooper())
        }
        binding.tvStatus.text =
            if (withLocation) "Logging acceleration and location"
            else "Logging acceleration only"
    }

    private fun stopLogging() {
        // TODO 3: stop the accelerometer AND the location updates
        sensorManager.unregisterListener(this)
        locationClient.removeLocationUpdates(locationCallback)
        binding.tvStatus.text = "Stopped: ${readings.size} readings"
    }

    override fun onSensorChanged(event: SensorEvent) {
        // TODO 4: record the acceleration magnitude as "accel",
        //         but at most once per second (use lastAccelMs)
        val now = System.currentTimeMillis()
        if (now - lastAccelMs < 1_000) return
        lastAccelMs = now
        val ax = event.values[0].toDouble()
        val ay = event.values[1].toDouble()
        val az = event.values[2].toDouble()
        addReading("accel", sqrt(ax * ax + ay * ay + az * az))
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {}

    private fun addReading(type: String, value: Double) {
        readings.add(Reading(System.currentTimeMillis(), type, value))
        binding.tvLog.text = readings.takeLast(20).reversed()
            .joinToString("\n") { "${it.time} ${it.type} %.5f".format(it.value) }
    }

    private fun exportCsv(uri: Uri) {
        runCatching {
            contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { writer ->
                writer.write("time,type,value\n")
                readings.forEach { writer.write("${it.time},${it.type},${it.value}\n") }
            } ?: error("Cannot open the selected file")
        }.onSuccess {
            Toast.makeText(this, "Exported ${readings.size} readings", Toast.LENGTH_SHORT).show()
        }.onFailure {
            Toast.makeText(this, "Export failed: ${it.message}", Toast.LENGTH_LONG).show()
        }
    }
}
