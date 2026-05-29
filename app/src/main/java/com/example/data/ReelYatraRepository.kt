package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class ReelYatraRepository(private val dao: ReelYatraDao) {

    val allBookings: Flow<List<BookingEntity>> = dao.getAllBookings()
    val allCreators: Flow<List<CreatorEntity>> = dao.getAllCreators()

    suspend fun insertBooking(booking: BookingEntity): Long {
        return dao.insertBooking(booking)
    }

    suspend fun updateBookingStatus(id: Long, status: String) {
        dao.updateBookingStatus(id, status)
    }

    suspend fun submitReview(id: Long, rating: Float, review: String) {
        dao.submitReview(id, rating, review)
    }

    suspend fun completePayment(id: Long, method: String) {
        dao.completePayment(id, method)
    }

    suspend fun updateCreatorOnlineStatus(id: Long, isOnline: Boolean) {
        dao.updateCreatorOnlineStatus(id, isOnline)
    }

    suspend fun addCreatorEarnings(id: Long, amount: Double) {
        dao.addCreatorEarnings(id, amount)
    }

    suspend fun seedDatabaseIfEmpty() {
        // Seed default creators if none exist
        val creatorsList = dao.getAllCreators().first()
        if (creatorsList.isEmpty()) {
            val mockCreators = listOf(
                CreatorEntity(
                    id = 1,
                    name = "Aarav Sharma",
                    role = "Professional Photographer (Jaipur)",
                    rating = 4.9f,
                    level = "Platinum",
                    badges = "Top Photographer, Super Fast Responder",
                    isOnline = true,
                    aadhaarVerified = true,
                    faceVerified = true,
                    earnings = 28400.0,
                    profileImageId = 1
                ),
                CreatorEntity(
                    id = 2,
                    name = "Ishaan Verma",
                    role = "Drone Operator & Cine Reel Creator (Udaipur)",
                    rating = 4.8f,
                    level = "Gold",
                    badges = "Drone Specialist, Creative Director",
                    isOnline = true,
                    aadhaarVerified = true,
                    faceVerified = true,
                    earnings = 19500.0,
                    profileImageId = 2
                ),
                CreatorEntity(
                    id = 3,
                    name = "Priya Patel",
                    role = "Solo & Couple Shoot Specialist (Jaisalmer)",
                    rating = 4.7f,
                    level = "Silver",
                    badges = "Top Reel Creator, Local Expert",
                    isOnline = false,
                    aadhaarVerified = true,
                    faceVerified = true,
                    earnings = 8400.0,
                    profileImageId = 3
                ),
                CreatorEntity(
                    id = 4,
                    name = "Kabir Choudhary",
                    role = "Adventure & Sacred Vlogger (Rishikesh)",
                    rating = 4.9f,
                    level = "Platinum",
                    badges = "Top Guide, Cinematic Genius",
                    isOnline = true,
                    aadhaarVerified = true,
                    faceVerified = true,
                    earnings = 37200.0,
                    profileImageId = 4
                )
            )
            for (creator in mockCreators) {
                dao.insertCreator(creator)
            }

            // Seed a few completed/cancelled bookings for dashboard graphs
            val mockBookings = listOf(
                BookingEntity(
                    id = 101,
                    destination = "Hawa Mahal, Jaipur",
                    creatorName = "Aarav Sharma",
                    serviceCategory = "Photography",
                    price = 1200.0,
                    status = "COMPLETED",
                    trackingOtp = "4829",
                    rating = 5f,
                    review = "Aarav captured raw ethnic frames. Spectacular dynamic angles!",
                    paymentStatus = "PAID",
                    paymentMethod = "UPI"
                ),
                BookingEntity(
                    id = 102,
                    destination = "Lake Pichola, Udaipur",
                    creatorName = "Ishaan Verma",
                    serviceCategory = "Drone & Reels",
                    price = 2500.0,
                    status = "COMPLETED",
                    trackingOtp = "8412",
                    rating = 4f,
                    review = "Incredible drone flyovers during sunset. Truly Airbnb-level aesthetic.",
                    paymentStatus = "PAID",
                    paymentMethod = "Credit Card"
                ),
                BookingEntity(
                    id = 103,
                    destination = "Ghats, Rishikesh",
                    creatorName = "Kabir Choudhary",
                    serviceCategory = "Travel Vlogging",
                    price = 1800.0,
                    status = "PENDING",
                    trackingOtp = "1093",
                    rating = 0f,
                    review = "",
                    paymentStatus = "PENDING",
                    paymentMethod = "UPI"
                )
            )
            for (b in mockBookings) {
                dao.insertBooking(b)
            }
        }
    }
}
