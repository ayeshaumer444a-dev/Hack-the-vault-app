package com.example.hackthevault

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.hackthevault.ui.screens.VaultScreen
import com.example.hackthevault.ui.theme.HackTheVaultTheme

/**
 * MainActivity - App ki main entry point
 *
 * Responsibilities:
 * - App launch hone par yeh activity start hoti hai
 * - Compose UI yahan set hoti hai (setContent)
 * - Theme yahan apply hota hai (HackTheVaultTheme)
 * - VaultScreen ko yahan call karte hain
 *
 * MVVM Pattern:
 * - MainActivity sirf UI setup karti hai
 * - Saara business logic VaultViewModel mein hai
 * - VaultScreen UI display karti hai
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Edge-to-edge display enable karna (modern Android look)
        // Status bar aur navigation bar transparent ho jati hai
        enableEdgeToEdge()

        // Compose UI set karna
        setContent {
            // Theme apply karna (dark theme default hai)
            HackTheVaultTheme(
                darkTheme = true // Vault ke liye dark theme best hai
            ) {
                // VaultScreen display karna
                VaultScreen()
            }
        }
    }
}