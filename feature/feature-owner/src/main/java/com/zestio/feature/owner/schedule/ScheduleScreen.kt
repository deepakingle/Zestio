package com.zestio.feature.owner.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zestio.core.ui.components.ZestioCard
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioBorder
import com.zestio.core.ui.theme.ZestioError
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioSecondary
import com.zestio.core.ui.theme.ZestioSuccess
import com.zestio.core.ui.theme.ZestioSurface
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.core.ui.theme.ZestioWarning
import com.zestio.feature.owner.data.OwnerMockData
import com.zestio.feature.owner.domain.ClassCategory
import com.zestio.feature.owner.domain.ScheduleClass

private val DAYS = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

@Composable
fun ScheduleScreen() {
    var selectedDayIndex by remember { mutableIntStateOf(0) }
    val classes = OwnerMockData.scheduleClasses
    val selectedDay = DAYS[selectedDayIndex]
    val classesForDay = classes.filter { it.dayOfWeek == selectedDay }

    Scaffold(
        containerColor = ZestioBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ZestioSurface)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(
                    text = "Class Schedule",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = ZestioTextPrimary
                    )
                )
            }

            // Day tab bar
            ScrollableTabRow(
                selectedTabIndex = selectedDayIndex,
                containerColor = ZestioSurface,
                contentColor = ZestioPrimary,
                edgePadding = 8.dp,
                indicator = { tabPositions ->
                    if (selectedDayIndex < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedDayIndex]),
                            color = ZestioPrimary
                        )
                    }
                },
                divider = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(ZestioBorder)
                    )
                }
            ) {
                DAYS.forEachIndexed { index, day ->
                    val isSelected = index == selectedDayIndex
                    Tab(
                        selected = isSelected,
                        onClick = { selectedDayIndex = index },
                        text = {
                            Text(
                                text = day,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) ZestioPrimary else ZestioTextSecondary
                                )
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (classesForDay.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ZestioBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🏖️", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No classes scheduled",
                            style = MaterialTheme.typography.titleMedium.copy(color = ZestioTextPrimary)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Rest day for $selectedDay",
                            style = MaterialTheme.typography.bodySmall.copy(color = ZestioTextSecondary)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ZestioBackground),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "${classesForDay.size} class${if (classesForDay.size > 1) "es" else ""} today",
                            style = MaterialTheme.typography.labelMedium.copy(color = ZestioTextSecondary)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    items(classesForDay.sortedBy { it.startTime }) { cls ->
                        ScheduleClassCard(cls = cls)
                    }
                }
            }
        }
    }
}

@Composable
private fun ScheduleClassCard(cls: ScheduleClass) {
    val categoryColor = when (cls.category) {
        ClassCategory.YOGA -> ZestioPrimary
        ClassCategory.HIIT -> ZestioError
        ClassCategory.CYCLING -> ZestioSecondary
        ClassCategory.STRENGTH -> ZestioWarning
        ClassCategory.DANCE -> androidx.compose.ui.graphics.Color(0xFFFF69B4)
        ClassCategory.MEDITATION -> ZestioSuccess
    }
    val fillFraction = if (cls.maxCapacity > 0) cls.enrolledCount.toFloat() / cls.maxCapacity else 0f
    val fillColor = when {
        fillFraction >= 1f -> ZestioError
        fillFraction >= 0.8f -> ZestioWarning
        else -> ZestioSuccess
    }

    ZestioCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Color stripe
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(90.dp)
                    .background(categoryColor)
            )
            Column(modifier = Modifier.padding(14.dp).weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = cls.category.emoji, fontSize = 18.sp)
                        Column {
                            Text(
                                text = cls.name,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ZestioTextPrimary
                                )
                            )
                            Text(
                                text = cls.trainerName,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = ZestioTextSecondary
                                )
                            )
                        }
                    }
                    // Time badge
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = categoryColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = cls.startTime,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = categoryColor
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Duration
                    Text(
                        text = "${cls.durationMinutes} min",
                        style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
                    )
                    // Enrollment with color indicator
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(fillColor)
                        )
                        Text(
                            text = "${cls.enrolledCount}/${cls.maxCapacity}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = fillColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        if (cls.isFull) {
                            Text(
                                text = "FULL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = ZestioError,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp
                                )
                            )
                        } else {
                            Text(
                                text = "${cls.spotsLeft} spots left",
                                style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint)
                            )
                        }
                    }
                    // Category pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = categoryColor.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = cls.category.display,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = categoryColor,
                                fontSize = 9.sp
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
