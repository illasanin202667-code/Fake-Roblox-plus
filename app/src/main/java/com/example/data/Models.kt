package com.example.data

sealed class Screen {
    object AgeCheck : Screen()
    object LoginRegistration : Screen()
    object AvatarCreator : Screen()
    object Dashboard : Screen()
    data class PlaceActive(val id: String) : Screen()
}

enum class RobloxTier(val label: String, val ageRange: String, val hasChat: Boolean, val hasVoice: Boolean) {
    KIDS("Roblox Kids", "5-8 yrs", hasChat = false, hasVoice = false),
    SELECT("Roblox Select", "9-17 yrs", hasChat = true, hasVoice = false),
    VERIFY("Roblox Verify 18+", "18+ yrs", hasChat = true, hasVoice = true)
}

data class PlayPlace(
    val id: String,
    val name: String,
    val description: String,
    val imageUrl: String, // Or design identifier
    val iconName: String,
    val colorHex: String,
    val coinsToReward: Int = 15,
    val speedMultiplier: Float = 1.0f
)

data class ChatMessage(
    val sender: String,
    val text: String,
    val isUser: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
    val isVoiceActive: Boolean = false // Voice indicator for Roblox Verify
)

data class ShopItem(
    val id: String,
    val name: String,
    val type: String, // "HAT", "GAMEPASS"
    val price: Int,
    val description: String,
    val valueCode: String // e.g. "DOMINUS", "SPEED_COIL", etc.
)
