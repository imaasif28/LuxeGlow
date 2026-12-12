package com.example.luxeglow.presentation.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.luxeglow.domain.model.User
import com.example.luxeglow.domain.repository.AuthRepository
import com.example.luxeglow.domain.repository.RestockAlertRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    restockAlertRepository: RestockAlertRepository
) : ViewModel() {

    val currentUser: StateFlow<User?> = authRepository.observeCurrentUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val unacknowledgedAlertCount: StateFlow<Int> = restockAlertRepository.observeUnacknowledgedCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun signOut() {
        viewModelScope.launch { authRepository.signOut() }
    }
}
