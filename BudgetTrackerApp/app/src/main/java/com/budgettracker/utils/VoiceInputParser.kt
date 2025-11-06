package com.budgettracker.utils

import com.budgettracker.data.Expense
import java.util.regex.Pattern

object VoiceInputParser {
    // Common categories
    private val categories = mapOf(
        "food" to listOf("food", "lunch", "dinner", "breakfast", "meal", "restaurant", "eat"),
        "transport" to listOf("transport", "taxi", "uber", "bus", "train", "gas", "fuel"),
        "shopping" to listOf("shopping", "clothes", "shop", "store"),
        "entertainment" to listOf("entertainment", "movie", "game", "fun", "cinema"),
        "groceries" to listOf("grocery", "groceries", "supermarket"),
        "utilities" to listOf("utility", "utilities", "bill", "electric", "water", "internet"),
        "health" to listOf("health", "doctor", "medicine", "pharmacy", "medical"),
        "coffee" to listOf("coffee", "cafe", "starbucks"),
        "other" to listOf()
    )

    /**
     * Parse voice input and extract expense details
     * Expected formats:
     * - "coffee 5 dollars"
     * - "lunch 20 bucks food"
     * - "taxi ride 15"
     * - "spent 30 on groceries"
     */
    fun parseVoiceInput(input: String): Expense? {
        val normalizedInput = input.lowercase().trim()

        // Extract amount (look for numbers with optional decimal points)
        val amountPattern = Pattern.compile("\\b(\\d+(?:\\.\\d{1,2})?)\\b")
        val amountMatcher = amountPattern.matcher(normalizedInput)

        var amount = 0.0
        if (amountMatcher.find()) {
            amount = amountMatcher.group(1)?.toDoubleOrNull() ?: 0.0
        }

        if (amount <= 0.0) {
            return null // Invalid amount
        }

        // Detect category from keywords
        var detectedCategory = "Other"
        for ((category, keywords) in categories) {
            if (keywords.any { normalizedInput.contains(it) }) {
                detectedCategory = category.replaceFirstChar { it.uppercase() }
                break
            }
        }

        // Extract description (everything before the amount or first keyword)
        var description = normalizedInput
            .replace(Regex("\\b\\d+(?:\\.\\d{1,2})?\\b"), "") // Remove amount
            .replace(Regex("\\b(dollars?|bucks?|usd|\\$)\\b"), "") // Remove currency words
            .replace(Regex("\\b(on|for|spent|paid)\\b"), "") // Remove common prepositions
            .trim()

        // If description is empty, use category as description
        if (description.isEmpty()) {
            description = detectedCategory
        }

        return Expense(
            amount = amount,
            category = detectedCategory,
            description = description.replaceFirstChar { it.uppercase() },
            date = System.currentTimeMillis()
        )
    }

    /**
     * Format amount to currency string
     */
    fun formatAmount(amount: Double): String {
        return String.format("$%.2f", amount)
    }
}
