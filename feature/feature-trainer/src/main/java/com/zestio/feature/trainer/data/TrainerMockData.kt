package com.zestio.feature.trainer.data

import com.zestio.feature.trainer.domain.ChatConversation
import com.zestio.feature.trainer.domain.ChatMessage
import com.zestio.feature.trainer.domain.ClientStatus
import com.zestio.feature.trainer.domain.PaymentStatus
import com.zestio.feature.trainer.domain.PayrollEntry
import com.zestio.feature.trainer.domain.PayrollSummary
import com.zestio.feature.trainer.domain.ProgramCategory
import com.zestio.feature.trainer.domain.ProgramDay
import com.zestio.feature.trainer.domain.ProgramExercise
import com.zestio.feature.trainer.domain.TrainerClient
import com.zestio.feature.trainer.domain.WorkoutProgram

object TrainerMockData {

    val clients = listOf(
        TrainerClient(
            id = "c1", name = "Rohan Mehta", goal = "Fat Loss",
            programName = "12-Week Shred", sessionsCompleted = 18, sessionsTotal = 24,
            attendancePercent = 88, lastSession = "Yesterday", nextSession = "Tomorrow 7:00 AM",
            status = ClientStatus.ON_TRACK, bodyWeight = 84f, targetWeight = 75f
        ),
        TrainerClient(
            id = "c2", name = "Priya Sharma", goal = "Muscle Gain",
            programName = "Hypertrophy Pro", sessionsCompleted = 6, sessionsTotal = 16,
            attendancePercent = 75, lastSession = "3 days ago", nextSession = "Today 6:00 PM",
            status = ClientStatus.ON_TRACK, bodyWeight = 55f, targetWeight = 60f
        ),
        TrainerClient(
            id = "c3", name = "Amit Singh", goal = "Strength",
            programName = "Powerlifting Base", sessionsCompleted = 2, sessionsTotal = 20,
            attendancePercent = 50, lastSession = "1 week ago", nextSession = "Sat 8:00 AM",
            status = ClientStatus.NEEDS_ATTENTION, bodyWeight = 92f, targetWeight = 92f
        ),
        TrainerClient(
            id = "c4", name = "Sneha Patel", goal = "General Fitness",
            programName = "Beginner Kickstart", sessionsCompleted = 1, sessionsTotal = 12,
            attendancePercent = 100, lastSession = "2 days ago", nextSession = "Wed 5:30 PM",
            status = ClientStatus.NEW, bodyWeight = 62f, targetWeight = 58f
        ),
        TrainerClient(
            id = "c5", name = "Vikram Nair", goal = "Sport Performance",
            programName = "Athletic Edge", sessionsCompleted = 20, sessionsTotal = 20,
            attendancePercent = 95, lastSession = "Today", nextSession = "Pending renewal",
            status = ClientStatus.ON_TRACK, bodyWeight = 78f, targetWeight = 76f
        ),
        TrainerClient(
            id = "c6", name = "Neha Kapoor", goal = "Post-natal Recovery",
            programName = "Core Restore", sessionsCompleted = 3, sessionsTotal = 8,
            attendancePercent = 60, lastSession = "5 days ago", nextSession = "—",
            status = ClientStatus.INACTIVE, bodyWeight = 68f, targetWeight = 62f
        )
    )

