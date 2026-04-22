package com.example.a211958_adamfitri_drnazatul_lab4

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf // Added this!
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

data class AduanRecord(
    val premiseName: String = "",
    val newRentAmount: String = ""
)

class SewaAduViewModel : ViewModel() {

    // The current form being typed
    var currentAduan by mutableStateOf(AduanRecord())
        private set

    // NEW: The list of all submitted reports
    val aduanList = mutableStateListOf<AduanRecord>()

    fun updatePremiseName(name: String) {
        currentAduan = currentAduan.copy(premiseName = name)
    }

    fun updateRentAmount(amount: String) {
        currentAduan = currentAduan.copy(newRentAmount = amount)
    }

    // NEW: Save the current form into the list
    fun saveAduan() {
        if (currentAduan.premiseName.isNotBlank() && currentAduan.newRentAmount.isNotBlank()) {
            aduanList.add(currentAduan)
        }
    }

    fun resetAduan() {
        currentAduan = AduanRecord()
    }
}