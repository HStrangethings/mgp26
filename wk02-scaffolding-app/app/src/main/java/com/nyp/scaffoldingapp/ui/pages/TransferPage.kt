package com.nyp.scaffoldingapp.ui.pages

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.scaffoldingapp.ui.components.ValidatedField
import com.nyp.scaffoldingapp.ui.transfer.Payee
import com.nyp.scaffoldingapp.ui.transfer.Transfer
import com.nyp.scaffoldingapp.ui.transfer.TransferStep
import com.nyp.scaffoldingapp.ui.transfer.TransferViewModel
import java.util.Locale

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
        item {
            // AnimatedContent fades between the steps so it is clear the screen moved on,
            // not that the form vanished. contentKey: only animate when the step changes.
            AnimatedContent(
                targetState = vm.step,
                transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(250)) },
                contentKey = { it::class },
                label = "transferStep"
            ) { step ->
                when (step) {
                    TransferStep.Editing -> TransferForm(vm)
                    TransferStep.Reviewing -> ReviewCard(vm)
                    // Sending and Done carry their own copy of the transfer, so they still
                    // draw properly while fading out after the form has been cleared
                    is TransferStep.Sending -> SendingCard(step.transfer)
                    is TransferStep.Done -> DoneCard(step.transfer, onNew = { vm.startNew() })
                }
            }
        }

        item {
            Text(
                "Recent transfers",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
        if (vm.recent.isEmpty()) {
            // Empty state: a blank space would look like a bug
            item {
                Text(
                    "No transfers yet. The ones you make will show up here.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            // key = id so Compose knows which row is new. animateItem() then slides
            // the new transfer in at the top and pushes the older ones down.
            items(vm.recent, key = { it.id }) { transfer ->
                TransferRow(transfer, Modifier.animateItem())
            }
        }
    }

    // Back on the review or done screen goes back to the form instead of
    // leaving the tab. On the form itself this is off, so MainActivity's
    // handler takes over and back goes to the first tab.
    BackHandler(enabled = vm.step == TransferStep.Reviewing || vm.step is TransferStep.Done) {
        if (vm.step == TransferStep.Reviewing) vm.backToEdit() else vm.startNew()
    }
}

/** "$1,234.50", same style as the Home page balance. */
fun formatMoney(amount: Double): String = "\$%,.2f".format(Locale.US, amount)

/** Only show the last 4 digits, like a real banking app would. */
fun maskAccount(account: String): String = "•••• " + account.takeLast(4)

/** Step 2: show the details and ask the user to confirm before "sending". */
@Composable
private fun ReviewCard(vm: TransferViewModel) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Check the details", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            DetailRow("To", vm.recipient.trim())
            DetailRow("Account", maskAccount(vm.account.trim()))
            DetailRow("Amount", formatMoney(vm.amount.trim().toDoubleOrNull() ?: 0.0))
            if (vm.note.isNotBlank()) DetailRow("Note", vm.note.trim())
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { vm.backToEdit() }, modifier = Modifier.weight(1f)) {
                    Text("Edit")
                }
                Button(onClick = { vm.confirm() }, modifier = Modifier.weight(1f)) {
                    Text("Confirm")
                }
            }
        }
    }
}

/** A label on the left, the value pushed to the right. */
@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

/** Step 3: moving progress bar while the pretend bank "processes" it. */
@Composable
private fun SendingCard(transfer: Transfer) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "Sending ${formatMoney(transfer.amount)} to ${transfer.recipient}…",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(Modifier.fillMaxWidth())   // no progress value = keeps moving
        }
    }
}

/** Step 4: the acknowledgement, same green banner as Settings. */
@Composable
private fun DoneCard(transfer: Transfer, onNew: () -> Unit) {
    Column {
        SuccessBanner(
            "Sent ${formatMoney(transfer.amount)} to ${transfer.recipient} " +
                    "(${maskAccount(transfer.account)}). This is a pretend transfer, no real money moved."
        )
        Spacer(Modifier.height(12.dp))
        Button(onClick = onNew, modifier = Modifier.fillMaxWidth()) {
            Text("Make another transfer")
        }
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
                onClick = { vm.review() },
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

/**
 * One row in the recent transfers list. Reusable: give it any Transfer.
 * Same layout as ItemRow in the Week 4 notes.
 */
@Composable
fun TransferRow(transfer: Transfer, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(transfer.recipient, style = MaterialTheme.typography.titleMedium)
                Text(
                    if (transfer.note.isBlank()) maskAccount(transfer.account)
                    else "${maskAccount(transfer.account)} · ${transfer.note}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text("-" + formatMoney(transfer.amount), style = MaterialTheme.typography.titleMedium)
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
