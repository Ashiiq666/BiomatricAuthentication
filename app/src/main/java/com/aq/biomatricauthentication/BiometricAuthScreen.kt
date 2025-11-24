package com.aq.biomatricauthentication

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BiometricAuthScreen() {
    val context = LocalContext.current
    val activity = context as? FragmentActivity

    var authStatus by remember { mutableStateOf("Not authenticated") }
    var isAuthenticated by remember { mutableStateOf(false) }
    var biometricAvailability by remember { mutableStateOf<BiometricAvailability?>(null) }

    val biometricAuthenticator = remember { BiometricAuthenticator(context) }

    LaunchedEffect(Unit) {
        biometricAvailability = biometricAuthenticator.isBiometricAvailable()

        // Automatically trigger authentication when screen opens
        if (biometricAvailability is BiometricAvailability.Available) {
            activity?.let {
                biometricAuthenticator.authenticate(
                    activity = it,
                    onSuccess = {
                        authStatus = "Authentication Successful!"
                        isAuthenticated = true
                    },
                    onError = { error ->
                        authStatus = "Error: $error"
                        isAuthenticated = false
                    },
                    onFailed = {
                        authStatus = "Authentication Failed"
                        isAuthenticated = false
                    }
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Biometric Authentication") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Fingerprint",
                modifier = Modifier.size(100.dp),
                tint = if (isAuthenticated)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = authStatus,
                style = MaterialTheme.typography.titleLarge,
                color = if (isAuthenticated)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(24.dp))

            when (biometricAvailability) {
                is BiometricAvailability.Available -> {
                    Button(
                        onClick = {
                            activity?.let {
                                biometricAuthenticator.authenticate(
                                    activity = it,
                                    onSuccess = {
                                        authStatus = "Authentication Successful!"
                                        isAuthenticated = true
                                    },
                                    onError = { error ->
                                        authStatus = "Error: $error"
                                        isAuthenticated = false
                                    },
                                    onFailed = {
                                        authStatus = "Authentication Failed"
                                        isAuthenticated = false
                                    }
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Retry Authentication")
                    }
                }
                is BiometricAvailability.NoHardware -> {
                    Text(
                        text = "No biometric hardware available",
                        color = MaterialTheme.colorScheme.error
                    )
                }
                is BiometricAvailability.HardwareUnavailable -> {
                    Text(
                        text = "Biometric hardware unavailable",
                        color = MaterialTheme.colorScheme.error
                    )
                }
                is BiometricAvailability.NoneEnrolled -> {
                    Text(
                        text = "No biometric credentials enrolled",
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Please enroll in device settings",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                else -> {
                    CircularProgressIndicator()
                }
            }

            if (isAuthenticated) {
                Spacer(modifier = Modifier.height(32.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Protected Content",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "This content is only visible after successful authentication.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}