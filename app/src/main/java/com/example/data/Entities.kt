package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1, // Single user profile
    val role: String = "Mother", // Mother, Husband, Doctor
    val fullName: String = "",
    val age: Int = 28,
    val country: String = "Pakistan",
    val city: String = "Karachi",
    val preferredLanguage: String = "English",
    val schoolOfThought: String = "Hanafi",
    val pregnancyWeek: Int = 12,
    val dueDate: String = "2026-11-20",
    val isFirstPregnancy: Boolean = true,
    val bloodGroup: String = "B+",
    val weight: Float = 60.0f,
    val height: Float = 162.0f,
    val bpHistory: String = "Normal",
    val hasDiabetes: Boolean = false,
    val hasThyroid: Boolean = false,
    val allergies: String = "Pollen",
    val isHighRisk: Boolean = false,
    val waterGoalGlasses: Int = 8, // Target water tracker in glasses (8 to 20)
    // Reminders
    val namazReminders: Boolean = true,
    val quranReminders: Boolean = true,
    val hydrationReminders: Boolean = true,
    val preferredReciter: String = "Mishary Alafasy"
)

@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patientName: String,
    val doctorName: String,
    val appointmentDate: String, // format YYYY-MM-DD
    val appointmentTime: String, // format HH:MM
    val condition: String = "Normal",
    val notes: String = "",
    val wifeId: Int = 1 // 1 to 4
)

@Entity(tableName = "medical_reports")
data class MedicalReport(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val reportTitle: String,
    val date: String, // format YYYY-MM-DD
    val diagnosticLab: String,
    val observations: String,
    val attachmentName: String = "",
    val wifeId: Int = 1 // 1 to 4
)

@Entity(tableName = "daily_logs")
data class DailyLog(
    @PrimaryKey
    val date: String, // format YYYY-MM-DD
    val waterIntakeMl: Int = 0, // Hydration in ml
    val fajrCompleted: Boolean = false,
    val dhuhrCompleted: Boolean = false,
    val asrCompleted: Boolean = false,
    val maghribCompleted: Boolean = false,
    val ishaCompleted: Boolean = false,
    val talawatCompleted: Boolean = false,
    val dhikrCompleted: Boolean = false,
    val moodValue: String = "Neutral", // Peaceful, Blessed, Tired, Anxious, Blessed, Happy, Neutral
    val sleepingHours: Float = 8.0f,
    val stepsWalked: Int = 0,
    val weightKg: Float = 60.0f,
    val systoleBp: Int = 120,
    val diastoleBp: Int = 80,
    val sugarLevelMgDl: Float = 95.0f,
    val kicksCounted: Int = 0,
    val contractionsListJson: String = "[]" // Contraction timestamp series
)

@Entity(tableName = "baby_names")
data class BabyNameEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val gender: String, // Boys, Girls
    val meaning: String,
    val origin: String,
    val arabicRoot: String = "",
    val quranicAppearance: String = "",
    val isFavorite: Boolean = false,
    val priorityScore: Int = 0 // Priority meter 1-5 where 5 is highest
)

@Entity(tableName = "prescriptions")
data class Prescription(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val medicineName: String,
    val dosage: String, // e.g., "1 Tablet", "5ml"
    val timing: String, // "Before Meal", "After Meal"
    val frequencyJson: String = "[\"Morning\"]", // e.g. ["Morning", "Afternoon", "Night"]
    val activeDays: String = "1111111", // representation of days of week (7 chars)
    val isTakenToday: Boolean = false,
    val notes: String = "",
    val prescriberName: String = "Self", // Doctor or Self
    val wifeId: Int = 1
)

@Entity(tableName = "support_messages")
data class SupportMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderName: String = "Husband",
    val messageText: String,
    val cardType: String = "Dua", // Dua, Encouragement, Reminder, Love
    val timestamp: Long = System.currentTimeMillis(),
    val wifeId: Int = 1
)
