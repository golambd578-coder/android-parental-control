package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.*

@Database(
    entities = [
        FamilyEntity::class,
        UserEntity::class,
        ChildDeviceEntity::class,
        DeviceAlertEntity::class,
        AppUsageEntity::class,
        DowntimeScheduleEntity::class,
        SafeBrowsingRuleEntity::class,
        CallLogEntity::class,
        NotificationLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FamilyGuardDatabase : RoomDatabase() {

    abstract fun familyGuardDao(): FamilyGuardDao

    companion object {
        @Volatile
        private var INSTANCE: FamilyGuardDatabase? = null

        fun getDatabase(context: Context): FamilyGuardDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FamilyGuardDatabase::class.java,
                    "familyguard_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
