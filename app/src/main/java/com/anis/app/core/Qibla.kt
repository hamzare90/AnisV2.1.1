package com.anis.app.core

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/** Direction to the Kaaba, as a bearing from true north. */
object Qibla {

    const val KAABA_LAT = 21.4224779
    const val KAABA_LON = 39.8251832

    /** Great-circle initial bearing from a point to the Kaaba, in degrees 0..360. */
    fun bearing(lat: Double, lon: Double): Double {
        val phi1 = Math.toRadians(lat)
        val phi2 = Math.toRadians(KAABA_LAT)
        val deltaLambda = Math.toRadians(KAABA_LON - lon)
        val y = sin(deltaLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
        val degrees = Math.toDegrees(atan2(y, x))
        return (degrees + 360.0) % 360.0
    }

    /** Signed shortest turn from one bearing to another, in -180..180. */
    fun delta(from: Double, to: Double): Double {
        val d = (to - from + 540.0) % 360.0 - 180.0
        return d
    }

    /** Within five degrees counts as facing the qibla. */
    fun isFacing(heading: Double, lat: Double, lon: Double, tolerance: Double = 5.0): Boolean =
        kotlin.math.abs(delta(heading, bearing(lat, lon))) <= tolerance
}
