package com.nyp.scaffoldingapp.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.nyp.scaffoldingapp.ui.login.LoginState
import com.nyp.scaffoldingapp.ui.login.LoginViewModel

// The passwords in users.json are 6 digits long, so the field accepts at most 6.
private const val PASSWORD_LENGTH = 6

// ─────────────────────────────────────────────────────────────
// LOGIN PAGE: the first screen the user sees (AppRoot in MainActivity decides that).
// It only draws and reports events; the checking happens in the ViewModel.
// ─────────────────────────────────────────────────────────────
@Composable
fun LoginPage(
    viewModel: LoginViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()

    // rememberSaveable so rotating the phone does not wipe what was typed (Week 3).
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }

    // Derived state, recalculated on every keystroke: null = fine, text = error shown under the field.
    val passwordError: String? =
        if (password.isNotEmpty() && !password.all { it.isDigit() }) "Numbers only" else null

    val isChecking = state == LoginState.Checking

    // The button only works when the password is complete, valid, and nothing is loading.
    val canSubmit = password.length == PASSWORD_LENGTH && passwordError == null && !isChecking

    // Box = gradient background behind everything. The gradient uses theme colours,
    // so it follows your app theme (and dark mode) automatically.
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                )
            )
    ) {
        // Column + Center = the content sits in the vertical middle of the screen.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()                          // keep clear of status bar and keyboard
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Welcome back",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary    // readable on the gradient
            )
            Text(
                text = "Enter your password to continue",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
            )

            Spacer(Modifier.height(32.dp))

            // ElevatedCard = a raised white-ish panel that holds the form.
            ElevatedCard(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(24.dp)) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            // Ignore keystrokes past 6 characters, so the field can never be too long.
                            if (it.length <= PASSWORD_LENGTH) password = it
                        },
                        label = { Text("Password") },
                        singleLine = true,
                        isError = passwordError != null,
                        supportingText = {                     // message sits directly under the field
                            Text(passwordError ?: "$PASSWORD_LENGTH digits")
                        },
                        // Dots by default, plain digits when the user taps Show.
                        visualTransformation = if (showPassword) VisualTransformation.None
                                               else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        trailingIcon = {
                            TextButton(onClick = { showPassword = !showPassword }) {
                                Text(if (showPassword) "Hide" else "Show")
                            }
                        },
                        enabled = !isChecking,                 // lock the field while checking
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.login(password) }, // event goes UP to the ViewModel
                        enabled = canSubmit,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (isChecking) {
                            // Visible loading state inside the button.
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                        } else {
                            Text("Login", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }

    // POPUP: shown only while the state is Error.
    // Local val so the compiler can smart-cast (a 'by' delegate can't be smart-cast).
    val current = state
    if (current is LoginState.Error) {
        AlertDialog(
            onDismissRequest = viewModel::dismissError,        // tapping outside or pressing back closes it
            title = { Text("Login failed") },
            text = { Text(current.message) },                  // "User not registered!" or a network message
            confirmButton = {
                TextButton(onClick = viewModel::dismissError) { Text("OK") }
            }
        )
    }
}
