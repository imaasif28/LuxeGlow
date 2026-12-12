package com.example.luxeglow.domain.repository

import com.example.luxeglow.domain.model.AppResult
import com.example.luxeglow.domain.model.User
import com.example.luxeglow.domain.model.UserRole
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observeCurrentUser(): Flow<User?>
    fun observeAllUsers(): Flow<List<User>>
    suspend fun signInWithEmail(email: String, password: String): AppResult<User>
    suspend fun signUpWithEmail(name: String, email: String, password: String): AppResult<User>
    suspend fun signInDemoAsRole(role: UserRole): AppResult<User>
    suspend fun signOut()
    suspend fun updateUserRole(userId: String, newRole: UserRole): AppResult<Unit>
    suspend fun toggleUserActive(userId: String, isActive: Boolean): AppResult<Unit>
}
