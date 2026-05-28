package com.zestio.feature.owner.data

import com.zestio.feature.owner.domain.ActivityItem
import com.zestio.feature.owner.domain.ActivityType
import com.zestio.feature.owner.domain.CheckedInMember
import com.zestio.feature.owner.domain.ClassCategory
import com.zestio.feature.owner.domain.GymKpis
import com.zestio.feature.owner.domain.Member
import com.zestio.feature.owner.domain.MemberStatus
import com.zestio.feature.owner.domain.OwnerDashboardData
import com.zestio.feature.owner.domain.RevenueEntry
import com.zestio.feature.owner.domain.ScheduleClass
import com.zestio.feature.owner.domain.StaffMember
import com.zestio.feature.owner.domain.StaffRole

object OwnerMockData {

    // ── Members currently on the floor ───────────────────────────────────────
    val checkedInMembers = listOf(
        CheckedInMember("Rahul Verma",   "RV", "9:00 AM",  "Premium Annual"),
        CheckedInMember("Sneha Patel",   "SP", "9:15 AM",  "Premium Monthly"),
        CheckedInMember("Vikram Nair",   "VN", "9:30 AM",  "Basic Monthly"),
        CheckedInMember("Ananya Iyer",   "AI", "10:00 AM", "Basic Monthly"),
        CheckedInMember("Amit Gupta",    "AG", "10:15 AM", "Premium Quarterly"),
        CheckedInMember("Pooja Sharma",  "PS", "10:30 AM", "Annual"),
        CheckedInMember("Kiran Rao",     "KR", "10:45 AM", "Basic Monthly"),
        CheckedInMember("Divya Menon",   "DM", "11:00 AM", "Premium Monthly")
    )

    // ── Class schedule ────────────────────────────────────────────────────────
    val scheduleClasses = listOf(
        ScheduleClass("c1",  "Morning Yoga",          "Priya Sharma", "6:00 AM",  60, "Mon", 18, 20, ClassCategory.YOGA),
        ScheduleClass("c2",  "HIIT Blast",            "Karan Mehta",  "7:00 AM",  45, "Mon", 22, 25, ClassCategory.HIIT),
        ScheduleClass("c3",  "Strength Fundamentals", "Karan Mehta",  "9:00 AM",  60, "Mon", 15, 20, ClassCategory.STRENGTH),
        ScheduleClass("c4",  "Meditation Flow",       "Priya Sharma", "6:00 PM",  45, "Mon", 10, 15, ClassCategory.MEDITATION),
        ScheduleClass("c5",  "Zumba Fiesta",          "Priya Sharma", "7:00 AM",  60, "Tue", 20, 25, ClassCategory.DANCE),
        ScheduleClass("c6",  "Cycling Burn",          "Karan Mehta",  "8:00 AM",  45, "Tue", 16, 20, ClassCategory.CYCLING),
        ScheduleClass("c7",  "Power Yoga",            "Priya Sharma", "6:00 PM",  60, "Tue", 14, 20, ClassCategory.YOGA),
        ScheduleClass("c8",  "HIIT Blast",            "Karan Mehta",  "7:00 AM",  45, "Wed", 24, 25, ClassCategory.HIIT),
        ScheduleClass("c9",  "Core & Flexibility",    "Priya Sharma", "9:00 AM",  45, "Wed", 12, 20, ClassCategory.YOGA),
        ScheduleClass("c10", "Evening Cycling",       "Karan Mehta",  "6:00 PM",  45, "Wed", 18, 20, ClassCategory.CYCLING),
        ScheduleClass("c11", "Morning Yoga",          "Priya Sharma", "6:00 AM",  60, "Thu", 17, 20, ClassCategory.YOGA),
        ScheduleClass("c12", "Strength Advanced",     "Karan Mehta",  "7:00 AM",  60, "Thu", 14, 20, ClassCategory.STRENGTH),
        ScheduleClass("c13", "Zumba Dance",           "Priya Sharma", "6:00 PM",  60, "Fri", 22, 25, ClassCategory.DANCE),
        ScheduleClass("c14", "HIIT Blast",            "Karan Mehta",  "7:00 AM",  45, "Fri", 25, 25, ClassCategory.HIIT),
        ScheduleClass("c15", "Weekend Yoga",          "Priya Sharma", "8:00 AM",  75, "Sat", 20, 20, ClassCategory.YOGA),
        ScheduleClass("c16", "Full Body Burn",        "Karan Mehta",  "10:00 AM", 60, "Sat", 18, 25, ClassCategory.HIIT),
        ScheduleClass("c17", "Relaxation Flow",       "Priya Sharma", "9:00 AM",  60, "Sun", 15, 20, ClassCategory.MEDITATION)
    )

