package com.example.luxeglow.presentation.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.luxeglow.domain.model.AppResult
import com.example.luxeglow.domain.model.User
import com.example.luxeglow.domain.model.UserRole
import com.example.luxeglow.domain.repository.AuthRepository
import com.example.luxeglow.domain.repository.SettingsRepository
import com.example.luxeglow.domain.usecase.UpdateUserRoleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UsersUiState(
    val users: List<User> = emptyList(),
    val useLiveApi: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class UsersViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val settingsRepository: SettingsRepository,
    private val updateUserRoleUseCase: UpdateUserRoleUseCase
) : ViewModel() {

    private val messageFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<UsersUiState> = combine(
        authRepository.observeAllUsers(),
        settingsRepository.observeUseLiveApi(),
        messageFlow
    ) { users, useLiveApi, message ->
        UsersUiState(
            users = users,
            useLiveApi = useLiveApi,
            message = message
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UsersUiState())

    fun changeRole(userId: String, newRole: UserRole) {
        viewModelScope.launch {
            val actor = authRepository.observeCurrentUser().first() ?: return@launch
            when (val result = updateUserRoleUseCase(actor, userId, newRole)) {
                is AppResult.Success -> messageFlow.value = "Updated role to ${newRole.displayName}"
                is AppResult.Error -> messageFlow.value = result.message
            }
        }
    }

    fun toggleActive(user: User) {
        viewModelScope.launch {
            authRepository.toggleUserActive(user.id, !user.isActive)
        }
    }

    fun setUseLiveApi(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setUseLiveApi(enabled)
        }
    }

    fun clearMessage() {
        messageFlow.value = null
    }
}
