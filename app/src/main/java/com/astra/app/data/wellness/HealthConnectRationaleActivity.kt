package com.astra.app.data.wellness

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.astra.app.data.model.ThemeMode
import com.astra.app.ui.theme.AstraTheme

/**
 * Required Health Connect rationale and Android 14+ permission-usage disclosure activity.
 * Clearly explains ASTRA's foreground-only read access and links directly to the Privacy Policy.
 */
class HealthConnectRationaleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AstraTheme(themeMode = ThemeMode.DARK) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    HealthConnectRationaleScreen(
                        onOpenPrivacyPolicy = {
                            runCatching {
                                startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://astra-web-mu-three.vercel.app/privacy")
                                    )
                                )
                            }
                        },
                        onClose = { finish() }
                    )
                }
            }
        }
    }
}

@Composable
private fun HealthConnectRationaleScreen(
    onOpenPrivacyPolicy: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 40.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Health Connect Privacy",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "ASTRA requests foreground-only read access to three Health Connect data types so your fitness dashboard and recovery insights reflect real wearable data:",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("• Steps — display daily step progress on Today and auto-verify active recovery steps.", style = MaterialTheme.typography.bodyMedium)
            Text("• Sleep — sync bedtime, wake time, and sleep duration from Samsung Health, Wear OS, or Fitbit.", style = MaterialTheme.typography.bodyMedium)
            Text("• Active Calories Burned — display real active energy burn alongside daily nutrition.", style = MaterialTheme.typography.bodyMedium)
        }
        Text(
            text = "ASTRA never requests background Health Connect reads, never writes over your wearable records, and never sells or shares your health data with third parties. You can revoke access at any time in Android Health Connect settings.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onOpenPrivacyPolicy,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("View Privacy Policy")
        }
        OutlinedButton(
            onClick = onClose,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Close")
        }
    }
}
