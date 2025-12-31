package com.pixelpocket.app.core.util

import java.text.NumberFormat
import java.util.Locale

object CurrencyUtils {
    
    private val indonesianLocale = Locale("id", "ID")
    private val currencyFormat = NumberFormat.getCurrencyInstance(indonesianLocale).apply {
        maximumFractionDigits = 0
    }
    
    fun formatRupiah(amount: Long): String {
        return currencyFormat.format(amount)
    }
    
    fun formatRupiahShort(amount: Long): String {
        return when {
            amount >= 1_000_000_000 -> "Rp ${amount / 1_000_000_000}M"
            amount >= 1_000_000 -> "Rp ${amount / 1_000_000}Jt"
            amount >= 1_000 -> "Rp ${amount / 1_000}K"
            else -> formatRupiah(amount)
        }
    }
    
    fun formatRupiahCompact(amount: Long): String {
        val absAmount = kotlin.math.abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            absAmount >= 1_000_000_000 -> "${sign}Rp ${String.format("%.1f", absAmount / 1_000_000_000.0)}M"
            absAmount >= 1_000_000 -> "${sign}Rp ${String.format("%.1f", absAmount / 1_000_000.0)}Jt"
            absAmount >= 1_000 -> "${sign}Rp ${String.format("%.0f", absAmount / 1_000.0)}rb"
            else -> "${sign}${formatRupiah(absAmount)}"
        }
    }
    
    fun parseRupiah(input: String): Long? {
        val cleanInput = input
            .replace("Rp", "")
            .replace(".", "")
            .replace(",", "")
            .replace(" ", "")
            .trim()
        
        return cleanInput.toLongOrNull()
    }
}
