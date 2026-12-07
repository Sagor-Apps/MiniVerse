package com.miniverse.games

import android.app.Application
import com.miniverse.games.core.di.AppContainer

class MiniVerseApplication : Application() {
    val appContainer: AppContainer by lazy(LazyThreadSafetyMode.NONE) {
        AppContainer(this)
    }

    override fun onTerminate() {
        appContainer.soundManager.release()
        super.onTerminate()
    }
}
