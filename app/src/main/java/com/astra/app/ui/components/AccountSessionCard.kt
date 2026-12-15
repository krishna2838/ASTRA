package com.astra.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.astra.app.data.remote.AuthState
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.electric.ElectricSpinner
import com.astra.app.ui.electric.ElectricStatusBadge
import com.astra.app.ui.theme.AstraTheme

@Composable
fun AccountSessionCard(
    authState: AuthState,
    activeUserId: String,
    onSignInWithGoogle: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
    isSigningIn: Boolean = false
) {
    var showSignOutConfirm by remember { mutableStateOf(false) }

    BentoCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (authState) {
                is AuthState.Authenticated -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val initials = authState.name.trim()
                            .split(Regex("\\s+"))
                            .filter { it.isNotBlank() }
                            .take(2)
                            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                            .joinToString("")
                            .ifEmpty { "A" }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, AstraTheme.colors.cardBorder),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                if (!authState.avatarUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = authState.avatarUrl,
                                        contentDescription = authState.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = authState.name.ifBlank { "Google Account" },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (authState.email.isNotBlank()) {
                                Text(
                                    text = authState.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            ElectricStatusBadge(
                                label = "Synced",
                                active = true
                            )
                        }
                    }

                    ElectricButton(
                        text = "Sign Out / Switch Account",
                        icon = Icons.AutoMirrored.Filled.Logout,
                        onClick = { showSignOutConfirm = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                AuthState.Guest, AuthState.Unauthenticated, AuthState.Loading -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, AstraTheme.colors.cardBorder),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = "Guest account",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Guest Account",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Sign in to sync your profile",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            ElectricStatusBadge(
                                label = "Guest",
                                active = false
                            )
                        }
                    }

                    if (isSigningIn) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ElectricSpinner(spinnerSize = 20.dp, label = "Connecting Google...")
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Connecting with Google...",
                                style = MaterialTheme.typography.labelLarge,
                                color = AstraTheme.colors.electricBlue
                            )
                        }
                    } else {
                        ElectricButton(
                            text = "Sign in with Google",
                            icon = Icons.AutoMirrored.Filled.Login,
                            primaryAccent = true,
                            onClick = onSignInWithGoogle,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    if (showSignOutConfirm && authState is AuthState.Authenticated) {
        ElectricDialog(
            onDismissRequest = { showSignOutConfirm = false },
            title = { Text("Sign Out & Switch Account?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "You'll sign out of ${authState.email.ifBlank { authState.name }} and return to the Sign-In screen."
                    )
                    Text(
                        text = "Your workouts, nutrition logs, and photos for this account stay preserved safely in your isolated local vault.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                ElectricButton(
                    text = "Sign Out",
                    icon = Icons.AutoMirrored.Filled.Logout,
                    primaryAccent = true,
                    onClick = {
                        showSignOutConfirm = false
                        onSignOut()
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
