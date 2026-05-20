package com.riverrocks.landingresort.data.service

import com.riverrocks.landingresort.data.models.ResortUserType
import com.riverrocks.landingresort.data.models.User

class PocketBaseAuthService {
    private var currentUser: User? = null

    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val user = User(
                id = "user_${System.currentTimeMillis()}",
                username = email.substringBefore("@"),
                email = email,
                firstName = email.substringBefore("@").replaceFirstChar { it.uppercase() },
                lastName = "Guest",
                phoneNumber = "",
                accessCode = "",
                userType = ResortUserType.GUEST
            )
            currentUser = user
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(name: String, email: String, password: String): Result<User> {
        return try {
            val nameParts = name.split(" ", limit = 2)
            val user = User(
                id = "user_${System.currentTimeMillis()}",
                username = email.substringBefore("@"),
                email = email,
                firstName = nameParts.getOrElse(0) { email.substringBefore("@") },
                lastName = nameParts.getOrElse(1) { "Guest" },
                phoneNumber = "",
                accessCode = "",
                userType = ResortUserType.GUEST
            )
            currentUser = user
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        currentUser = null
    }

    fun isAuthenticated(): Boolean = currentUser != null

    fun getCurrentUser(): User? = currentUser

    suspend fun refreshSession(): Result<Boolean> {
        return Result.success(currentUser != null)
    }
}