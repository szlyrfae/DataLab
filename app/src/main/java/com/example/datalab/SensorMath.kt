package com.example.datalab

import kotlin.math.atan2
import kotlin.math.sqrt

object SensorMath {

    // TODO 1: pitch = atan2(ay, sqrt(ax² + az²)), in degrees
    fun pitchDeg(ax: Float, ay: Float, az: Float): Double {
        return Math.toDegrees(
            atan2(ay.toDouble(), sqrt(ax * ax + az * az).toDouble())
        )
    }

    // TODO 2: roll = atan2(ax, az), in degrees
    fun rollDeg(ax: Float, az: Float): Double {
        return Math.toDegrees(atan2(ax.toDouble(), az.toDouble()))
    }

    // TODO 3: convert azimuth (radians, -π to π) to a heading of 0 to 360 degrees
    fun headingDeg(azimuthRad: Float): Double {
        return (Math.toDegrees(azimuthRad.toDouble()) + 360.0) % 360.0
    }

    // Low-pass filter used by Lab 7.3 (Modify step 12).
    fun lowPass(old: Float, new: Float, alpha: Float): Float {
        return alpha * old + (1 - alpha) * new
    }
}
