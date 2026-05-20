package com.riverrocks.landingresort.data.service

import com.riverrocks.landingresort.data.models.MembershipTier
import com.riverrocks.landingresort.data.models.ResortUser
import com.riverrocks.landingresort.data.models.StayStatus

data class RegistrationInput(
    val firstName: String,
    val lastName: String,
    val username: String,
    val email: String,
    val password: String,
    val passwordConfirm: String,
    val phoneNumber: String?,
    val accessCode: String?,
)

class PocketBaseAuthService {
    private var currentUser: ResortUser? = null

    suspend fun login(email: String, password: String): Result<ResortUser> {
        val normalizedEmail = email.trim().lowercase()
        return runCatching {
            require(normalizedEmail.isNotEmpty()) { "Email is required." }
            require(password.isNotEmpty()) { "Password is required." }
            sampleSignedInUser(
                id = "user_${System.currentTimeMillis()}",
                email = normalizedEmail,
                firstName = normalizedEmail.substringBefore("@").replaceFirstChar { it.uppercase() },
                lastName = "Guest",
                phone = "",
                accessCode = null,
            ).also { currentUser = it }
        }
    }

    suspend fun register(input: RegistrationInput): Result<ResortUser> {
        return runCatching {
            require(input.firstName.trim().isNotEmpty()) { "First name is required." }
            require(input.lastName.trim().isNotEmpty()) { "Last name is required." }
            require(input.username.trim().isNotEmpty()) { "Username is required." }
            require(input.email.trim().isNotEmpty()) { "Email is required." }
            require(input.password == input.passwordConfirm) { "Passwords do not match." }

            sampleSignedInUser(
                id = "user_${System.currentTimeMillis()}",
                email = input.email.trim().lowercase(),
                firstName = input.firstName.trim(),
                lastName = input.lastName.trim(),
                phone = input.phoneNumber.orEmpty(),
                accessCode = input.accessCode,
            ).also { currentUser = it }
        }
    }

    suspend fun deleteAccount(userId: String): Result<Unit> {
        return runCatching {
            if (currentUser?.id == userId) {
                currentUser = null
            }
        }
    }

    fun logout() {
        currentUser = null
    }

    fun getCurrentUser(): ResortUser? = currentUser

    private fun sampleSignedInUser(
        id: String,
        email: String,
        firstName: String,
        lastName: String,
        phone: String,
        accessCode: String?,
    ): ResortUser {
        return ResortUser(
            id = id,
            firstName = firstName,
            lastName = lastName,
            email = email,
            phone = phone,
            membershipTier = MembershipTier.VOYAGER,
            stayStatus = StayStatus.CHECKED_IN,
            gateAccessCode = accessCode,
            resortPassDiscountPercent = 20,
            resortPassGuestPasses = 4,
        )
    }
}
