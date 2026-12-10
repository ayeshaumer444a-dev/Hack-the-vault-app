package com.example.hackthevault.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hackthevault.data.model.VaultStatus
import com.example.hackthevault.data.model.VaultUiState
import com.example.hackthevault.viewmodel.VaultViewModel
import kotlinx.coroutines.launch

@Composable
fun VaultScreen(
    viewModel: VaultViewModel = viewModel()
) {
    // Compose State - ViewModel se state observe karna
    val uiState by viewModel.uiState.collectAsState()

    // SnackbarHostState - Temporary messages dikhane ke liye
    val snackbarHostState = remember { SnackbarHostState() }

    // rememberCoroutineScope - Button clicks ke liye coroutine scope
    val coroutineScope = rememberCoroutineScope()

    // LaunchedEffect - Initial vault initialization
    LaunchedEffect(Unit) {
        viewModel.initializeVault()
    }

    // Snackbar messages show karne ke liye
    LaunchedEffect(uiState.status) {
        val message = viewModel.getSnackbarMessage()
        if (message != null) {
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Spacer(modifier = Modifier.height(32.dp))

                VaultTitleSection(status = uiState.status)

                Spacer(modifier = Modifier.height(32.dp))

                VaultStatusCard(uiState = uiState)

                Spacer(modifier = Modifier.height(24.dp))

                AnimatedVisibility(
                    visible = uiState.isLoading,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    VaultLoadingIndicator()
                }

                Spacer(modifier = Modifier.height(24.dp))

                VaultUnlockButton(
                    isEnabled = uiState.isUnlockButtonEnabled,
                    isLocked = uiState.isLocked,
                    onUnlockClick = {
                        coroutineScope.launch {
                            viewModel.attemptUnlock()
                        }
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                if (uiState.failedAttempts > 0 && !uiState.isLocked) {
                    FailedAttemptsCounter(
                        failedAttempts = uiState.failedAttempts,
                        maxAttempts = uiState.maxAttempts
                    )
                }

                AnimatedVisibility(
                    visible = uiState.isLocked,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    SecurityLockedWarning()
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = " Secure Vault System v1.0",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun VaultTitleSection(status: VaultStatus) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val icon = when (status) {
            VaultStatus.Initializing, VaultStatus.Verifying -> Icons.Filled.Lock
            VaultStatus.Ready, VaultStatus.Granted -> Icons.Filled.LockOpen
            VaultStatus.Denied -> Icons.Filled.Warning
            VaultStatus.Locked -> Icons.Filled.Security
        }

        val iconColor = when (status) {
            VaultStatus.Initializing, VaultStatus.Verifying -> MaterialTheme.colorScheme.primary
            VaultStatus.Ready, VaultStatus.Granted -> MaterialTheme.colorScheme.primary
            VaultStatus.Denied -> MaterialTheme.colorScheme.error
            VaultStatus.Locked -> MaterialTheme.colorScheme.error
        }

        Icon(
            imageVector = icon,
            contentDescription = "Vault Icon",
            modifier = Modifier.size(64.dp),
            tint = iconColor
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "SECURE VAULT",
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth(0.3f)
                .height(2.dp)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            MaterialTheme.colorScheme.primary,
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

@Composable
private fun VaultStatusCard(uiState: VaultUiState) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = uiState.statusEmoji,
                fontSize = 48.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = uiState.statusMessage,
                style = MaterialTheme.typography.headlineMedium,
                color = when (uiState.status) {
                    VaultStatus.Granted -> MaterialTheme.colorScheme.primary
                    VaultStatus.Denied, VaultStatus.Locked -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.onSurface
                },
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            when (uiState.status) {
                VaultStatus.Initializing -> {
                    Text(
                        text = "Please wait while the system initializes...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
                VaultStatus.Ready -> {
                    Text(
                        text = "System ready. You may attempt to unlock.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
                VaultStatus.Verifying -> {
                    Text(
                        text = "Verifying credentials...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
                VaultStatus.Granted -> {
                    Text(
                        text = "Welcome! Vault is now open.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                }
                VaultStatus.Denied -> {
                    Text(
                        text = "Invalid credentials. Please try again.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
                VaultStatus.Locked -> {
                    Text(
                        text = "Maximum attempts exceeded.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun VaultLoadingIndicator() {
    val infiniteTransition = rememberInfiniteTransition(label = "loading")

    // CORRECTION: animateFloatAsState ki jagah animateFloat use hoga
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,        // ✅ Yeh add karo
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier
                .size(24.dp)
                .alpha(alpha),
            color = MaterialTheme.colorScheme.primary,
            strokeWidth = 2.dp
        )

        Spacer(modifier = Modifier.size(12.dp))

        Text(
            text = "Processing...",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun VaultUnlockButton(
    isEnabled: Boolean,
    isLocked: Boolean,
    onUnlockClick: () -> Unit
) {
    Button(
        onClick = onUnlockClick,
        enabled = isEnabled && !isLocked,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 4.dp,
            pressedElevation = 2.dp,
            disabledElevation = 0.dp
        )
    ) {
        Icon(
            imageVector = if (isLocked) Icons.Filled.Security else Icons.Filled.LockOpen,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )

        Spacer(modifier = Modifier.size(8.dp))

        Text(
            text = when {
                isLocked -> "SECURITY LOCKED"
                !isEnabled -> "PROCESSING..."
                else -> "ATTEMPT UNLOCK"
            },
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}

@Composable
private fun FailedAttemptsCounter(failedAttempts: Int, maxAttempts: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.size(8.dp))

                Text(
                    text = "Failed Attempts",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Medium
                )
            }

            Text(
                text = "$failedAttempts / $maxAttempts",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SecurityLockedWarning() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Filled.Security,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(48.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "🚨 SECURITY LOCKED",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Maximum failed attempts exceeded.\nVault has been permanently locked.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                textAlign = TextAlign.Center
            )
        }
    }
}