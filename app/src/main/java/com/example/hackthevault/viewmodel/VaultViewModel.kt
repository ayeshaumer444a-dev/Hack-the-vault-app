package com.example.hackthevault.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hackthevault.data.model.VaultStatus
import com.example.hackthevault.data.model.VaultUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * VaultViewModel handles all business logic for the Vault screen.
 *
 * Responsibilities:
 * - Manage vault state (Initializing, Ready, Verifying, Granted, Denied, Locked)
 * - Handle unlock attempts
 * - Track failed attempts
 * - Lock vault after 3 failed attempts
 * - Provide state to UI via StateFlow
 *
 * MVVM Pattern:
 * - UI (VaultScreen) observes state from this ViewModel
 * - UI calls functions like initializeVault() and attemptUnlock()
 * - ViewModel updates state and UI automatically reflects changes
 */
class VaultViewModel : ViewModel() {

    /**
     * Private mutable state flow - sirf ViewModel ke andar modify hota hai
     * Initial state: Initializing (screen open hote hi yeh state hoti hai)
     */
    private val _uiState = MutableStateFlow(VaultUiState())

    /**
     * Public immutable state flow - UI observe karega isko
     * asStateFlow() se immutable ban jata hai (UI modify nahi kar sakti)
     */
    val uiState: StateFlow<VaultUiState> = _uiState.asStateFlow()

    /**
     * Initialize the vault - called when screen opens
     *
     * Flow:
     * 1. Start with "Initializing" state
     * 2. Wait 2 seconds (simulating system initialization)
     * 3. Change to "Ready" state
     * 4. Enable unlock button
     *
     * This function is called from UI using LaunchedEffect
     */
    fun initializeVault() {
        viewModelScope.launch {
            // Step 1: Set initial state
            _uiState.update { currentState ->
                currentState.copy(
                    status = VaultStatus.Initializing,
                    statusMessage = "System Initializing...",
                    statusEmoji = "🔐",
                    isLoading = true,
                    isUnlockButtonEnabled = false
                )
            }

            // Step 2: Wait 2 seconds (simulating initialization)
            delay(2000L) // 2000 milliseconds = 2 seconds

            // Step 3: Change to Ready state
            _uiState.update { currentState ->
                currentState.copy(
                    status = VaultStatus.Ready,
                    statusMessage = "VAULT READY",
                    statusEmoji = "🔓",
                    isLoading = false,
                    isUnlockButtonEnabled = true
                )
            }
        }
    }

    /**
     * Attempt to unlock the vault - called when user clicks unlock button
     *
     * Flow:
     * 1. Set state to "Verifying"
     * 2. Disable unlock button
     * 3. Show loading indicator
     * 4. Wait 2 seconds (simulating verification)
     * 5. Randomly decide: Access Granted or Access Denied
     * 6. If denied, increment failed attempts
     * 7. If 3 failed attempts, lock the vault
     * 8. Update UI with result
     *
     * This function is called from UI using rememberCoroutineScope
     */
    fun attemptUnlock() {
        viewModelScope.launch {
            // Step 1: Set verifying state
            _uiState.update { currentState ->
                currentState.copy(
                    status = VaultStatus.Verifying,
                    statusMessage = "Verifying...",
                    statusEmoji = "🔍",
                    isLoading = true,
                    isUnlockButtonEnabled = false
                )
            }

            // Step 2: Wait 2 seconds (simulating verification)
            delay(2000L)

            // Step 3: Randomly decide access (50% chance)
            val isAccessGranted = (0..1).random() == 1

            // Step 4: Update state based on result
            if (isAccessGranted) {
                // Access Granted
                _uiState.update { currentState ->
                    currentState.copy(
                        status = VaultStatus.Granted,
                        statusMessage = "Access Granted!",
                        statusEmoji = "✅",
                        isLoading = false,
                        isUnlockButtonEnabled = false
                    )
                }
            } else {
                // Access Denied
                val newFailedAttempts = _uiState.value.failedAttempts + 1

                // Check if vault should be locked (3 failed attempts)
                if (newFailedAttempts >= _uiState.value.maxAttempts) {
                    // Lock the vault
                    _uiState.update { currentState ->
                        currentState.copy(
                            status = VaultStatus.Locked,
                            statusMessage = "SECURITY LOCKED",
                            statusEmoji = "🚨",
                            failedAttempts = newFailedAttempts,
                            isLoading = false,
                            isUnlockButtonEnabled = false
                        )
                    }
                } else {
                    // Just denied, not locked yet
                    _uiState.update { currentState ->
                        currentState.copy(
                            status = VaultStatus.Denied,
                            statusMessage = "Access Denied!",
                            statusEmoji = "❌",
                            failedAttempts = newFailedAttempts,
                            isLoading = false,
                            isUnlockButtonEnabled = true
                        )
                    }
                }
            }
        }
    }

    /**
     * Reset the vault to initial state
     * Useful for testing or if user wants to try again
     *
     * Note: This is optional but helpful for testing
     */
    fun resetVault() {
        _uiState.value = VaultUiState()
        initializeVault()
    }

    /**
     * Get snackbar message based on current state
     * UI will use this to show appropriate snackbar
     */
    fun getSnackbarMessage(): String? {
        return when (_uiState.value.status) {
            VaultStatus.Granted -> "✅ Access Granted! Welcome to the vault."
            VaultStatus.Denied -> "❌ Access Denied! ${_uiState.value.remainingAttempts} attempts remaining."
            VaultStatus.Locked -> "🚨 SECURITY LOCKED! Too many failed attempts."
            else -> null
        }
    }
}