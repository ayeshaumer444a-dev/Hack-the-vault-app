package com.example.hackthevault.data.model

/**
 * VaultStatus represents the different states of the vault.
 * Sealed class use ki hai taake sirf yeh specific states hi possible hon.
 * Yeh type-safety provide karta hai - compiler ko pata hota hai ke kaunse states possible hain.
 */
sealed class VaultStatus {

    /**
     * INITIAL: Jab screen pehli baar open hoti hai
     * "System Initializing..." dikh raha hota hai
     */
    data object Initializing : VaultStatus()

    /**
     * READY: 2 seconds baad vault ready ho jata hai
     * "VAULT READY" dikh raha hota hai aur unlock button enable hota hai
     */
    data object Ready : VaultStatus()

    /**
     * VERIFYING: User ne unlock button dabaya hai
     * "Verifying..." dikh raha hota hai, button disabled hai
     */
    data object Verifying : VaultStatus()

    /**
     * GRANTED: Access mil gaya (random success)
     * "✅ Access Granted!" dikh raha hota hai
     */
    data object Granted : VaultStatus()

    /**
     * DENIED: Access nahi mila (random failure)
     * "❌ Access Denied!" dikh raha hota hai
     */
    data object Denied : VaultStatus()

    /**
     * LOCKED: 3 failed attempts ke baad vault lock ho gaya
     * "🚨 SECURITY LOCKED" dikh raha hota hai, button permanently disabled
     */
    data object Locked : VaultStatus()
}