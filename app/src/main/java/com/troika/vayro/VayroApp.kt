package com.troika.vayro

import android.app.Application
import androidx.room.Room
import com.troika.vayro.data.AppRepository
import com.troika.vayro.data.SettingsStore
import com.troika.vayro.data.VayroDb

class VayroApp : Application() {
    val db: VayroDb by lazy { Room.databaseBuilder(this, VayroDb::class.java, "vayro.db").build() }
    val store: SettingsStore by lazy { SettingsStore(this) }
    val repo: AppRepository by lazy { AppRepository(this) }

    override fun onCreate() {
        super.onCreate()
        repo.refresh()
    }
}
