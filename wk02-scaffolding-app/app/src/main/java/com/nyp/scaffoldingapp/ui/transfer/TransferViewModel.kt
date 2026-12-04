package com.nyp.scaffoldingapp.ui.transfer

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.nyp.scaffoldingapp.ui.components.validateAccountNumber
import com.nyp.scaffoldingapp.ui.components.validateAmount
import com.nyp.scaffoldingapp.ui.components.validateName

/** Someone you have sent money to before, so you don't retype their details. */
data class Payee(val name: String, val account: String)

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

    companion object {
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
