package com.nyp.scaffoldingapp.ui.pages

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.scaffoldingapp.ui.components.ValidatedField
import com.nyp.scaffoldingapp.ui.settings.SettingsViewModel

/**
 * Settings page for the banking app: lock the debit card, or apply for
 * another card. All the state lives in SettingsViewModel.
 */
@Composable
fun SettingsPage(
    modifier: Modifier = Modifier,
    vm: SettingsViewModel = viewModel()   // same instance every time, so tab changes keep the state
) {
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())   // the form will not fit on small screens
            .padding(16.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))

        CardLockSection(locked = vm.cardLocked, onLockedChange = { vm.setLocked(it) })

        Spacer(Modifier.height(24.dp))

        ApplyCardSection(vm)
    }
}

/** State goes down (locked), events go up (onLockedChange). */
@Composable
private fun CardLockSection(locked: Boolean, onLockedChange: (Boolean) -> Unit) {
    // The card fades to red when locked, so the change is obvious at a glance
    val cardColour by animateColorAsState(
        targetValue = if (locked) MaterialTheme.colorScheme.errorContainer
                      else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = tween(300),
        label = "lockColour"
    )
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cardColour)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Debit card •••• 4821", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                // weight(1f) pushes the switch to the right edge.
                // Crossfade swaps the status text instead of it just jumping.
                Crossfade(targetState = locked, modifier = Modifier.weight(1f), label = "lockText") { isLocked ->
                    Text(
                        if (isLocked) "Card is locked. No one can use it." else "Card is active",
                        color = if (isLocked) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.primary
                    )
                }
                Switch(checked = locked, onCheckedChange = onLockedChange)
            }
        }
    }
}

/** Form to apply for another card: name, monthly income, Debit or Credit. */
@Composable
private fun ApplyCardSection(vm: SettingsViewModel) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Apply for another card", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))

            // Errors are checked as the user types, and show under each field
            ValidatedField(
                value = vm.fullName,
                onValueChange = { vm.onNameChange(it) },
                label = "Full name",
                error = vm.nameError
            )
            ValidatedField(
                value = vm.income,
                onValueChange = { vm.onIncomeChange(it) },
                label = "Monthly income",
                error = vm.incomeError,
                keyboardType = KeyboardType.Decimal,
                prefix = "$"
            )

            Text("Card type", style = MaterialTheme.typography.bodyMedium)
            Row {
                listOf("Debit", "Credit").forEach { type ->
                    FilterChip(
                        selected = vm.cardType == type,
                        onClick = { vm.onCardTypeChange(type) },
                        label = { Text(type) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            // Disabled until the form is valid, so a bad application can't be sent
            Button(
                onClick = { vm.submit() },
                enabled = vm.canSubmit,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Submit application")
            }
            if (!vm.canSubmit) {
                Text(
                    "Fill in every field and pick a card type to submit.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // The success message slides open under the button when the form is sent
            AnimatedVisibility(
                visible = vm.successMessage != null,
                enter = fadeIn(tween(300)) + expandVertically(tween(300)),
                exit = fadeOut(tween(200)) + shrinkVertically(tween(200))
            ) {
                SuccessBanner(vm.successMessage ?: "")
            }
        }
    }
}

/** Green box with a tick, used to show something went through. */
@Composable
fun SuccessBanner(message: String, modifier: Modifier = Modifier) {
    Card(
        modifier.fillMaxWidth().padding(top = 12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(8.dp))
            Text(message, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsPagePreview() {
    MaterialTheme { SettingsPage(vm = SettingsViewModel()) }
}
