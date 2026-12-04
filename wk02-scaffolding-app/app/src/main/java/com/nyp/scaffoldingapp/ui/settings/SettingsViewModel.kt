package com.nyp.scaffoldingapp.ui.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.nyp.scaffoldingapp.ui.components.validateAmount
import com.nyp.scaffoldingapp.ui.components.validateName

/**
 * Holds everything on the Settings page.
 *
 * A ViewModel, not rememberSaveable: the page is removed when you switch
 * tabs, and rememberSaveable goes with it. The ViewModel belongs to the
 * Activity, so the card lock and a half-filled form survive a tab change
 * and a rotation (Week 4, "Where does the data live?").
 */
class SettingsViewModel : ViewModel() {

    // private set: the page can read these but only change them through the functions below
    var cardLocked by mutableStateOf(false)
        private set
    var fullName by mutableStateOf("")
        private set
    var income by mutableStateOf("")           // kept as text, checked as the user types
        private set
    var cardType by mutableStateOf("")         // "" = nothing picked yet
        private set
    var successMessage by mutableStateOf<String?>(null)
        private set

    // Worked out again every time a field changes. null = fine.
    val nameError: String? get() = validateName(fullName)
    val incomeError: String? get() = validateAmount(income)

    /** Every field filled in and no errors: only then can the form be sent. */
    val canSubmit: Boolean
        get() = fullName.isNotBlank() && income.isNotBlank() && cardType.isNotEmpty() &&
                nameError == null && incomeError == null

    fun setLocked(locked: Boolean) { cardLocked = locked }

    // Editing anything hides the old success message, so it never looks stale.
    fun onNameChange(value: String) { fullName = value; successMessage = null }
    fun onIncomeChange(value: String) { income = value; successMessage = null }
    fun onCardTypeChange(value: String) { cardType = value; successMessage = null }

    fun submit() {
        if (!canSubmit) return
        successMessage = "Your $cardType card application for ${fullName.trim()} has been sent. " +
                "We'll get back to you in 3 to 5 working days."
        // Clear the form so it is obvious the application went through
        fullName = ""
        income = ""
        cardType = ""
    }
}
