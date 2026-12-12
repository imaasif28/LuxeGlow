package com.example.luxeglow.data.repository

import android.content.Context
import com.example.luxeglow.data.local.DemoSeedData
import com.example.luxeglow.data.local.dao.UserDao
import com.example.luxeglow.data.local.entity.UserEntity
import com.example.luxeglow.data.mapper.toDomain
import com.example.luxeglow.data.remote.api.LuxeGlowApiService
import com.example.luxeglow.data.remote.dto.RoleUpdateRequest
import com.example.luxeglow.domain.model.AppResult
import com.example.luxeglow.domain.model.User
import com.example.luxeglow.domain.model.UserRole
import com.example.luxeglow.domain.repository.AuthRepository
import com.example.luxeglow.domain.repository.SettingsRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Supports both:
 * 1. Firebase Authentication (automatically active when google-services.json is configured)
 * 2. Local Room-backed Demo Mode (allows instant role switching between Admin, Staff, Customer)
 */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userDao: UserDao,
    private val apiService: LuxeGlowApiService,
    private val settingsRepository: SettingsRepository
) : AuthRepository {

    private val currentUserFlow = MutableStateFlow<User?>(null)

    private val isFirebaseAvailable: Boolean
        get() = FirebaseApp.getApps(context).isNotEmpty()

    private suspend fun ensureSeeded() {
        if (userDao.count() == 0) {
            userDao.upsertAll(DemoSeedData.users)
        }
    }

    override fun observeCurrentUser(): Flow<User?> = currentUserFlow.asStateFlow()

    override fun observeAllUsers(): Flow<List<User>> =
        userDao.observeAll()
            .onStart { ensureSeeded() }
            .map { list -> list.map { it.toDomain() } }

    override suspend fun signInWithEmail(email: String, password: String): AppResult<User> = runCatching {
        ensureSeeded()
        if (email.isBlank() || password.length < 6) {
            throw IllegalArgumentException("Enter a valid email and password (min 6 chars).")
        }
        if (isFirebaseAvailable) {
            val authResult = FirebaseAuth.getInstance()
                .signInWithEmailAndPassword(email.trim(), password)
                .await()
            val firebaseUser = authResult.user
                ?: throw IllegalStateException("Firebase returned null user")
            val existing = userDao.getByEmail(email.trim())
            val userEntity = existing ?: UserEntity(
                id = firebaseUser.uid,
                name = firebaseUser.displayName ?: email.substringBefore("@"),
                email = firebaseUser.email ?: email.trim(),
                role = UserRole.CUSTOMER.name,
                isActive = true
            )
            userDao.upsert(userEntity)
            userEntity.toDomain().also { currentUserFlow.value = it }
        } else {
            val localUser = userDao.getByEmail(email.trim())
                ?: throw IllegalStateException("Demo user not found. Try Demo Role Login below or Sign Up.")
            if (!localUser.isActive) {
                throw IllegalStateException("This account has been deactivated by an Admin.")
            }
            localUser.toDomain().also { currentUserFlow.value = it }
        }
    }.fold(
        onSuccess = { AppResult.Success(it) },
        onFailure = { AppResult.Error(it.message ?: "Sign in failed", it) }
    )

    override suspend fun signUpWithEmail(
        name: String,
        email: String,
        password: String
    ): AppResult<User> = runCatching {
        ensureSeeded()
        if (name.isBlank() || email.isBlank() || password.length < 6) {
            throw IllegalArgumentException("Name, email, and 6+ char password are required.")
        }
        val uid = if (isFirebaseAvailable) {
            val authResult = FirebaseAuth.getInstance()
                .createUserWithEmailAndPassword(email.trim(), password)
                .await()
            authResult.user?.uid ?: UUID.randomUUID().toString()
        } else {
            "user-${UUID.randomUUID().toString().take(8)}"
        }
        val newUser = UserEntity(
            id = uid,
            name = name.trim(),
            email = email.trim(),
            role = UserRole.CUSTOMER.name,
            isActive = true
        )
        userDao.upsert(newUser)
        newUser.toDomain().also { currentUserFlow.value = it }
    }.fold(
        onSuccess = { AppResult.Success(it) },
        onFailure = { AppResult.Error(it.message ?: "Sign up failed", it) }
    )

    override suspend fun signInDemoAsRole(role: UserRole): AppResult<User> = runCatching {
        ensureSeeded()
        val demoUser = DemoSeedData.users.first { it.role == role.name }
        val persisted = userDao.getById(demoUser.id) ?: demoUser.also { userDao.upsert(it) }
        persisted.toDomain().also { currentUserFlow.value = it }
    }.fold(
        onSuccess = { AppResult.Success(it) },
        onFailure = { AppResult.Error(it.message ?: "Demo login failed", it) }
    )

    override suspend fun signOut() {
        if (isFirebaseAvailable) {
            FirebaseAuth.getInstance().signOut()
        }
        currentUserFlow.value = null
    }

    override suspend fun updateUserRole(userId: String, newRole: UserRole): AppResult<Unit> = runCatching {
        ensureSeeded()
        if (settingsRepository.observeUseLiveApi().first()) {
            apiService.updateUserRole(userId, RoleUpdateRequest(newRole.name))
        }
        userDao.updateRole(userId, newRole.name)
        if (currentUserFlow.value?.id == userId) {
            currentUserFlow.value = currentUserFlow.value?.copy(role = newRole)
        }
    }.fold(
        onSuccess = { AppResult.Success(Unit) },
        onFailure = { AppResult.Error(it.message ?: "Failed to update role", it) }
    )

    override suspend fun toggleUserActive(userId: String, isActive: Boolean): AppResult<Unit> = runCatching {
        ensureSeeded()
        userDao.updateActive(userId, isActive)
    }.fold(
        onSuccess = { AppResult.Success(Unit) },
        onFailure = { AppResult.Error(it.message ?: "Failed to update user status", it) }
    )
}