    val programs = listOf(
        WorkoutProgram(
            id = "p1", name = "12-Week Shred", goal = "Fat Loss",
            durationWeeks = 12, daysPerWeek = 5, assignedCount = 3,
            category = ProgramCategory.FAT_LOSS,
            days = listOf(
                ProgramDay("Day 1", "Chest & Triceps", listOf(
                    ProgramExercise("Barbell Bench Press", 4, "10 reps", 90, "Chest"),
                    ProgramExercise("Incline Dumbbell Press", 3, "12 reps", 60, "Chest"),
                    ProgramExercise("Cable Fly", 3, "15 reps", 45, "Chest"),
                    ProgramExercise("Tricep Pushdown", 4, "12 reps", 45, "Triceps"),
                    ProgramExercise("Overhead Tricep Extension", 3, "12 reps", 45, "Triceps")
                )),
                ProgramDay("Day 2", "Back & Biceps", listOf(
                    ProgramExercise("Deadlift", 4, "6 reps", 120, "Back"),
                    ProgramExercise("Pull-Up", 3, "8 reps", 90, "Back"),
                    ProgramExercise("Seated Row", 3, "12 reps", 60, "Back"),
                    ProgramExercise("Barbell Curl", 3, "12 reps", 45, "Biceps")
                )),
                ProgramDay("Day 3", "Rest + Cardio", emptyList()),
                ProgramDay("Day 4", "Legs & Glutes", listOf(
                    ProgramExercise("Barbell Squat", 4, "8 reps", 120, "Quads"),
                    ProgramExercise("Romanian Deadlift", 3, "10 reps", 90, "Hamstrings"),
                    ProgramExercise("Leg Press", 3, "15 reps", 60, "Quads"),
                    ProgramExercise("Hip Thrust", 3, "15 reps", 60, "Glutes")
                )),
                ProgramDay("Day 5", "Shoulders & Core", listOf(
                    ProgramExercise("Overhead Press", 4, "10 reps", 90, "Shoulders"),
                    ProgramExercise("Lateral Raises", 3, "15 reps", 45, "Shoulders"),
                    ProgramExercise("Plank", 3, "60s", 30, "Core"),
                    ProgramExercise("Cable Crunch", 3, "20 reps", 30, "Core")
                ))
            )
        ),
        WorkoutProgram(
            id = "p2", name = "Hypertrophy Pro", goal = "Muscle Gain",
            durationWeeks = 16, daysPerWeek = 4, assignedCount = 2,
            category = ProgramCategory.MUSCLE_GAIN,
            days = listOf(
                ProgramDay("Day 1", "Upper Push", listOf(
                    ProgramExercise("Bench Press", 4, "8 reps", 90, "Chest"),
                    ProgramExercise("Dumbbell Shoulder Press", 3, "10 reps", 75, "Shoulders"),
                    ProgramExercise("Tricep Dips", 3, "12 reps", 60, "Triceps")
                )),
                ProgramDay("Day 2", "Upper Pull", listOf(
                    ProgramExercise("Pull-Up", 4, "8 reps", 90, "Back"),
                    ProgramExercise("Barbell Row", 3, "10 reps", 75, "Back"),
                    ProgramExercise("Hammer Curl", 3, "12 reps", 45, "Biceps")
                )),
                ProgramDay("Day 3", "Lower", listOf(
                    ProgramExercise("Squat", 4, "8 reps", 120, "Quads"),
                    ProgramExercise("Leg Curl", 3, "12 reps", 60, "Hamstrings"),
                    ProgramExercise("Calf Raises", 4, "20 reps", 30, "Calves")
                )),
                ProgramDay("Day 4", "Full Body Conditioning", listOf(
                    ProgramExercise("Clean & Press", 3, "8 reps", 90, "Full Body"),
                    ProgramExercise("Farmers Walk", 3, "40m", 60, "Full Body")
                ))
            )
        ),
        WorkoutProgram(
            id = "p3", name = "Beginner Kickstart", goal = "General Fitness",
            durationWeeks = 8, daysPerWeek = 3, assignedCount = 1,
            category = ProgramCategory.STRENGTH,
            days = listOf(
                ProgramDay("Day 1", "Full Body A", listOf(
                    ProgramExercise("Goblet Squat", 3, "10 reps", 60, "Legs"),
                    ProgramExercise("Push-Up", 3, "10 reps", 60, "Chest"),
                    ProgramExercise("Dumbbell Row", 3, "10 reps", 60, "Back")
                )),
                ProgramDay("Day 2", "Rest", emptyList()),
                ProgramDay("Day 3", "Full Body B", listOf(
                    ProgramExercise("Romanian Deadlift", 3, "10 reps", 60, "Hamstrings"),
                    ProgramExercise("Dumbbell Shoulder Press", 3, "10 reps", 60, "Shoulders"),
                    ProgramExercise("Plank", 3, "30s", 30, "Core")
                ))
            )
        )
    )

