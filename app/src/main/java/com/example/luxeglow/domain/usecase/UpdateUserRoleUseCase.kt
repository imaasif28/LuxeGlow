package com.example.luxeglow.domain.usecase

import com.example.luxeglow.domain.model.AppResult
import com.example.luxeglow.domain.model.User
import com.example.luxeglow.domain.model.UserRole
import com.example.luxeglow.domain.repository.AuthRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class UpdateUserRoleUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        actor: User,
        targetUserId: String,
        newRole: UserRole
    ): AppResult<Unit> {
        if (!actor.role.canManageUsers) {
            return AppResult.Error("Only Admin/Manager can manage user roles.")
        }
        val allUsers = authRepository.observeAllUsers().first()
        val target = allUsers.find { it.id == targetUserId }
            ?: return AppResult.Error("User not found.")

        if (target.role == UserRole.ADMIN && newRole != UserRole.ADMIN) {
            val adminCount = allUsers.count { it.role == UserRole.ADMIN && it.isActive }
            if (adminCount <= 1) {
                return AppResult.Error("Cannot demote the last active Admin.")
            }
        }
        return authRepository.updateUserRole(targetUserId, newRole)
    }
}
