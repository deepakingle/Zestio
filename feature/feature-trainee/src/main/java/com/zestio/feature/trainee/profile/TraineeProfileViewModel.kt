package com.zestio.feature.trainee.profile

import androidx.lifecycle.ViewModel
import com.zestio.core.data.repository.InAppNotification
import com.zestio.core.data.repository.InAppNotificationRepository
import com.zestio.core.data.repository.InAppNotificationType
import com.zestio.core.data.repository.ProgramAssignment
import com.zestio.core.data.repository.ProgramAssignmentRepository
import com.zestio.core.data.repository.TrainerProfile
import com.zestio.core.data.repository.TrainerSubscriptionRepository
import com.zestio.core.notifications.push.TrainerNotificationService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class TraineeProfileUiState(
    val isLoading: Boolean = false,
    val subscribedTrainer: TrainerProfile? = null,
    val availableTrainers: List<TrainerProfile> = emptyList(),
    val assignedProgram: ProgramAssignment? = null
)

@HiltViewModel
class TraineeProfileViewModel @Inject constructor(
    private val trainerSubscriptionRepo: TrainerSubscriptionRepository,
    private val programAssignmentRepo: ProgramAssignmentRepository,
    private val inAppNotificationRepo: InAppNotificationRepository,
    private val trainerNotificationService: TrainerNotificationService
) : ViewModel() {

    // Hard-coded demo trainee — in production sourced from AuthRepository / DataStore
    private val traineeId = "trainee-demo-001"
    private val traineeName = "Rahul"

    private val _uiState = MutableStateFlow(TraineeProfileUiState())
    val uiState: StateFlow<TraineeProfileUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    private fun refresh() {
        _uiState.update {
            it.copy(
                isLoading = false,
                subscribedTrainer = trainerSubscriptionRepo.getSubscribedTrainer(),
                availableTrainers = trainerSubscriptionRepo.getAvailableTrainers(),
                assignedProgram = programAssignmentRepo.getAssignmentForTrainee(traineeId)
            )
        }
    }

    fun subscribeToTrainer(trainerId: String) {
        trainerSubscriptionRepo.subscribe(trainerId)

        val trainer = trainerSubscriptionRepo.getTrainer(trainerId) ?: run { refresh(); return }

        // 1. System push notification — appears in the notification drawer immediately.
        //    Simulates what would be an FCM push to the trainer's real device in production.
        trainerNotificationService.notifyNewSubscriber(
            trainerName = trainer.name,
            traineeName = traineeName
        )

        // 2. In-app notification — persists in the trainer's notification bell
        //    so they see it when they open the Roster tab, even if they swiped away the push.
        inAppNotificationRepo.add(
            InAppNotification(
                title = "New subscriber! 🎉",
                body = "$traineeName just subscribed to ${trainer.name}'s program.",
                type = InAppNotificationType.NEW_SUBSCRIBER
            )
        )

        refresh()
    }

    fun unsubscribeFromTrainer() {
        trainerSubscriptionRepo.unsubscribe()
        refresh()
    }
}
