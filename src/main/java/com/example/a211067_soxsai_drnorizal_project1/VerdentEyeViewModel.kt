package com.example.a211067_soxsai_drnorizal_project1

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Data class representing a single species sighting entry
data class SightingData(
    val id: Int,
    val speciesName: String,
    val location: String,
    val threatLevel: String,
    val populationCount: Int,
    val notes: String
)

// Shared UI State holding the list of added items, selected detail item, and calculation result
data class VerdentEyeUiState(
    val sightingsList: List<SightingData> = listOf(
        SightingData(
            id = 1,
            speciesName = "Meranti Tree",
            location = "Endau-Rompin National Park",
            threatLevel = "Moderate",
            populationCount = 12,
            notes = "Mature dipterocarp cluster observed near river trail."
        )
    ),
    val selectedSighting: SightingData? = null,
    val lastUrgencyScore: Int = 0,
    val lastUrgencyStatus: String = "Not Calculated"
)

class VerdentEyeViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(VerdentEyeUiState())
    val uiState: StateFlow<VerdentEyeUiState> = _uiState.asStateFlow()

    // Part 3 Requirement: Add a new item to the shared list
    fun addSighting(
        name: String,
        location: String,
        threat: String,
        count: Int,
        notes: String
    ) {
        _uiState.update { currentState ->
            val newId = (currentState.sightingsList.maxOfOrNull { it.id } ?: 0) + 1
            val newEntry = SightingData(
                id = newId,
                speciesName = name,
                location = location,
                threatLevel = threat,
                populationCount = count,
                notes = notes
            )
            currentState.copy(
                sightingsList = currentState.sightingsList + newEntry,
                selectedSighting = newEntry
            )
        }
    }

    // Select an item to view on Screen 4 (Detail Screen)
    fun selectSighting(sighting: SightingData) {
        _uiState.update { it.copy(selectedSighting = sighting) }
    }

    // Save calculation result from Screen 3 (Risk Calculator)
    fun saveCalculationResult(score: Int, status: String) {
        _uiState.update {
            it.copy(
                lastUrgencyScore = score,
                lastUrgencyStatus = status
            )
        }
    }
}
