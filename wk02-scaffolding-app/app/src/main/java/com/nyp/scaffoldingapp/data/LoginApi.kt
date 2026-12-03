package com.nyp.scaffoldingapp.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

// 'object' = singleton. The ONLY place the login screen's network call lives.
object LoginApi {

    // The URL where users.json is hosted.
    private const val ENDPOINT = "https://a3dvd5.mockapi.dog/"

    private const val TIMEOUT_MS = 10_000 // give up after 10 seconds instead of hanging

    // Returns the user whose password matches, or null if nobody has that password.
    // 'User?' is a nullable type (Week 1): null means "no such user".
    // The name stays "findRegisteredUser" so LoginViewModel does not need to change.
    suspend fun findRegisteredUser(password: String): User? = withContext(Dispatchers.IO) {
        // withContext(Dispatchers.IO) moves this off the main thread so the UI never freezes.
        val connection = URL(ENDPOINT).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("Server returned ${connection.responseCode}")
            }

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            parseUserWithPassword(body, password)
        } finally {
            connection.disconnect()
        }
    }

    // Looks through the JSON list for an entry whose password matches what was typed.
    private fun parseUserWithPassword(body: String, password: String): User? {
        val users = JSONArray(body) // throws JSONException if the body is not a JSON array

        for (index in 0 until users.length()) {
            val item = users.getJSONObject(index)

            // optString also works if the password was written as a number in the JSON.
            if (item.optString("password") == password) {
                // isNull is true when the key is missing OR null, so we can fall back safely.
                val name = if (item.isNull("name")) "Customer" else item.getString("name")
                return User(
                    name = name,
                    balance = item.optDouble("balance", 0.0) // 0.0 if the balance is missing
                )
            }
        }
        return null // nobody has this password
    }
}
