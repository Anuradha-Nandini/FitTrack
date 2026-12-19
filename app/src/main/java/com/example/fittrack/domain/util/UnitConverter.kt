package com.example.fittrack.domain.util

import java.util.Locale

object UnitConverter {
    private const val KG_TO_LB = 2.20462
    private const val KM_TO_MI = 0.621371

    fun weightUnit(useMetric: Boolean): String = if (useMetric) "kg" else "lb"
    fun distanceUnit(useMetric: Boolean): String = if (useMetric) "km" else "mi"

    fun kgToDisplay(kg: Double, useMetric: Boolean): Double =
        if (useMetric) kg else kg * KG_TO_LB

    fun displayToKg(value: Double, useMetric: Boolean): Double =
        if (useMetric) value else value / KG_TO_LB

    fun kmToDisplay(km: Double, useMetric: Boolean): Double =
        if (useMetric) km else km * KM_TO_MI

    fun displayToKm(value: Double, useMetric: Boolean): Double =
        if (useMetric) value else value / KM_TO_MI

    fun formatWeight(kg: Double, useMetric: Boolean): String {
        val v = kgToDisplay(kg, useMetric)
        return String.format(Locale.getDefault(), "%.1f %s", v, weightUnit(useMetric))
    }

    fun formatDistance(km: Double, useMetric: Boolean): String {
        val v = kmToDisplay(km, useMetric)
        return String.format(Locale.getDefault(), "%.2f %s", v, distanceUnit(useMetric))
    }

    fun formatNumber(value: Double, decimals: Int = 1): String =
        if (value % 1.0 == 0.0) value.toInt().toString()
        else String.format(Locale.getDefault(), "%.${decimals}f", value)
}
