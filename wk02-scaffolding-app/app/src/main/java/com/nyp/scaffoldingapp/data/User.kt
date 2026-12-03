package com.nyp.scaffoldingapp.data

// One user, exactly as read from users.json.
// A data class : just a bag of values from the network.
data class User(
    val name: String,     // shown on the Home page
    val balance: Double   // shown on the Home page
)
