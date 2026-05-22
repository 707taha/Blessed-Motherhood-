package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileSync(): UserProfile?

    @Query("SELECT * FROM user_profile")
    fun getAllProfiles(): Flow<List<UserProfile>>

    @Query("SELECT * FROM user_profile WHERE id = :id LIMIT 1")
    fun getProfileById(id: Int): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = :id LIMIT 1")
    suspend fun getProfileByIdSync(id: Int): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(profile: UserProfile)
}

@Dao
interface DailyLogDao {
    @Query("SELECT * FROM daily_logs WHERE date = :date LIMIT 1")
    fun getLogForDate(date: String): Flow<DailyLog?>

    @Query("SELECT * FROM daily_logs WHERE date = :date LIMIT 1")
    suspend fun getLogForDateSync(date: String): DailyLog?

    @Query("SELECT * FROM daily_logs ORDER BY date DESC")
    fun getAllLogs(): Flow<List<DailyLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(log: DailyLog)
}

@Dao
interface BabyNameDao {
    @Query("SELECT * FROM baby_names ORDER BY name ASC")
    fun getAllNames(): Flow<List<BabyNameEntity>>

    @Query("SELECT COUNT(*) FROM baby_names")
    suspend fun getCount(): Int

    @Query("SELECT * FROM baby_names WHERE isFavorite = 1 ORDER BY priorityScore DESC, name ASC")
    fun getFavorites(): Flow<List<BabyNameEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNames(names: List<BabyNameEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertName(name: BabyNameEntity)

    @Update
    suspend fun updateName(name: BabyNameEntity)

    @Delete
    suspend fun deleteName(name: BabyNameEntity)
}

@Dao
interface PrescriptionDao {
    @Query("SELECT * FROM prescriptions")
    fun getAllPrescriptions(): Flow<List<Prescription>>

    @Query("SELECT COUNT(*) FROM prescriptions")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrescription(prescription: Prescription)

    @Update
    suspend fun updatePrescription(prescription: Prescription)

    @Delete
    suspend fun deletePrescription(prescription: Prescription)
}

@Dao
interface SupportMessageDao {
    @Query("SELECT * FROM support_messages ORDER BY timestamp DESC")
    fun getMessages(): Flow<List<SupportMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: SupportMessage)
}

@Dao
interface AppointmentDao {
    @Query("SELECT * FROM appointments ORDER BY appointmentDate ASC, appointmentTime ASC")
    fun getAllAppointments(): Flow<List<Appointment>>

    @Query("SELECT COUNT(*) FROM appointments")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: Appointment)

    @Delete
    suspend fun deleteAppointment(appointment: Appointment)
}

@Dao
interface MedicalReportDao {
    @Query("SELECT * FROM medical_reports ORDER BY date DESC")
    fun getAllReports(): Flow<List<MedicalReport>>

    @Query("SELECT COUNT(*) FROM medical_reports")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: MedicalReport)

    @Delete
    suspend fun deleteReport(report: MedicalReport)
}
