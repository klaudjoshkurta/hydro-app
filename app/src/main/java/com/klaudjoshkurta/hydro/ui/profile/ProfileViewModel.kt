package com.klaudjoshkurta.hydro.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.hydro.di.ApplicationScope
import com.klaudjoshkurta.hydro.domain.usecases.ObserveUserProfileUseCase
import com.klaudjoshkurta.hydro.domain.usecases.UpdateAvatarColorUseCase
import com.klaudjoshkurta.hydro.domain.usecases.UpdateUserNameUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

internal data class ProfileUiState(
    val name: String = "",
    val avatarColor: AvatarColor = AvatarColor.Lavender,
    val photo: ProfilePhoto? = null,
    /** False until the profile and any saved sticker have been read. */
    val loaded: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class ProfileViewModel @Inject constructor(
    observeUserProfile: ObserveUserProfileUseCase,
    private val updateUserName: UpdateUserNameUseCase,
    private val updateAvatarColor: UpdateAvatarColorUseCase,
    private val avatarStickers: AvatarStickerCache,
    @param:ApplicationScope private val appScope: CoroutineScope,
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(
        observeUserProfile(),
        avatarStickers.version,
    ) { profile, _ -> profile }
        .mapLatest { profile ->
            ProfileUiState(
                name = profile.name,
                avatarColor = AvatarColor.fromName(profile.avatarColor),
                photo = avatarStickers.photoFor(profile.avatarPath),
                loaded = true,
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    /** Saves the edits. Runs in the app scope because the screen closes right away. */
    fun save(name: String, color: AvatarColor, photo: ProfilePhoto?) {
        val current = uiState.value
        appScope.launch {
            if (name != current.name) updateUserName(name)
            if (color != current.avatarColor) updateAvatarColor(color.name)
            if (photo !== current.photo) avatarStickers.save(photo)
        }
    }
}
