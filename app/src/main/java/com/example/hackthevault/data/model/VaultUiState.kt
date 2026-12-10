package com.example.hackthevault.data.model

/**
 * VaultUiState represents the complete state of the Vault screen.
 * Yeh data class hai kyunki isme multiple properties hain jo ek sath change hoti hain.
 * ViewModel is state ko observe karega aur UI ko update karega.
 */
data class VaultUiState(
    /**
     * Current status of the vault
     * Default: Initializing (screen open hote hi yeh state hoti hai)
     */
    val status: VaultStatus = VaultStatus.Initializing,

    /**
     * Number of failed unlock attempts
     * 3 attempts ke baad vault lock ho jata hai
     */
    val failedAttempts: Int = 0,

    /**
     * Maximum allowed failed attempts before locking
     */
    val maxAttempts: Int = 3,

    /**
     * Status message to display on screen
     * Jaise "System Initializing...", "VAULT READY", etc.
     */
    val statusMessage: String = "System Initializing...",

    /**
     * Whether the unlock button should be enabled
     * Button sirf "Ready" state mein enable hota hai
     */
    val isUnlockButtonEnabled: Boolean = false,

    /**
     * Whether to show a loading indicator
     * "Initializing" aur "Verifying" states mein loading dikhani hai
     */
    val isLoading: Boolean = true,

    /**
     * Emoji/icon to display with the status
     * Jaise 🔐, 🔓, 🔍, ✅, ❌, 🚨
     */
    val statusEmoji: String = "🔐"
) {
    /**
     * Helper property: Check if vault is locked
     */
    val isLocked: Boolean
        get() = status == VaultStatus.Locked

    /**
     * Helper property: Check if vault is in success state
     */
    val isSuccess: Boolean
        get() = status == VaultStatus.Granted

    /**
     * Helper property: Check if vault is in denied state
     */
    val isDenied: Boolean
        get() = status == VaultStatus.Denied

    /**
     * Helper property: Remaining attempts before lock
     */
    val remainingAttempts: Int
        get() = maxAttempts - failedAttempts
}