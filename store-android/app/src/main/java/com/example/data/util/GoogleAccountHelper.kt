package com.example.data.util

import android.accounts.Account
import android.accounts.AccountManager
import android.content.Context
import android.content.Intent

data class GoogleAccountItem(
    val email: String,
    val displayName: String,
    val isPrimary: Boolean = false,
    val avatarColorHex: Long = 0xFF4285F4
)

object GoogleAccountHelper {

    fun getDeviceGoogleAccounts(context: Context): List<GoogleAccountItem> {
        val list = mutableListOf<GoogleAccountItem>()
        val seenEmails = mutableSetOf<String>()

        // 1. Query AccountManager for com.google accounts on device
        try {
            val am = AccountManager.get(context)
            val googleAccounts: Array<Account> = am.getAccountsByType("com.google")
            for (acc in googleAccounts) {
                val email = acc.name.trim().lowercase()
                if (email.contains("@") && seenEmails.add(email)) {
                    val name = email.substringBefore("@")
                        .replace(".", " ")
                        .split(" ")
                        .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                    list.add(
                        GoogleAccountItem(
                            email = email,
                            displayName = name.ifBlank { "Google User" },
                            isPrimary = list.isEmpty()
                        )
                    )
                }
            }
        } catch (_: Throwable) {
            // Handled safely if permissions restricted
        }

        // 2. Query all accounts on device if any other email provider or general accounts
        try {
            val am = AccountManager.get(context)
            val allAccounts = am.accounts
            for (acc in allAccounts) {
                val email = acc.name.trim().lowercase()
                if (email.contains("@") && seenEmails.add(email)) {
                    if (acc.type.contains("google", ignoreCase = true) || email.endsWith("@gmail.com", ignoreCase = true)) {
                        val name = email.substringBefore("@")
                            .replace(".", " ")
                            .split(" ")
                            .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                        list.add(
                            GoogleAccountItem(
                                email = email,
                                displayName = name.ifBlank { "Google User" },
                                isPrimary = list.isEmpty()
                            )
                        )
                    }
                }
            }
        } catch (_: Throwable) {
            // Handled safely
        }

        // Palette colors for Google avatars
        val colors = listOf(0xFF4285F4L, 0xFF34A853L, 0xFFFBBC05L, 0xFFEA4335L, 0xFF8B5CF6L)
        return list.mapIndexed { index, item ->
            item.copy(avatarColorHex = colors[index % colors.size])
        }
    }

    fun createChooseAccountIntent(): Intent? {
        return try {
            AccountManager.newChooseAccountIntent(
                null,
                null,
                arrayOf("com.google"),
                null,
                null,
                null,
                null
            )
        } catch (_: Throwable) {
            null
        }
    }
}
