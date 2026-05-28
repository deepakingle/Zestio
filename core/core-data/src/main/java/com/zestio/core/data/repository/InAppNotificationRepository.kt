package com.zestio.core.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

enum class InAppNotificationType {
    NEW_SUBSCRIBER,
    PROGRAM_ASSIGNED
}

data class InAppNotification(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val body: String,
    val type: InAppNotificationType = InAppNotificationType.NEW_SUBSCRIBER,
    val isRead: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis()
)

/**
 * In-memory store of cross-role notifications.
 *
 * Written by the trainee side (subscribe event) and read by the trainer side
 * (notification bell on the Roster screen). Lives in core-data so both feature
 * modules can access it through their existing core-data dependency without
 * violating the "no feature-to-feature dependency" rule.
 */
@Singleton
class InAppNotificationRepository @Inject constructor() {

    private val _notifications = MutableStateFlow<List<InAppNotification>>(emptyList())
    val notifications: StateFlow<List<InAppNotification>> = _notifications.asStateFlow()

    val unreadCount: Int get() = _notifications.value.count { !it.isRead }

    fun add(notification: InAppNotification) {
        _notifications.value = listOf(notification) + _notifications.value
    }

    fun markAllRead() {
        _notifications.value = _notifications.value.map { it.copy(isRead = true) }
    }

    fun markRead(id: String) {
        _notifications.value = _notifications.value.map {
            if (it.id == id) it.copy(isRead = true) else it
        }
    }
}
