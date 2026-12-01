package com.nyp.scaffoldingapp.ui.pages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * Settings page for the banking app (tab 2).
 *
 * Replaces the Week 3 "Weekly Planner" practice screen. The sections are
 * added one at a time below.
 */
@Composable
fun SettingsPage(modifier: Modifier = Modifier) {
    // rememberSaveable, not remember: the lock must survive a rotation.
    var cardLocked by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())   // the form will not fit on small screens
            .padding(16.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))

        CardLockSection(locked = cardLocked, onLockedChange = { cardLocked = it })

        Spacer(Modifier.height(24.dp))

        ApplyCardSection()
    }
}

/** Form to apply for another card: name, monthly income, Debit or Credit. */
@Composable
private fun ApplyCardSection() {
    var fullName by rememberSaveable { mutableStateOf("") }
    var income by rememberSaveable { mutableStateOf("") }     // kept as text, converted on submit
    var cardType by rememberSaveable { mutableStateOf("Debit") }
    var submitted by rememberSaveable { mutableStateOf(false) }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Apply for another card", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Full name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = income,
                onValueChange = { income = it },
                label = { Text("Monthly income ($)") },
                singleLine = true,
                // number pad instead of the full keyboard
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            Text("Card type", style = MaterialTheme.typography.bodyMedium)
            Row {
                listOf("Debit", "Credit").forEach { type ->
                    FilterChip(
                        selected = cardType == type,
                        onClick = { cardType = type },
                        label = { Text(type) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            Button(onClick = { submitted = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Submit application")
            }

            if (submitted) {
                Spacer(Modifier.height(8.dp))
                Text("$cardType card application sent for $fullName.")
            }
        }
    }
}

/** State goes down (locked), events go up (onLockedChange). */
@Composable
private fun CardLockSection(locked: Boolean, onLockedChange: (Boolean) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Debit card •••• 4821", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                // weight(1f) pushes the switch to the right edge
                Text(
                    if (locked) "Card is locked" else "Card is active",
                    modifier = Modifier.weight(1f),
                    color = if (locked) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.primary
                )
                Switch(checked = locked, onCheckedChange = onLockedChange)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsPagePreview() {
    MaterialTheme { SettingsPage() }
}
