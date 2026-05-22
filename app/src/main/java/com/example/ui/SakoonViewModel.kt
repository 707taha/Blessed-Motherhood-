package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class SakoonViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = SakoonRepository(
        database.userProfileDao(),
        database.dailyLogDao(),
        database.babyNameDao(),
        database.prescriptionDao(),
        database.supportMessageDao(),
        database.appointmentDao(),
        database.medicalReportDao()
    )

    // Current system date YYYY-MM-DD
    val currentDateString: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    // Polygamous wife selector: Wife 1, Wife 2, Wife 3, Wife 4 (Maximum 4 wives)
    val selectedWifeId = MutableStateFlow<Int>(1)

    // Reactive states
    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allProfiles: StateFlow<List<UserProfile>> = repository.allProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedWifeProfile: StateFlow<UserProfile?> = combine(selectedWifeId, repository.allProfiles) { wifeId, profiles ->
        profiles.find { it.id == wifeId } ?: UserProfile(id = wifeId, fullName = "Wife $wifeId", waterGoalGlasses = 8)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val todayLog: StateFlow<DailyLog?> = repository.getLogForDate(currentDateString)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allLogs: StateFlow<List<DailyLog>> = repository.allLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedWifeTodayLog: StateFlow<DailyLog?> = combine(selectedWifeId, repository.allLogs) { wifeId, logs ->
        val wifeLogKey = if (wifeId == 1) currentDateString else "${wifeId}_${currentDateString}"
        var log = logs.find { it.date == wifeLogKey }
        if (log == null && wifeId == 1) {
            log = logs.find { it.date == currentDateString }
        }
        log ?: DailyLog(date = wifeLogKey)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allHistoricalLogs: StateFlow<List<DailyLog>> = repository.allLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val babyNames: StateFlow<List<BabyNameEntity>> = repository.babynames
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteNames: StateFlow<List<BabyNameEntity>> = repository.favoriteNames
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val prescriptions: StateFlow<List<Prescription>> = repository.prescriptions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedWifePrescriptions: StateFlow<List<Prescription>> = combine(selectedWifeId, repository.prescriptions) { wifeId, items ->
        items.filter { it.wifeId == wifeId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val supportMessages: StateFlow<List<SupportMessage>> = repository.supportMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appointments: StateFlow<List<Appointment>> = repository.appointments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedWifeAppointments: StateFlow<List<Appointment>> = combine(selectedWifeId, repository.appointments) { wifeId, items ->
        items.filter { it.wifeId == wifeId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val medicalReports: StateFlow<List<MedicalReport>> = repository.medicalReports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedWifeReports: StateFlow<List<MedicalReport>> = combine(selectedWifeId, repository.medicalReports) { wifeId, items ->
        items.filter { it.wifeId == wifeId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Gemini assistant
    private val assistant = GeminiPregnancyAssistant()
    private val _assistantResponse = MutableStateFlow<String>("")
    val assistantResponse: StateFlow<String> = _assistantResponse.asStateFlow()

    private val _assistantLoading = MutableStateFlow<Boolean>(false)
    val assistantLoading: StateFlow<Boolean> = _assistantLoading.asStateFlow()

    init {
        // Run database pre-population
        viewModelScope.launch {
            repository.prepopulateBabyNamesIfNeeded()
            
            // Create default profiles for up to 4 wives to track maximum 4 wives
            for (wId in 1..4) {
                val existing = repository.getProfileByIdSync(wId)
                if (existing == null) {
                    val defaultWifeProfile = when (wId) {
                        1 -> UserProfile(id = 1, fullName = "Amina Khan", preferredLanguage = "English", waterGoalGlasses = 8, bloodGroup = "B+", pregnancyWeek = 14, isHighRisk = false)
                        2 -> UserProfile(id = 2, fullName = "Fatima Malik", preferredLanguage = "English", waterGoalGlasses = 10, bloodGroup = "A+", pregnancyWeek = 18, isHighRisk = false)
                        3 -> UserProfile(id = 3, fullName = "Aisha Bukhari", preferredLanguage = "English", waterGoalGlasses = 12, bloodGroup = "O-", pregnancyWeek = 24, isHighRisk = true)
                        4 -> UserProfile(id = 4, fullName = "Mariam Yusuf", preferredLanguage = "English", waterGoalGlasses = 8, bloodGroup = "AB+", pregnancyWeek = 30, isHighRisk = false)
                        else -> UserProfile(id = wId)
                    }
                    repository.updateProfile(defaultWifeProfile)
                }
            }

            // Create default logs for today's wives if not exists
            for (wId in 1..4) {
                val logKey = if (wId == 1) currentDateString else "${wId}_${currentDateString}"
                val existingLog = repository.getLogForDateSync(logKey)
                if (existingLog == null) {
                    repository.saveDailyLog(DailyLog(date = logKey))
                }
            }

            // Populate some sample Doctor Appointments if empty
            if (repository.getAppointmentsCount() == 0) {
                repository.addAppointment(Appointment(patientName = "Amina Khan", doctorName = "Dr. Yasmin", appointmentDate = "2026-05-30", appointmentTime = "10:30", condition = "Normal", notes = "Routine Prenatal Checkup", wifeId = 1))
                repository.addAppointment(Appointment(patientName = "Aisha Bukhari", doctorName = "Dr. Farhan", appointmentDate = "2026-06-02", appointmentTime = "14:15", condition = "High Risk", notes = "BP and sugar Level Review", wifeId = 3))
            }

            // Populate some sample Medical Reports if empty
            if (repository.getMedicalReportsCount() == 0) {
                repository.addMedicalReport(MedicalReport(reportTitle = "First Trimester Ultrasound", date = "2026-04-10", diagnosticLab = "Al-Khaleej Clinlabs", observations = "Fetal heart rate active, CRL matches 12 weeks progress perfectly.", attachmentName = "ultrasound_1st_tri.pdf", wifeId = 1))
                repository.addMedicalReport(MedicalReport(reportTitle = "Gestational Glucose Tolerance Test", date = "2026-05-15", diagnosticLab = "Chughtai Lab", observations = "Blood sugar level normal after 1-hour glucose challenge.", attachmentName = "blood_glucose_challenge.pdf", wifeId = 3))
            }

            // Populate some test prescribed medicines in db
            if (repository.getPrescriptionsCount() == 0) {
                repository.addPrescription(Prescription(medicineName = "Folic Acid - Folvite", dosage = "5mg", timing = "After Meal", frequencyJson = "[\"Morning\"]", notes = "Core neural development", prescriberName = "Dr. Yasmin", wifeId = 1))
                repository.addPrescription(Prescription(medicineName = "Calcium - Cac 1000", dosage = "1 Effervescent Tablet", timing = "Morning", frequencyJson = "[\"Morning\", \"Afternoon\"]", notes = "Core bone development", prescriberName = "Dr. Yasmin", wifeId = 1))
                repository.addPrescription(Prescription(medicineName = "Iron Supplement - Fefol", dosage = "1 Capsule", timing = "Before Meal", frequencyJson = "[\"Night\"]", notes = "Avoid dynamic fatigue", prescriberName = "Dr. Yasmin", wifeId = 2))
            }
        }
    }

    // --- Profile & Dynamic User Actions ---
    fun selectRole(role: String) {
        viewModelScope.launch {
            // Mother uses ID 1 by default
            val current = repository.getProfileByIdSync(1) ?: UserProfile(id = 1)
            repository.updateProfile(current.copy(role = role))
        }
    }

    fun selectWife(wifeId: Int) {
        selectedWifeId.value = wifeId
    }

    fun updateWifeProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.updateProfile(profile)
        }
    }

    fun updateWaterGoal(glasses: Int) {
        viewModelScope.launch {
            val current = selectedWifeProfile.value ?: UserProfile(id = selectedWifeId.value)
            repository.updateProfile(current.copy(waterGoalGlasses = glasses.coerceIn(8, 20)))
        }
    }

    fun saveOnboardingProfile(profile: UserProfile) {
        viewModelScope.launch {
            // Save as wife 1 profile (primary Mother)
            repository.updateProfile(profile.copy(id = 1, role = "Mother"))
            val currentLog = repository.getLogForDateSync(currentDateString) ?: DailyLog(date = currentDateString)
            repository.saveDailyLog(currentLog.copy(
                weightKg = profile.weight,
                systoleBp = 120,
                diastoleBp = 80
            ))
        }
    }

    // --- Tracker logging actions with wifeId support ---
    fun adjustWater(amountMl: Int) {
        adjustWaterForWife(amountMl, selectedWifeId.value)
    }

    fun adjustWaterForWife(amountMl: Int, targetWifeId: Int) {
        viewModelScope.launch {
            val logKey = if (targetWifeId == 1) currentDateString else "${targetWifeId}_${currentDateString}"
            val log = repository.getLogForDateSync(logKey) ?: DailyLog(date = logKey)
            val updatedWater = (log.waterIntakeMl + amountMl).coerceAtLeast(0)
            repository.saveDailyLog(log.copy(waterIntakeMl = updatedWater))
        }
    }

    fun toggleNamaz(prayerName: String) {
        toggleNamazForWife(prayerName, selectedWifeId.value)
    }

    fun toggleNamazForWife(prayerName: String, targetWifeId: Int) {
        viewModelScope.launch {
            val logKey = if (targetWifeId == 1) currentDateString else "${targetWifeId}_${currentDateString}"
            val log = repository.getLogForDateSync(logKey) ?: DailyLog(date = logKey)
            val updatedLog = when (prayerName.lowercase()) {
                "fajr" -> log.copy(fajrCompleted = !log.fajrCompleted)
                "dhuhr" -> log.copy(dhuhrCompleted = !log.dhuhrCompleted)
                "asr" -> log.copy(asrCompleted = !log.asrCompleted)
                "maghrib" -> log.copy(maghribCompleted = !log.maghribCompleted)
                "isha" -> log.copy(ishaCompleted = !log.ishaCompleted)
                "talawat" -> log.copy(talawatCompleted = !log.talawatCompleted)
                "dhikr" -> log.copy(dhikrCompleted = !log.dhikrCompleted)
                else -> log
            }
            repository.saveDailyLog(updatedLog)
        }
    }

    fun updateMood(mood: String) {
        viewModelScope.launch {
            val logKey = if (selectedWifeId.value == 1) currentDateString else "${selectedWifeId.value}_${currentDateString}"
            val log = repository.getLogForDateSync(logKey) ?: DailyLog(date = logKey)
            repository.saveDailyLog(log.copy(moodValue = mood))
        }
    }

    fun addWalkSteps(steps: Int) {
        viewModelScope.launch {
            val logKey = if (selectedWifeId.value == 1) currentDateString else "${selectedWifeId.value}_${currentDateString}"
            val log = repository.getLogForDateSync(logKey) ?: DailyLog(date = logKey)
            val updatedSteps = (log.stepsWalked + steps).coerceAtLeast(0)
            repository.saveDailyLog(log.copy(stepsWalked = updatedSteps))
        }
    }

    fun updateVitals(weight: Float, bpSystole: Int, bpDiastole: Int, sugarLevel: Float) {
        updateWifeVitals(selectedWifeId.value, weight, bpSystole, bpDiastole, sugarLevel)
    }

    fun updateWifeVitals(wId: Int, weight: Float, bpSystole: Int, bpDiastole: Int, sugarLevel: Float) {
        viewModelScope.launch {
            val logKey = if (wId == 1) currentDateString else "${wId}_${currentDateString}"
            val log = repository.getLogForDateSync(logKey) ?: DailyLog(date = logKey)
            repository.saveDailyLog(log.copy(
                weightKg = weight,
                systoleBp = bpSystole,
                diastoleBp = bpDiastole,
                sugarLevelMgDl = sugarLevel
            ))
        }
    }

    fun trackKicks() {
        viewModelScope.launch {
            val logKey = if (selectedWifeId.value == 1) currentDateString else "${selectedWifeId.value}_${currentDateString}"
            val log = repository.getLogForDateSync(logKey) ?: DailyLog(date = logKey)
            repository.saveDailyLog(log.copy(kicksCounted = log.kicksCounted + 1))
        }
    }

    fun resetKicks() {
        viewModelScope.launch {
            val logKey = if (selectedWifeId.value == 1) currentDateString else "${selectedWifeId.value}_${currentDateString}"
            val log = repository.getLogForDateSync(logKey) ?: DailyLog(date = logKey)
            repository.saveDailyLog(log.copy(kicksCounted = 0))
        }
    }

    // --- Baby name actions ---
    fun toggleNameFavorite(nameEntity: BabyNameEntity) {
        viewModelScope.launch {
            repository.updateBabyName(nameEntity.copy(isFavorite = !nameEntity.isFavorite))
        }
    }

    fun setBabyNamePriority(nameEntity: BabyNameEntity, score: Int) {
        viewModelScope.launch {
            repository.updateBabyName(nameEntity.copy(priorityScore = score, isFavorite = true))
        }
    }

    fun addCustomBabyName(name: String, gender: String, meaning: String, origin: String, arabicRoot: String = "") {
        viewModelScope.launch {
            repository.addBabyName(BabyNameEntity(
                name = name,
                gender = gender,
                meaning = meaning,
                origin = origin,
                arabicRoot = arabicRoot,
                isFavorite = true
            ))
        }
    }

    fun deleteBabyName(nameEntity: BabyNameEntity) {
        viewModelScope.launch {
            repository.deleteBabyName(nameEntity)
        }
    }

    // --- Prescription medication actions ---
    fun togglePrescriptionTaken(prescription: Prescription) {
        viewModelScope.launch {
            repository.updatePrescription(prescription.copy(isTakenToday = !prescription.isTakenToday))
        }
    }

    fun addNewMedication(name: String, dosage: String, timing: String, notes: String, prescriber: String = "Self") {
        addNewMedicationWithTimes(name, dosage, timing, notes, listOf("Morning"), prescriber, selectedWifeId.value)
    }

    fun addNewMedicationWithTimes(name: String, dosage: String, timing: String, notes: String, times: List<String>, prescriber: String = "Self", targetWifeId: Int = 1) {
        viewModelScope.launch {
            val frequencyStr = times.joinToString(prefix = "[", postfix = "]") { "\"$it\"" }
            repository.addPrescription(Prescription(
                medicineName = name,
                dosage = dosage,
                timing = timing,
                frequencyJson = frequencyStr,
                notes = notes,
                prescriberName = prescriber,
                wifeId = targetWifeId
            ))
        }
    }

    fun deleteMedication(prescription: Prescription) {
        viewModelScope.launch {
            repository.deletePrescription(prescription)
        }
    }

    // --- Doctor Appointments ---
    fun createDoctorAppointment(patientName: String, doctorName: String, date: String, time: String, condition: String, notes: String, targetWifeId: Int = 1) {
        viewModelScope.launch {
            repository.addAppointment(Appointment(
                patientName = patientName,
                doctorName = doctorName,
                appointmentDate = date,
                appointmentTime = time,
                condition = condition,
                notes = notes,
                wifeId = targetWifeId
            ))
        }
    }

    fun deleteDoctorAppointment(appt: Appointment) {
        viewModelScope.launch {
            repository.deleteAppointment(appt)
        }
    }

    // --- Medical Reports ---
    fun addMedicalReport(title: String, date: String, lab: String, observations: String, attachment: String = "Medical_Report_Uploaded.pdf", targetWifeId: Int = 1) {
        viewModelScope.launch {
            repository.addMedicalReport(MedicalReport(
                reportTitle = title,
                date = date,
                diagnosticLab = lab,
                observations = observations,
                attachmentName = attachment,
                wifeId = targetWifeId
            ))
        }
    }

    fun deleteMedicalReport(report: MedicalReport) {
        viewModelScope.launch {
            repository.deleteMedicalReport(report)
        }
    }

    // --- Support & Husband actions ---
    fun sendEncouragement(text: String, cardType: String = "Dua") {
        viewModelScope.launch {
            repository.sendSupportMessage(SupportMessage(
                messageText = text,
                cardType = cardType,
                wifeId = selectedWifeId.value
            ))
        }
    }

    // --- Gemini Assistant action ---
    fun askGemini(prompt: String) {
        _assistantLoading.value = true
        _assistantResponse.value = ""
        viewModelScope.launch {
            val response = assistant.askAssistant(prompt)
            _assistantResponse.value = response
            _assistantLoading.value = false
        }
    }
}
