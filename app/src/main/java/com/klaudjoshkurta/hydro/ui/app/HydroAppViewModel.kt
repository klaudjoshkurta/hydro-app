package com.klaudjoshkurta.hydro.ui.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavKey
import com.klaudjoshkurta.hydro.domain.usecases.ObserveUserProfileUseCase
import com.klaudjoshkurta.hydro.ui.navigation.HomeRoute
import com.klaudjoshkurta.hydro.ui.navigation.OnboardingRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HydroAppViewModel @Inject constructor(
    private val observeUserProfile: ObserveUserProfileUseCase,
) : ViewModel() {

    private val _startDestination = MutableStateFlow<NavKey?>(null)
    val startDestination: StateFlow<NavKey?> = _startDestination.asStateFlow()

    init {
        viewModelScope.launch {
            val profile = observeUserProfile().first()
            _startDestination.value = if (profile.onboardingCompleted) {
                HomeRoute
            } else {
                OnboardingRoute
            }
        }
    }
}