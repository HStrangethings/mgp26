package com.nyp.scaffoldingapp.ui.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nyp.scaffoldingapp.R
import com.nyp.scaffoldingapp.data.User
import com.nyp.scaffoldingapp.ui.theme.ScaffoldingTheme
import java.util.Locale

// ─────────────────────────────────────────────────────────────
// PAGE 1 (Home). Receives the logged-in user (read from users.json at login)
// and turns its fields into the text HomeScreen displays.
// ─────────────────────────────────────────────────────────────
@Composable
fun Page1(
    user: User,
    modifier: Modifier = Modifier
) {
    // "\$%,.2f" formats 3823337.5 as $3,823,337.50. "\$" escapes the dollar sign so Kotlin
    // does not read it as a template; Locale.US keeps the comma/dot style on every phone.
    val balance = "\$%,.2f".format(Locale.US, user.balance)

    HomeScreen(
        username = user.name,
        balance = balance,
        modifier = modifier
    )
}

// ─────────────────────────────────────────────────────────────
// HomeScreen: banner image with the greeting on top, then the balance card.
// No state of its own: it only draws what it is given (stateless)
// ─────────────────────────────────────────────────────────────
@Composable
fun HomeScreen(
    username: String,
    balance: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {

        // 1. HEADER: your banner image, a dark fade at the bottom, and the greeting on top.
        // Box stacks its children on top of each other, first child at the back.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.banner),
                contentDescription = "Bank banner",
                contentScale = ContentScale.Crop,              // fill the box, crop the overflow
                modifier = Modifier.matchParentSize()
            )

            // Dark fade so the white text stays readable whatever the picture looks like.
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 24.dp, end = 24.dp, bottom = 48.dp) // room for the card to overlap
            ) {
                Text(
                    text = "Welcome back,",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Text(
                    text = username,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // 2. BALANCE CARD: raised panel that overlaps the bottom of the banner.
        ElevatedCard(
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .offset(y = (-32).dp)                          // pull the card up over the banner
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(
                    text = "Available balance",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = balance,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // The empty space below is left for the recent transactions list later.
    }
}


