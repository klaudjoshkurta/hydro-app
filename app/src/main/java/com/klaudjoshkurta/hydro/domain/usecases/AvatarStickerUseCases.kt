package com.klaudjoshkurta.hydro.domain.usecases

import com.klaudjoshkurta.hydro.domain.repository.UserPreferencesRepository
import javax.inject.Inject

class SaveAvatarStickerUseCase @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) {
    /** Returns the path the sticker was saved to. */
    suspend operator fun invoke(png: ByteArray): String {
        require(png.isNotEmpty()) { "Sticker image is empty." }
        return userPreferencesRepository.saveAvatarSticker(png)
    }
}

class ClearAvatarStickerUseCase @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) {
    suspend operator fun invoke() {
        userPreferencesRepository.clearAvatarSticker()
    }
}

class LoadAvatarStickerUseCase @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) {
    suspend operator fun invoke(path: String): ByteArray? =
        userPreferencesRepository.readAvatarSticker(path)
}
