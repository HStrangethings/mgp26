package com.nyp.scaffoldingapp.ui.pages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
