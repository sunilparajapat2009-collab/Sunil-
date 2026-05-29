package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val destination: String,
    val creatorName: String,
    val serviceCategory: String, // Photography, Reels, Drone, Guide, etc.
    val price: Double,
    val bookingTime: Long = System.currentTimeMillis(),
    val status: String, // PENDING, ONGOING, COMPLETED, CANCELLED
    val trackingOtp: String, // 4 digit verification code
    val rating: Float = 0f,
    val review: String = "",
    val paymentStatus: String = "PENDING", // PENDING, PAID
    val paymentMethod: String = "UPI"
)

@Entity(tableName = "creators")
data class CreatorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val role: String, // Photographer, Reel Operator, etc.
    val rating: Float = 4.8f,
    val level: String = "Gold", // Bronze, Silver, Gold, Platinum
    val badges: String = "Top Reel Creator, Fast Responder", // Comma-separated list
    val isOnline: Boolean = true,
    val aadhaarVerified: Boolean = true,
    val faceVerified: Boolean = true,
    val earnings: Double = 14500.0,
    val profileImageId: Int = 1 // Mock image resource index
)