    val conversations = listOf(
        ChatConversation(
            id = "conv1", clientName = "Rohan Mehta",
            lastMessage = "Done! Felt amazing 🔥", lastMessageTime = "2m ago", unreadCount = 0,
            messages = listOf(
                ChatMessage("m1", "Hey! Ready for today's session?", "9:00 AM", true),
                ChatMessage("m2", "Yes! Give me 10 minutes", "9:05 AM", false),
                ChatMessage("m3", "No worries. Focus on form today, not weight.", "9:06 AM", true),
                ChatMessage("m4", "Done! Felt amazing 🔥", "10:15 AM", false)
            )
        ),
        ChatConversation(
            id = "conv2", clientName = "Priya Sharma",
            lastMessage = "Can we move Wednesday to Thursday?", lastMessageTime = "1h ago", unreadCount = 1,
            messages = listOf(
                ChatMessage("m5", "Hi! Quick question about this week", "8:00 AM", false),
                ChatMessage("m6", "Sure, what's up?", "8:02 AM", true),
                ChatMessage("m7", "Can we move Wednesday to Thursday?", "8:03 AM", false)
            )
        ),
        ChatConversation(
            id = "conv3", clientName = "Amit Singh",
            lastMessage = "I'll be there.", lastMessageTime = "Yesterday", unreadCount = 0,
            messages = listOf(
                ChatMessage("m8", "Hey Amit, you missed two sessions. Everything okay?", "2 days ago", true),
                ChatMessage("m9", "Sorry, work was hectic. Back on track now.", "Yesterday 3 PM", false),
                ChatMessage("m10", "Great! Session at 8 AM Saturday — see you there.", "Yesterday 3:05 PM", true),
                ChatMessage("m11", "I'll be there.", "Yesterday 3:30 PM", false)
            )
        ),
        ChatConversation(
            id = "conv4", clientName = "Sneha Patel",
            lastMessage = "Welcome! See you Wednesday 💪", lastMessageTime = "2 days ago", unreadCount = 0,
            messages = listOf(
                ChatMessage("m12", "Hi! I just enrolled. Super excited!", "2 days ago 4 PM", false),
                ChatMessage("m13", "Welcome! See you Wednesday 💪", "2 days ago 4:05 PM", true)
            )
        )
    )

    val payrollSummary = PayrollSummary(
        currentMonthEarnings = 28500f,
        pendingAmount = 4500f,
        totalSessionsThisMonth = 38,
        ratePerSession = 750f,
        bonusAmount = 0f,
        entries = listOf(
            PayrollEntry("e1", "Rohan Mehta", "25 May", "PT Session", 60, 750f, PaymentStatus.PAID),
            PayrollEntry("e2", "Priya Sharma", "25 May", "PT Session", 60, 750f, PaymentStatus.PAID),
            PayrollEntry("e3", "Amit Singh", "24 May", "PT Session", 60, 750f, PaymentStatus.PAID),
            PayrollEntry("e4", "Sneha Patel", "23 May", "PT Session", 60, 750f, PaymentStatus.PENDING),
            PayrollEntry("e5", "Vikram Nair", "22 May", "PT Session", 60, 750f, PaymentStatus.PAID),
            PayrollEntry("e6", "Rohan Mehta", "21 May", "PT Session", 60, 750f, PaymentStatus.PAID),
            PayrollEntry("e7", "Priya Sharma", "20 May", "Group Class", 45, 500f, PaymentStatus.PENDING),
            PayrollEntry("e8", "Amit Singh", "19 May", "Online Session", 45, 600f, PaymentStatus.PROCESSING),
            PayrollEntry("e9", "Vikram Nair", "18 May", "PT Session", 60, 750f, PaymentStatus.PAID),
            PayrollEntry("e10", "Neha Kapoor", "17 May", "PT Session", 60, 750f, PaymentStatus.PAID)
        )
    )
}
