package com.example.fittrack

import com.example.fittrack.data.local.MealItemEntity
import com.example.fittrack.domain.util.MealBalanceAnalyzer
import com.example.fittrack.domain.util.SecurityUtils
import com.example.fittrack.domain.util.UnitConverter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FitTrackUnitTests {

    @Test
    fun pinHashingAndVerification_worksCorrectly() {
        val salt = SecurityUtils.generateSalt()
        val hash = SecurityUtils.hashPin("2580", salt)
        assertTrue(SecurityUtils.verifyPin("2580", salt, hash))
        assertFalse(SecurityUtils.verifyPin("1234", salt, hash))
    }

    @Test
    fun unitConverter_roundTripsMetricAndImperial() {
        val kg = 60.0
        val lb = UnitConverter.kgToDisplay(kg, useMetric = false)
        assertEquals(kg, UnitConverter.displayToKg(lb, useMetric = false), 0.01)

        val km = 5.0
        val mi = UnitConverter.kmToDisplay(km, useMetric = false)
        assertEquals(km, UnitConverter.displayToKm(mi, useMetric = false), 0.01)
    }

    @Test
    fun mealBalanceAnalyzer_reportsNonMedicalObservations() {
        val items = listOf(
            MealItemEntity(mealId = 1, foodName = "Boiled Egg", quantityGrams = 100.0, estimatedCalories = 155.0, estimatedProtein = 12.6, foodGroup = "Protein"),
            MealItemEntity(mealId = 1, foodName = "Brown Rice (Cooked)", quantityGrams = 150.0, estimatedCalories = 185.0, estimatedCarbohydrates = 38.0, foodGroup = "Carbohydrate")
        )
        val observations = MealBalanceAnalyzer.analyzeDay(items)
        val proteinObs = observations.first { it.title == "Protein source" }
        val vegObs = observations.first { it.title == "Vegetables & fruit" }
        assertTrue(proteinObs.isPresent)
        assertFalse(vegObs.isPresent)
        assertTrue(vegObs.message.contains("No vegetables or fruit", ignoreCase = true))
    }

    @Test
    fun mealBalanceAnalyzer_handlesEmptyLog() {
        val obs = MealBalanceAnalyzer.analyzeDay(emptyList())
        assertEquals(1, obs.size)
        assertFalse(obs.first().isPresent)
    }
}
