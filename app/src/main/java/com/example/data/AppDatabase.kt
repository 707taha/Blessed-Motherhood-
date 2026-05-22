package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfile::class,
        DailyLog::class,
        BabyNameEntity::class,
        Prescription::class,
        SupportMessage::class,
        Appointment::class,
        MedicalReport::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun dailyLogDao(): DailyLogDao
    abstract fun babyNameDao(): BabyNameDao
    abstract fun prescriptionDao(): PrescriptionDao
    abstract fun supportMessageDao(): SupportMessageDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun medicalReportDao(): MedicalReportDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sakoon_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
