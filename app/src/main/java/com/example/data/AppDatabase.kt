package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.AiModelAccountDao
import com.example.data.dao.NicheProfileDao
import com.example.data.dao.ScriptProjectDao
import com.example.data.dao.SocialAccountDao
import com.example.data.entity.AiModelAccountEntity
import com.example.data.entity.NicheProfileEntity
import com.example.data.entity.ScriptProjectEntity
import com.example.data.entity.SocialAccountEntity

@Database(
    entities = [
        SocialAccountEntity::class,
        AiModelAccountEntity::class,
        ScriptProjectEntity::class,
        NicheProfileEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun socialAccountDao(): SocialAccountDao
    abstract fun aiModelAccountDao(): AiModelAccountDao
    abstract fun scriptProjectDao(): ScriptProjectDao
    abstract fun nicheProfileDao(): NicheProfileDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "omni_creator_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
