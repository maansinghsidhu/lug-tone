package com.northfield.lugtone.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DrumKitEntity::class,
        DrumShellEntity::class,
        HeadDriftLogEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class LugToneDatabase : RoomDatabase() {
    abstract fun lugToneDao(): LugToneDao

    companion object {
        @Volatile
        private var instance: LugToneDatabase? = null

        fun getInstance(context: Context): LugToneDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LugToneDatabase::class.java,
                    "lug_tone.db",
                ).build().also { instance = it }
            }
    }
}
