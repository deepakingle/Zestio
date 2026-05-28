package com.zestio.core.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class TrainerProfile(
    val id: String,
    val name: String,
    val speciality: String,
    val rating: Float,
    val clientCount: Int,
    val bio: String,
    val emoji: String = "🏋️"
)

@Singleton
class TrainerSubscriptionRepository @Inject constructor() {
    // Pre-populated trainer roster
    private val availableTrainers = listOf(
        TrainerProfile("t1", "Raj Sharma", "Strength & Conditioning", 4.8f, 24, "10+ years | NSCA certified | Specialises in powerlifting & muscle gain", "💪"),
        TrainerProfile("t2", "Priya Kapoor", "Fat Loss & Cardio", 4.6f, 18, "8 years | ACE certified | Cardio & HIIT specialist", "🔥"),
        TrainerProfile("t3", "Arjun Mehta", "Sports Performance", 4.9f, 12, "12 years | CSCS certified | Works with professional athletes", "⚡"),
        TrainerProfile("t4", "Sunita Rao", "Yoga & Flexibility", 4.7f, 30, "15 years | RYT-500 | Combines yoga with functional strength", "🧘")
    )

    private val _subscribedTrainerId = MutableStateFlow<String?>(null)
    val subscribedTrainerId: StateFlow<String?> = _subscribedTrainerId.asStateFlow()

    fun getAvailableTrainers(): List<TrainerProfile> = availableTrainers
    fun getTrainer(id: String): TrainerProfile? = availableTrainers.find { it.id == id }
    fun subscribe(trainerId: String) { _subscribedTrainerId.value = trainerId }
    fun unsubscribe() { _subscribedTrainerId.value = null }
    fun getSubscribedTrainer(): TrainerProfile? = _subscribedTrainerId.value?.let { getTrainer(it) }
}
