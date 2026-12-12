package com.example.luxeglow.domain.usecase

import com.example.luxeglow.domain.model.AppResult
import com.example.luxeglow.domain.model.User
import com.example.luxeglow.domain.model.UserRole
import com.example.luxeglow.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateUserRoleUseCaseTest {

    private class FakeAuthRepository(initialUsers: List<User>) : AuthRepository {
        private val users = MutableStateFlow(initialUsers)
        override fun observeCurrentUser(): Flow<User?> = MutableStateFlow(initialUsers.firstOrNull())
        override fun observeAllUsers(): Flow<List<User>> = users
        override suspend fun signInWithEmail(email: String, password: String) = AppResult.Error("Unused")
        override suspend fun signUpWithEmail(name: String, email: String, password: String) = AppResult.Error("Unused")
        override suspend fun signInDemoAsRole(role: UserRole) = AppResult.Error("Unused")
        override suspend fun signOut() {}
        override suspend fun updateUserRole(userId: String, newRole: UserRole): AppResult<Unit> {
            users.value = users.value.map { if (it.id == userId) it.copy(role = newRole) else it }
            return AppResult.Success(Unit)
        }
        override suspend fun toggleUserActive(userId: String, isActive: Boolean) = AppResult.Success(Unit)
    }

    @Test
    fun `cannot demote the last active admin`() = runTest {
        val admin = User("a1", "Maya", "maya@luxeglow.com", UserRole.ADMIN)
        val staff = User("s1", "Zoe", "zoe@luxeglow.com", UserRole.STAFF)
        val repo = FakeAuthRepository(listOf(admin, staff))
        val useCase = UpdateUserRoleUseCase(repo)

        val result = useCase(actor = admin, targetUserId = "a1", newRole = UserRole.STAFF)

        assertTrue(result is AppResult.Error)
    }

    @Test
    fun `admin can promote staff to admin`() = runTest {
        val admin = User("a1", "Maya", "maya@luxeglow.com", UserRole.ADMIN)
        val staff = User("s1", "Zoe", "zoe@luxeglow.com", UserRole.STAFF)
        val repo = FakeAuthRepository(listOf(admin, staff))
        val useCase = UpdateUserRoleUseCase(repo)

        val result = useCase(actor = admin, targetUserId = "s1", newRole = UserRole.ADMIN)

        assertTrue(result is AppResult.Success)
        val updatedRole = repo.observeAllUsers().first().first { it.id == "s1" }.role
        assertEquals(UserRole.ADMIN, updatedRole)
    }
}