    // ── Dashboard ─────────────────────────────────────────────────────────────
    val dashboard = OwnerDashboardData(
        gymName = "IronPeak Fitness",
        kpis = GymKpis(
            activeMembers = 347,
            activeMembersChange = 8.2f,
            mrr = 693400f,
            mrrChange = 12.5f,
            churnRisk = 14,
            newMembersThisMonth = 28,
            avgSessionDuration = 58
        ),
        revenueChart = listOf(
            RevenueEntry("Nov", 520000f), RevenueEntry("Dec", 610000f),
            RevenueEntry("Jan", 580000f), RevenueEntry("Feb", 640000f),
            RevenueEntry("Mar", 690000f), RevenueEntry("Apr", 693400f)
        ),
        recentActivity = listOf(
            ActivityItem("a1", ActivityType.CHECK_IN,     "Rahul Verma",   "Checked in",              "2 min ago"),
            ActivityItem("a2", ActivityType.NEW_MEMBER,   "Sneha Patel",   "Joined Premium Plan",     "15 min ago"),
            ActivityItem("a3", ActivityType.PAYMENT,      "Amit Gupta",    "Paid ₹4,999 — Quarterly", "1 hr ago"),
            ActivityItem("a4", ActivityType.RENEWAL,      "Pooja Sharma",  "Renewed Annual Plan",     "2 hr ago"),
            ActivityItem("a5", ActivityType.CHECK_IN,     "Vikram Nair",   "Checked in",              "2 hr ago"),
            ActivityItem("a6", ActivityType.EXPIRY,       "Deepak Singh",  "Plan expires in 3 days",  "3 hr ago"),
            ActivityItem("a7", ActivityType.NEW_MEMBER,   "Ananya Iyer",   "Joined Basic Plan",       "5 hr ago"),
            ActivityItem("a8", ActivityType.CANCELLATION, "Ravi Kumar",    "Cancelled membership",    "Yesterday")
        ),
        todayCheckins = 42,
        floorCapacity = 80,
        currentOccupancy = 28,
        checkedInMembers = checkedInMembers
    )

    // ── Staff ──────────────────────────────────────────────────────────────────
    val staff = listOf(
        StaffMember("s1", "Priya Sharma",   StaffRole.TRAINER,      "priya@ironpeak.com",  "+91-9876543001", 18, 72, 4.8f, true,  "Jan 2023"),
        StaffMember("s2", "Karan Mehta",    StaffRole.TRAINER,      "karan@ironpeak.com",  "+91-9876543002", 14, 56, 4.5f, true,  "Mar 2023"),
        StaffMember("s3", "Dr. Meera Iyer", StaffRole.DIETITIAN,    "meera@ironpeak.com",  "+91-9876543003", 22, 44, 4.9f, true,  "Nov 2022"),
        StaffMember("s4", "Anjali Nair",    StaffRole.RECEPTIONIST, "anjali@ironpeak.com", "+91-9876543004",  0,  0, 4.6f, true,  "Jun 2023"),
        StaffMember("s5", "Suresh Pillai",  StaffRole.TRAINER,      "suresh@ironpeak.com", "+91-9876543005", 10, 40, 4.2f, false, "Aug 2022")
    )

    // ── Members ────────────────────────────────────────────────────────────────
    val members = listOf(
        Member("m1", "Rahul Verma",  "rahul@email.com",  "+91-9011111111", "Premium Annual",    "Dec 2025",  87, "Today",      MemberStatus.ACTIVE,        0f),
        Member("m2", "Sneha Patel",  "sneha@email.com",  "+91-9022222222", "Premium Monthly",   "Jun 2025",  12, "Today",      MemberStatus.ACTIVE,        0f),
        Member("m3", "Deepak Singh", "deepak@email.com", "+91-9033333333", "Basic Monthly",     "May 2025",  45, "3 days ago", MemberStatus.EXPIRING_SOON, 0f),
        Member("m4", "Riya Kapoor",  "riya@email.com",   "+91-9044444444", "Quarterly",         "Apr 2025",  31, "1 week ago", MemberStatus.OVERDUE,       2499f),
        Member("m5", "Amit Gupta",   "amit@email.com",   "+91-9055555555", "Premium Quarterly", "Jul 2025",  60, "Yesterday",  MemberStatus.ACTIVE,        0f),
        Member("m6", "Pooja Sharma", "pooja@email.com",  "+91-9066666666", "Annual",            "May 2026", 110, "2 days ago", MemberStatus.ACTIVE,        0f),
        Member("m7", "Vikram Nair",  "vikram@email.com", "+91-9077777777", "Basic Monthly",     "Jun 2025",  22, "Today",      MemberStatus.ACTIVE,        0f),
        Member("m8", "Ananya Iyer",  "ananya@email.com", "+91-9088888888", "Basic Monthly",     "Jun 2025",   1, "Today",      MemberStatus.ACTIVE,        0f)
    )
}
