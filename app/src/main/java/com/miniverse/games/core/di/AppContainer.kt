package com.miniverse.games.core.di

import android.content.Context
import com.miniverse.games.core.audio.SoundManager
import com.miniverse.games.core.data.ScoreRepository

/**
 * Lightweight manual dependency container scoped to the application lifecycle.
 */
class AppContainer(context: Context) {
    val scoreRepository: ScoreRepository = ScoreRepository(context)
    val soundManager: SoundManager = SoundManager(context)
}
