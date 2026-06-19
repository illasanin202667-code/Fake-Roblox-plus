package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val passwordHash: String,
    val age: Int,
    val tier: String, // "KIDS", "SELECT", "VERIFY"
    val robux: Int = 0,
    val isPremium: Boolean = false,
    val isBlocked: Boolean = false,
    
    // Avatar customization settings
    val torsoColorHex: String = "#3080ff", // Classic Roblox blue
    val limbColorHex: String = "#e0e0e0",  // Light gray
    val faceStyle: String = "SMILE",       // "SMILE", "COOL", "CAT", "DERP"
    val hairStyle: String = "SPIKY",       // "NONE", "SPIKY", "BEAUTIFUL", "BLOCKY"
    val headAccessory: String = "NONE",    // "NONE", "FEDORA", "VALKYRIE", "DOMINUS"
    val shirtStyle: String = "CLASSIC",    // "CLASSIC", "HOODIE", "T_SHIRT", "TUXEDO"
    val pantsStyle: String = "JEANS",      // "JEANS", "SHORTS", "CARGO", "ROBCO"
    val bodyType: String = "R6",           // "R6" (blocky) or "R15" (smooth joints)
    
    // Virtual purchases / Gamepasses
    val hasSpeedCoil: Boolean = false,
    val hasGravityCoil: Boolean = false,
    val hasVipPass: Boolean = false
)
