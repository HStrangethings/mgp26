package com.nyp.scaffoldingapp.ui.transfer

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nyp.scaffoldingapp.ui.components.validateAccountNumber
import com.nyp.scaffoldingapp.ui.components.validateAmount
import com.nyp.scaffoldingapp.ui.components.validateName
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Someone you have sent money to before, so you don't retype their details. */
data class Payee(val name: String, val account: String)

/** One finished (pretend) transfer. */
data class Transfer(
    val id: Int,             // used as the LazyColumn key
    val recipient: String,
    val account: String,
    val amount: Double,
    val note: String
)

/**
 * Where the user is in the transfer. Sealed, like UiState in Week 5:
 * the page's `when` will not compile if a step is forgotten.
 */
sealed interface TransferStep {
    data object Editing : TransferStep                     // filling in the form
    data object Reviewing : TransferStep                   // checking the details before sending
    data class Sending(val transfer: Transfer) : TransferStep // the pretend bank is "processing"
    data class Done(val transfer: Transfer) : TransferStep // success message
}

/**
 * Holds the mock transfer form. A ViewModel so a half-typed transfer is
 * still there after switching tabs or rotating the phone.
 */
class TransferViewModel : ViewModel() {

    var recipient by mutableStateOf("")
        private set
    var account by mutableStateOf("")
        private set
    var amount by mutableStateOf("")
        private set
    var note by mutableStateOf("")
        private set
    var step by mutableStateOf<TransferStep>(TransferStep.Editing)
        private set

    /** Transfers made this session, newest first. Shown in the list under the form. */
    val recent = mutableStateListOf<Transfer>()

    private var nextId = 1

    // Checked as the user types. null = fine.
    val recipientError: String? get() = validateName(recipient)
    val accountError: String? get() = validateAccountNumber(account)
    val amountError: String? get() = validateAmount(amount, max = MAX_TRANSFER)
    val noteError: String?
        get() = if (note.length > MAX_NOTE) "Keep it under $MAX_NOTE characters" else null

    /** Note is optional, everything else must be filled in and valid. */
    val canReview: Boolean
        get() = recipient.isNotBlank() && account.isNotBlank() && amount.isNotBlank() &&
                recipientError == null && accountError == null &&
                amountError == null && noteError == null

    fun onRecipientChange(value: String) { recipient = value }
    fun onAccountChange(value: String) { account = value }
    fun onAmountChange(value: String) { amount = value }
    fun onNoteChange(value: String) { note = value }

    /** Tapping a saved payee fills in their name and account number. */
    fun pickPayee(payee: Payee) {
        recipient = payee.name
        account = payee.account
    }

    /** Form is valid: show the details so the user can double check them. */
    fun review() {
        if (canReview) step = TransferStep.Reviewing
    }

    /** "Edit" button, or back while reviewing: go back to the form, nothing lost. */
    fun backToEdit() {
        step = TransferStep.Editing
    }

    /**
     * "Confirm": pretend to send it. No real money and no network, the delay
     * just stands in for the bank taking a moment. viewModelScope cancels it
     * if the ViewModel is destroyed.
     */
    fun confirm() {
        if (step != TransferStep.Reviewing) return     // stops a double tap sending twice
        val transfer = Transfer(
            id = nextId++,
            recipient = recipient.trim(),
            account = account.trim(),
            amount = amount.trim().toDouble(),
            note = note.trim()
        )
        step = TransferStep.Sending(transfer)
        viewModelScope.launch {
            delay(SEND_DELAY_MS)
            recent.add(0, transfer)                    // newest at the top of the list
            step = TransferStep.Done(transfer)
            clearForm()
        }
    }

    /** "Make another transfer" after the success message. */
    fun startNew() {
        step = TransferStep.Editing
    }

    private fun clearForm() {
        recipient = ""
        account = ""
        amount = ""
        note = ""
    }

    companion object {
        private const val SEND_DELAY_MS = 1_200L
        const val MAX_TRANSFER = 5_000.0   // pretend daily limit
        const val MAX_NOTE = 40

        // Made-up payees for the demo. Not real people or accounts.
        val savedPayees = listOf(
            Payee("Mum", "1002003001"),
            Payee("Alex Tan", "2049581736"),
            Payee("Priya Nair", "3310928475"),
            Payee("Jun Wei", "4827163950"),
            Payee("Landlord", "5093847261")
        )
    }
}
