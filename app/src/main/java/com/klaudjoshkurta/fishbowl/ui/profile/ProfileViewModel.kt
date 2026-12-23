package com.klaudjoshkurta.fishbowl.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.fishbowl.di.ApplicationScope
import com.klaudjoshkurta.fishbowl.domain.usecases.ObserveUserProfileUseCase
import com.klaudjoshkurta.fishbowl.domain.usecases.UpdateAvatarColorUseCase
import com.klaudjoshkurta.fishbowl.domain.usecases.UpdateUserNameUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

internal data class ProfileUiState(
    val name: String = "",
    val avatarColor: AvatarColor = AvatarColor.Lavender,
    val avatarSeed: String = "Fishbowl",
    /** False until the profile has been read. */
    val loaded: Boolean = false,
)

@HiltViewModel
internal class ProfileViewModel @Inject constructor(
    observeUserProfile: ObserveUserProfileUseCase,
    private val updateUserName: UpdateUserNameUseCase,
    private val updateAvatarColor: UpdateAvatarColorUseCase,
    private val preferences: com.klaudjoshkurta.fishbowl.domain.repository.UserPreferencesRepository,
    @param:ApplicationScope private val appScope: CoroutineScope,
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = observeUserProfile()
        .map { profile ->
            ProfileUiState(
                name = profile.name,
                avatarColor = AvatarColor.fromName(profile.avatarColor),
                avatarSeed = profile.avatarSeed,
                loaded = true,
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    /** Saves the edits. Runs in the app scope because the screen closes right away. */
    fun save(name: String, color: AvatarColor, seed: String) {
        val current = uiState.value
        appScope.launch {
            if (name != current.name) updateUserName(name)
            if (color != current.avatarColor) updateAvatarColor(color.name)
            if (seed != current.avatarSeed) preferences.updateAvatarSeed(seed)
        }
    }
}
