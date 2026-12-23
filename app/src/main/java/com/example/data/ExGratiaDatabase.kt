package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ProposalEntity::class], version = 1, exportSchema = false)
abstract class ExGratiaDatabase : RoomDatabase() {
    abstract fun proposalDao(): ProposalDao

    companion object {
        @Volatile
        private var INSTANCE: ExGratiaDatabase? = null

        fun getInstance(context: Context): ExGratiaDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ExGratiaDatabase::class.java,
                    "ex_gratia_kundur.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
