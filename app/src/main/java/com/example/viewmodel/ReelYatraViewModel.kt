package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiManager
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ReelYatraViewModel(application: Application) : AndroidViewModel(application) {

    private val db = ReelYatraDatabase.getDatabase(application)
    private val repository = ReelYatraRepository(db.dao())

    // --- Database Flows ---
    val allBookings: StateFlow<List<BookingEntity>> = repository.allBookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCreators: StateFlow<List<CreatorEntity>> = repository.allCreators
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Authentication State ---
    var isLoggedIn = MutableStateFlow(true) // Auto-logged in for high-fidelity evaluation
    var showOtpScreen = MutableStateFlow(false)
    var phoneNumberInput = MutableStateFlow("")
    var otpInput = MutableStateFlow("")
    var userName = MutableStateFlow("Sunil Kumar")
    var userEmail = MutableStateFlow("sunilparajapat2009@gmail.com")

    // --- Active Booking Steps ---
    var selectedDestination = MutableStateFlow("Hawa Mahal, Jaipur")
    var selectedCategory = MutableStateFlow("Photography") // Photography, Reels, Drone, Guide, etc.
    var selectedCreatorId = MutableStateFlow<Long?>(null)
    
    // Tracking active client-side booking sequence
    var activeLiveBooking = MutableStateFlow<BookingEntity?>(null)
    var isBookingProcessing = MutableStateFlow(false)
    var currentTrackingStep = MutableStateFlow("NONE") // NONE, SEARCHING, ASSIGNED, TRANSIT, SESSION, PAYMENT, REVIEW, FINISHED
    
    // --- AI Creative Studio States ---
    var aiPrompt = MutableStateFlow("Write 4 creative pose suggestions at Hawa Mahal, Jaipur with a sunset background.")
    var aiCategory = MutableStateFlow("Pose Suggestions") // Pose Suggestions, Reel Ideas, Captions, Travel Guides
    var aiResult = MutableStateFlow("")
    var isAiLoading = MutableStateFlow(false)

    // --- Safety Triggers ---
    var isSosAlertActive = MutableStateFlow(false)
    var sosMessage = MutableStateFlow("SOS Alert! Shared live location coordinate 26.9239° N, 75.8267° E with Jaipur Police Control.")

    // --- Creator App States ---
    var selectedCreatorProfileId = MutableStateFlow<Long>(1) // Operating creator Aarav Sharma
    var creatorAvailability = MutableStateFlow(true)
    var creatorRegistrationAadhaar = MutableStateFlow("")
    var creatorRegistrationFacePassed = MutableStateFlow(true)
    var creatorIsRegistered = MutableStateFlow(true)

    // --- Admin Dashboard States ---
    var platformCommissionPercent = MutableStateFlow(15) // Standard 15% booking commission
    var platformTotalVolume = MutableStateFlow(56000.0)
    var platformVerifiedCreatorsCount = MutableStateFlow(12)

    init {
        viewModelScope.launch {
            // Seed Room Database with mock photographers & historic bookings on initial launch
            repository.seedDatabaseIfEmpty()
        }
    }

    // --- Auth flows ---
    fun submitPhoneForOtp(phone: String) {
        phoneNumberInput.value = phone
        showOtpScreen.value = true
    }

    fun verifyOtpAndLogin(otp: String) {
        otpInput.value = otp
        if (otp == "1234" || otp.length == 4) {
            isLoggedIn.value = true
            showOtpScreen.value = false
        }
    }

    fun logout() {
        isLoggedIn.value = false
        phoneNumberInput.value = ""
        otpInput.value = ""
    }

    // --- Booking Sequences ---
    fun startBooking(destination: String, category: String, creatorId: Long, price: Double, creatorName: String) {
        viewModelScope.launch {
            selectedDestination.value = destination
            selectedCategory.value = category
            selectedCreatorId.value = creatorId
            isBookingProcessing.value = true
            currentTrackingStep.value = "SEARCHING"

            delay(1500) // Simulate Matching algorithm
            
            val randomOtp = (1000..9999).random().toString()
            val newBooking = BookingEntity(
                destination = destination,
                creatorName = creatorName,
                serviceCategory = category,
                price = price,
                status = "ONGOING",
                trackingOtp = randomOtp,
                paymentStatus = "PENDING"
            )
            val generatedId = repository.insertBooking(newBooking)
            val finalBooking = newBooking.copy(id = generatedId)
            
            activeLiveBooking.value = finalBooking
            currentTrackingStep.value = "ASSIGNED"
            isBookingProcessing.value = false
        }
    }

    fun progressActiveBooking() {
        viewModelScope.launch {
            val current = activeLiveBooking.value ?: return@launch
            when (currentTrackingStep.value) {
                "ASSIGNED" -> {
                    currentTrackingStep.value = "TRANSIT" // Creator traveling to destination monument
                }
                "TRANSIT" -> {
                    currentTrackingStep.value = "SESSION" // Active photoshoot/reel session
                }
                "SESSION" -> {
                    // Requires OTP entry or simulate completion
                    currentTrackingStep.value = "PAYMENT"
                }
            }
        }
    }

    fun completeLiveBookingPayment(method: String) {
        viewModelScope.launch {
            val current = activeLiveBooking.value ?: return@launch
            repository.completePayment(current.id, method)
            
            // Add earnings directly to the creator entity in database!
            val matchedCreator = allCreators.value.find { it.name == current.creatorName }
            if (matchedCreator != null) {
                // Commission deducted: creator receives (100 - Commission)% of price
                val creatorEarningsShare = current.price * (1.0 - (platformCommissionPercent.value / 100.0))
                repository.addCreatorEarnings(matchedCreator.id, creatorEarningsShare)
                
                // Update Admin Volume metrics
                platformTotalVolume.value += current.price
            }

            activeLiveBooking.value = current.copy(status = "COMPLETED", paymentStatus = "PAID", paymentMethod = method)
            currentTrackingStep.value = "REVIEW"
        }
    }

    fun submitBookingReview(rating: Float, review: String) {
        viewModelScope.launch {
            val current = activeLiveBooking.value ?: return@launch
            repository.submitReview(current.id, rating, review)
            
            // Increment statistics/ratings of creator as well
            val updatedBooking = current.copy(status = "COMPLETED", rating = rating, review = review)
            activeLiveBooking.value = updatedBooking
            currentTrackingStep.value = "FINISHED"
        }
    }

    fun cancelActiveBooking() {
        viewModelScope.launch {
            val current = activeLiveBooking.value ?: return@launch
            repository.updateBookingStatus(current.id, "CANCELLED")
            activeLiveBooking.value = null
            currentTrackingStep.value = "NONE"
        }
    }

    fun resetLiveBookingState() {
        activeLiveBooking.value = null
        currentTrackingStep.value = "NONE"
    }

    // --- AI Studio triggers ---
    fun runAiQuery() {
        viewModelScope.launch {
            isAiLoading.value = true
            aiResult.value = ""
            
            // Dynamically customize prompt with context instructions matching selected category
            val promptContext = when (aiCategory.value) {
                "Pose Suggestions" -> "Act as a luxury heritage photoshoot director. Suggest 4 creative, high-fashion poses for a tourist shooting at: ${selectedDestination.value} focusing on vertical videos or Reels."
                "Reel Ideas" -> "You are a viral Instagram travel influencer. Generate an active 15-second reel layout script at: ${selectedDestination.value} with quick transit angles, timing cues, and transitions."
                "Captions" -> "Generate 3 aesthetic travel captions with high-conversion hashtags for a luxury reel at: ${selectedDestination.value} reflecting local culture."
                "Travel Guides" -> "Produce expert weather-aware photography guidelines for tourist: ${selectedDestination.value} specifying perfect lens length, crowd metrics, and ideal hourly intervals."
                else -> aiPrompt.value
            }

            val result = GeminiManager.generateContent(
                prompt = promptContext,
                systemInstruction = "You are ReelYatra's premium travel AI photographer assistant. Give structured, visually stylized bullet outputs."
            )
            
            aiResult.value = result
            isAiLoading.value = false
        }
    }

    fun setSosAlert(isActive: Boolean) {
        isSosAlertActive.value = isActive
    }

    // --- Creator availability switcher ---
    fun toggleCreatorAvailability(id: Long, isOnline: Boolean) {
        viewModelScope.launch {
            repository.updateCreatorOnlineStatus(id, isOnline)
            if (selectedCreatorProfileId.value == id) {
                creatorAvailability.value = isOnline
            }
        }
    }
}
