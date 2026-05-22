package com.example.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SakoonRepository(
    private val userProfileDao: UserProfileDao,
    private val dailyLogDao: DailyLogDao,
    private val babyNameDao: BabyNameDao,
    private val prescriptionDao: PrescriptionDao,
    private val supportMessageDao: SupportMessageDao,
    private val appointmentDao: AppointmentDao,
    private val medicalReportDao: MedicalReportDao
) {
    val userProfile: Flow<UserProfile?> = userProfileDao.getProfile()
    val allProfiles: Flow<List<UserProfile>> = userProfileDao.getAllProfiles()
    val allLogs: Flow<List<DailyLog>> = dailyLogDao.getAllLogs()
    val babynames: Flow<List<BabyNameEntity>> = babyNameDao.getAllNames()
    val favoriteNames: Flow<List<BabyNameEntity>> = babyNameDao.getFavorites()
    val prescriptions: Flow<List<Prescription>> = prescriptionDao.getAllPrescriptions()
    val supportMessages: Flow<List<SupportMessage>> = supportMessageDao.getMessages()
    val appointments: Flow<List<Appointment>> = appointmentDao.getAllAppointments()
    val medicalReports: Flow<List<MedicalReport>> = medicalReportDao.getAllReports()

    fun getProfileById(id: Int): Flow<UserProfile?> = userProfileDao.getProfileById(id)

    suspend fun getProfileByIdSync(id: Int): UserProfile? = userProfileDao.getProfileByIdSync(id)

    suspend fun getProfileSync(): UserProfile? = userProfileDao.getProfileSync()

    suspend fun updateProfile(profile: UserProfile) {
        userProfileDao.insertOrUpdate(profile)
    }

    fun getLogForDate(date: String): Flow<DailyLog?> {
        return dailyLogDao.getLogForDate(date)
    }

    suspend fun getLogForDateSync(date: String): DailyLog? {
        return dailyLogDao.getLogForDateSync(date)
    }

    suspend fun saveDailyLog(log: DailyLog) {
        dailyLogDao.insertOrUpdate(log)
    }

    suspend fun updateBabyName(name: BabyNameEntity) {
        babyNameDao.updateName(name)
    }

    suspend fun addBabyName(name: BabyNameEntity) {
        babyNameDao.insertName(name)
    }

    suspend fun deleteBabyName(name: BabyNameEntity) {
         babyNameDao.deleteName(name)
    }

    suspend fun addPrescription(prescription: Prescription) {
        prescriptionDao.insertPrescription(prescription)
    }

    suspend fun updatePrescription(prescription: Prescription) {
        prescriptionDao.updatePrescription(prescription)
    }

    suspend fun deletePrescription(prescription: Prescription) {
        prescriptionDao.deletePrescription(prescription)
    }

    suspend fun sendSupportMessage(message: SupportMessage) {
        supportMessageDao.insertMessage(message)
    }

    suspend fun addAppointment(appointment: Appointment) {
        appointmentDao.insertAppointment(appointment)
    }

    suspend fun deleteAppointment(appointment: Appointment) {
        appointmentDao.deleteAppointment(appointment)
    }

    suspend fun addMedicalReport(report: MedicalReport) {
        medicalReportDao.insertReport(report)
    }

    suspend fun deleteMedicalReport(report: MedicalReport) {
        medicalReportDao.deleteReport(report)
    }

    suspend fun getAppointmentsCount(): Int = withContext(Dispatchers.IO) { appointmentDao.getCount() }

    suspend fun getMedicalReportsCount(): Int = withContext(Dispatchers.IO) { medicalReportDao.getCount() }

    suspend fun getPrescriptionsCount(): Int = withContext(Dispatchers.IO) { prescriptionDao.getCount() }

    suspend fun prepopulateBabyNamesIfNeeded() = withContext(Dispatchers.IO) {
        if (babyNameDao.getCount() == 0) {
            val defaultNames = listOf(
                BabyNameEntity(name = "Mariam", gender = "Girls", meaning = "Devout, pure, beloved. Mother of Prophet Isa (AS)", origin = "Arabic / Quranic", arabicRoot = "مريم", quranicAppearance = "Surah Maryam", isFavorite = true, priorityScore = 5),
                BabyNameEntity(name = "Aaliyah", gender = "Girls", meaning = "Exalted, high status, noble", origin = "Arabic", arabicRoot = "عالية", quranicAppearance = "Surah Al-Haqqah", isFavorite = false, priorityScore = 0),
                BabyNameEntity(name = "Amina", gender = "Girls", meaning = "Trustworthy, faithful. Mother of Prophet Muhammad (SAW)", origin = "Arabic", arabicRoot = "آمنة", quranicAppearance = "Derived", isFavorite = false, priorityScore = 0),
                BabyNameEntity(name = "Khadijah", gender = "Girls", meaning = "Trustworthy, premature child. Prophet's first beloved wife", origin = "Arabic", arabicRoot = "خديجة", quranicAppearance = "Traditional", isFavorite = true, priorityScore = 4),
                BabyNameEntity(name = "Fatima", gender = "Girls", meaning = "Accustomed, pure, captivating. Daughter of Prophet (SAW)", origin = "Arabic", arabicRoot = "فاطمة", quranicAppearance = "Traditional", isFavorite = true, priorityScore = 5),
                BabyNameEntity(name = "Zara", gender = "Girls", meaning = "Radiant, blooming flower, princess", origin = "Arabic", arabicRoot = "زهرة", quranicAppearance = "Traditional", isFavorite = false, priorityScore = 0),
                BabyNameEntity(name = "Inaya", gender = "Girls", meaning = "Concern, protection, grace of Allah", origin = "Arabic", arabicRoot = "عناية", quranicAppearance = "General Islamic", isFavorite = false, priorityScore = 0),
                BabyNameEntity(name = "Aisha", gender = "Girls", meaning = "Living, prosperous, active. Mother of believers", origin = "Arabic", arabicRoot = "عائشة", quranicAppearance = "Traditional", isFavorite = false, priorityScore = 0),
                BabyNameEntity(name = "Hajar", gender = "Girls", meaning = "Migration. Wife of Prophet Ibrahim, Mother of Ismail", origin = "Arabic", arabicRoot = "هاجر", quranicAppearance = "Traditional", isFavorite = false, priorityScore = 0),
                
                BabyNameEntity(name = "Muhammad", gender = "Boys", meaning = "Praiseworthy, highly praised. Name of final Prophet (SAW)", origin = "Arabic / Quranic", arabicRoot = "محمد", quranicAppearance = "Surah Al-Ahzab", isFavorite = true, priorityScore = 5),
                BabyNameEntity(name = "Ahmed", gender = "Boys", meaning = "Most commendable, alternative name of Prophet (SAW)", origin = "Arabic / Quranic", arabicRoot = "أحمد", quranicAppearance = "Surah As-Saff", isFavorite = false, priorityScore = 0),
                BabyNameEntity(name = "Ibrahim", gender = "Boys", meaning = "Intimate friend of Allah, Father of nations", origin = "Arabic / Quranic", arabicRoot = "إبراهيم", quranicAppearance = "Surah Ibrahim", isFavorite = true, priorityScore = 4),
                BabyNameEntity(name = "Yusuf", gender = "Boys", meaning = "Allah increases (in beauty & rank). Prophet Yusuf", origin = "Arabic / Quranic", arabicRoot = "يوسف", quranicAppearance = "Surah Yusuf", isFavorite = false, priorityScore = 0),
                BabyNameEntity(name = "Zayd", gender = "Boys", meaning = "Abandance, growth. Only companion named in Quran", origin = "Arabic / Quranic", arabicRoot = "زيد", quranicAppearance = "Surah Al-Ahzab", isFavorite = false, priorityScore = 0),
                BabyNameEntity(name = "Ali", gender = "Boys", meaning = "Noble, exalted, high champion", origin = "Arabic", arabicRoot = "علي", quranicAppearance = "Traditional", isFavorite = false, priorityScore = 0),
                BabyNameEntity(name = "Hamza", gender = "Boys", meaning = "Lion, strong, steadfast", origin = "Arabic", arabicRoot = "حمزة", quranicAppearance = "Traditional", isFavorite = false, priorityScore = 0),
                BabyNameEntity(name = "Rayyan", gender = "Boys", meaning = "Luxuriant, gate of Heaven designated for those who fast", origin = "Arabic", arabicRoot = "ريان", quranicAppearance = "Hadith", isFavorite = false, priorityScore = 0),
                BabyNameEntity(name = "Bilal", gender = "Boys", meaning = "Water, call of devotion. First Muezzin of Islam", origin = "Arabic", arabicRoot = "بلال", quranicAppearance = "Hadith / Companion", isFavorite = false, priorityScore = 0),
                BabyNameEntity(name = "Zayan", gender = "Boys", meaning = "Beautiful, graceful, makes things pretty", origin = "Arabic", arabicRoot = "زيان", quranicAppearance = "General Islamic", isFavorite = false, priorityScore = 0)
            )
            babyNameDao.insertNames(defaultNames)
        }
    }
}
