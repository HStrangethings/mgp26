package com.nyp.scaffoldingapp.ui.pages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.scaffoldingapp.ui.components.ValidatedField
import com.nyp.scaffoldingapp.ui.transfer.Payee
import com.nyp.scaffoldingapp.ui.transfer.TransferViewModel

/**
 * Mock transfer page (tab 2). Pretends to send money: nothing actually
 * leaves the app. All the state lives in TransferViewModel.
 *
 * The whole page is one LazyColumn (not a scrolling Column) because the
 * recent transfers list goes underneath it.
 */
@Composable
fun TransferPage(
    modifier: Modifier = Modifier,
    vm: TransferViewModel = viewModel()
) {
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Transfer", style = MaterialTheme.typography.headlineMedium) }
        item { TransferForm(vm) }
    }
}

/** The form: pick or type who to pay, how much, and an optional note. */
@Composable
private fun TransferForm(vm: TransferViewModel) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Saved payees", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            // LazyRow: only the chips on screen are built. Sideways, so it is
            // fine inside the LazyColumn (two lists scrolling the same way would crash).
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TransferViewModel.savedPayees, key = { it.account }) { payee ->
                    PayeeChip(payee, selected = vm.account == payee.account, onClick = { vm.pickPayee(payee) })
                }
            }
            Spacer(Modifier.height(12.dp))

            ValidatedField(
                value = vm.recipient,
                onValueChange = { vm.onRecipientChange(it) },
                label = "Recipient name",
                error = vm.recipientError
            )
            ValidatedField(
                value = vm.account,
                onValueChange = { vm.onAccountChange(it) },
                label = "Account number (10 digits)",
                error = vm.accountError,
                keyboardType = KeyboardType.Number
            )
            ValidatedField(
                value = vm.amount,
                onValueChange = { vm.onAmountChange(it) },
                label = "Amount",
                error = vm.amountError,
                keyboardType = KeyboardType.Decimal,
                prefix = "$"
            )
            ValidatedField(
                value = vm.note,
                onValueChange = { vm.onNoteChange(it) },
                label = "Note (optional)",
                error = vm.noteError
            )

            Button(
                onClick = { /* review screen comes next */ },
                enabled = vm.canReview,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Review transfer")
            }
            if (!vm.canReview) {
                Text(
                    "Fill in the recipient, account number and amount to continue.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

/** One saved payee. Reusable: the caller decides what tapping it does. */
@Composable
fun PayeeChip(payee: Payee, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(payee.name) },
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
private fun TransferPagePreview() {
    MaterialTheme { TransferPage(vm = TransferViewModel()) }
}
