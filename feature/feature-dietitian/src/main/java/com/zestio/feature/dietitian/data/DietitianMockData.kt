package com.zestio.feature.dietitian.data

import com.zestio.feature.dietitian.domain.ClientCompliance
import com.zestio.feature.dietitian.domain.DayCompliance
import com.zestio.feature.dietitian.domain.DayStatus
import com.zestio.feature.dietitian.domain.DietClient
import com.zestio.feature.dietitian.domain.DietClientStatus
import com.zestio.feature.dietitian.domain.FoodCategory
import com.zestio.feature.dietitian.domain.FoodItem
import com.zestio.feature.dietitian.domain.MealItem
import com.zestio.feature.dietitian.domain.MealPlan
import com.zestio.feature.dietitian.domain.MealPlanDay
import com.zestio.feature.dietitian.domain.PlannedMeal

object DietitianMockData {

    val clients = listOf(
        DietClient(
            id = "dc1", name = "Rohan Mehta", age = 28, gender = "Male",
            goal = "Fat Loss", currentWeight = 84f, targetWeight = 75f, heightCm = 175,
            assignedPlanName = "High Protein Deficit", compliancePercent = 88,
            lastCheckIn = "Today", medicalNotes = "None",
            status = DietClientStatus.ACTIVE
        ),
        DietClient(
            id = "dc2", name = "Priya Sharma", age = 25, gender = "Female",
            goal = "Muscle Gain", currentWeight = 55f, targetWeight = 60f, heightCm = 163,
            assignedPlanName = "Lean Bulk Plan", compliancePercent = 72,
            lastCheckIn = "2 days ago", medicalNotes = "Lactose intolerant",
            status = DietClientStatus.ACTIVE
        ),
        DietClient(
            id = "dc3", name = "Anjali Gupta", age = 32, gender = "Female",
            goal = "PCOS Management", currentWeight = 70f, targetWeight = 63f, heightCm = 160,
            assignedPlanName = "Low GI Anti-inflammatory", compliancePercent = 55,
            lastCheckIn = "5 days ago", medicalNotes = "PCOS, Insulin resistance",
            status = DietClientStatus.NEEDS_REVIEW
        ),
        DietClient(
            id = "dc4", name = "Sanjay Kumar", age = 45, gender = "Male",
            goal = "Diabetes Management", currentWeight = 88f, targetWeight = 80f, heightCm = 172,
            assignedPlanName = "Diabetic Friendly Low Carb", compliancePercent = 91,
            lastCheckIn = "Yesterday", medicalNotes = "Type 2 Diabetes, on Metformin",
            status = DietClientStatus.ACTIVE
        ),
        DietClient(
            id = "dc5", name = "Meera Joshi", age = 22, gender = "Female",
            goal = "General Wellness", currentWeight = 52f, targetWeight = 55f, heightCm = 158,
            assignedPlanName = "Balanced 1800 kcal", compliancePercent = 0,
            lastCheckIn = "—", medicalNotes = "None",
            status = DietClientStatus.NEW
        )
    )

    val mealPlans = listOf(
        MealPlan(
            id = "mp1", name = "High Protein Deficit", goal = "Fat Loss",
            totalCalories = 1800, proteinG = 160, carbsG = 140, fatG = 50,
            assignedCount = 2,
            days = listOf(
                MealPlanDay("Monday", listOf(
                    PlannedMeal("Breakfast", "7:30 AM", listOf(
                        MealItem("Egg Whites", "6 eggs", 102, 21f),
                        MealItem("Oats", "50g", 188, 6f),
                        MealItem("Banana", "1 medium", 89, 1f)
                    )),
                    PlannedMeal("Lunch", "1:00 PM", listOf(
                        MealItem("Grilled Chicken", "150g", 247, 46f),
                        MealItem("Brown Rice", "100g cooked", 130, 3f),
                        MealItem("Mixed Salad", "100g", 25, 2f)
                    )),
                    PlannedMeal("Snack", "4:30 PM", listOf(
                        MealItem("Greek Yogurt", "150g", 100, 17f),
                        MealItem("Almonds", "20g", 116, 4f)
                    )),
                    PlannedMeal("Dinner", "8:00 PM", listOf(
                        MealItem("Paneer", "100g", 265, 18f),
                        MealItem("Mixed Vegetables", "200g", 70, 4f),
                        MealItem("Chapati", "2 pcs", 140, 4f)
                    ))
                )),
                MealPlanDay("Tuesday", listOf(
                    PlannedMeal("Breakfast", "7:30 AM", listOf(
                        MealItem("Moong Dal Chilla", "3 pcs", 180, 12f),
                        MealItem("Curd", "100g", 60, 3f)
                    )),
                    PlannedMeal("Lunch", "1:00 PM", listOf(
                        MealItem("Dal + Rice", "1 cup each", 300, 14f),
                        MealItem("Cucumber Salad", "100g", 15, 1f)
                    )),
                    PlannedMeal("Snack", "4:30 PM", listOf(
                        MealItem("Protein Shake", "1 scoop", 120, 25f)
                    )),
                    PlannedMeal("Dinner", "8:00 PM", listOf(
                        MealItem("Fish Curry (light)", "150g", 200, 30f),
                        MealItem("Quinoa", "80g cooked", 111, 4f)
                    ))
                ))
            )
        ),
        MealPlan(
            id = "mp2", name = "Lean Bulk Plan", goal = "Muscle Gain",
            totalCalories = 2400, proteinG = 180, carbsG = 260, fatG = 70,
            assignedCount = 1,
            days = listOf(
                MealPlanDay("Monday", listOf(
                    PlannedMeal("Breakfast", "7:00 AM", listOf(
                        MealItem("Whole Eggs", "4 eggs", 280, 24f),
                        MealItem("Multigrain Toast", "3 slices", 210, 8f),
                        MealItem("Milk", "300ml", 150, 10f)
                    )),
                    PlannedMeal("Pre-Workout", "5:30 PM", listOf(
                        MealItem("Banana", "2 medium", 178, 2f),
                        MealItem("Peanut Butter", "2 tbsp", 188, 8f)
                    )),
                    PlannedMeal("Post-Workout", "8:00 PM", listOf(
                        MealItem("Whey Protein", "1.5 scoop", 180, 37f),
                        MealItem("Dextrose", "30g", 120, 0f)
                    )),
                    PlannedMeal("Dinner", "9:30 PM", listOf(
                        MealItem("Chicken Breast", "200g", 330, 62f),
                        MealItem("Sweet Potato", "200g", 172, 4f),
                        MealItem("Broccoli", "150g", 51, 4f)
                    ))
                ))
            )
        )
    )

    val foodLibrary = listOf(
        FoodItem("f1", "Chicken Breast", FoodCategory.PROTEIN, 165, 31f, 0f, 3.6f, 0f, "100g", listOf("high-protein", "lean")),
        FoodItem("f2", "Eggs (whole)", FoodCategory.PROTEIN, 155, 13f, 1.1f, 11f, 0f, "1 large (50g)", listOf("complete-protein")),
        FoodItem("f3", "Paneer", FoodCategory.PROTEIN, 265, 18f, 1.2f, 20f, 0f, "100g", listOf("vegetarian", "calcium")),
        FoodItem("f4", "Salmon", FoodCategory.PROTEIN, 208, 20f, 0f, 13f, 0f, "100g", listOf("omega-3", "fatty-fish")),
        FoodItem("f5", "Brown Rice", FoodCategory.CARBS, 130, 2.7f, 28f, 1f, 1.8f, "100g cooked", listOf("whole-grain", "complex-carb")),
        FoodItem("f6", "Oats", FoodCategory.CARBS, 389, 17f, 66f, 7f, 10.6f, "100g dry", listOf("high-fiber", "complex-carb")),
        FoodItem("f7", "Sweet Potato", FoodCategory.CARBS, 86, 1.6f, 20f, 0.1f, 3f, "100g", listOf("low-gi", "vitamin-a")),
        FoodItem("f8", "Avocado", FoodCategory.FAT, 160, 2f, 9f, 15f, 7f, "100g", listOf("healthy-fat", "monounsaturated")),
        FoodItem("f9", "Almonds", FoodCategory.FAT, 579, 21f, 22f, 50f, 12f, "30g (handful)", listOf("nuts", "vitamin-e")),
        FoodItem("f10", "Spinach", FoodCategory.VEGETABLE, 23, 2.9f, 3.6f, 0.4f, 2.2f, "100g", listOf("iron", "folate")),
        FoodItem("f11", "Broccoli", FoodCategory.VEGETABLE, 34, 2.8f, 7f, 0.4f, 2.6f, "100g", listOf("vitamin-c", "cruciferous")),
        FoodItem("f12", "Banana", FoodCategory.FRUIT, 89, 1.1f, 23f, 0.3f, 2.6f, "1 medium (120g)", listOf("potassium", "energy")),
        FoodItem("f13", "Greek Yogurt", FoodCategory.DAIRY, 100, 17f, 6f, 0.4f, 0f, "150g", listOf("probiotic", "high-protein")),
        FoodItem("f14", "Milk", FoodCategory.DAIRY, 61, 3.2f, 4.8f, 3.3f, 0f, "100ml", listOf("calcium", "vitamin-d")),
        FoodItem("f15", "Whey Protein", FoodCategory.SUPPLEMENT, 120, 25f, 3f, 1.5f, 0f, "1 scoop (30g)", listOf("fast-absorbing", "post-workout")),
        FoodItem("f16", "Green Tea", FoodCategory.BEVERAGE, 2, 0f, 0f, 0f, 0f, "240ml", listOf("antioxidant", "metabolism"))
    )

    val complianceData = listOf(
        ClientCompliance(
            clientId = "dc1", clientName = "Rohan Mehta",
            overallPercent = 88, streakDays = 5,
            weeklyRecords = listOf(
                DayCompliance("Mon 19", 4, 4, 1820, 1800, 8, DayStatus.COMPLIANT),
                DayCompliance("Tue 20", 4, 4, 1790, 1800, 7, DayStatus.COMPLIANT),
                DayCompliance("Wed 21", 3, 4, 1400, 1800, 6, DayStatus.PARTIAL),
                DayCompliance("Thu 22", 4, 4, 1850, 1800, 8, DayStatus.COMPLIANT),
                DayCompliance("Fri 23", 4, 4, 1780, 1800, 9, DayStatus.COMPLIANT),
                DayCompliance("Sat 24", 2, 4, 900, 1800, 4, DayStatus.PARTIAL),
                DayCompliance("Sun 25", 0, 4, 0, 1800, 0, DayStatus.FUTURE)
            )
        ),
        ClientCompliance(
            clientId = "dc3", clientName = "Anjali Gupta",
            overallPercent = 55, streakDays = 1,
            weeklyRecords = listOf(
                DayCompliance("Mon 19", 2, 4, 1100, 1600, 4, DayStatus.PARTIAL),
                DayCompliance("Tue 20", 0, 4, 0, 1600, 1, DayStatus.MISSED),
                DayCompliance("Wed 21", 4, 4, 1580, 1600, 7, DayStatus.COMPLIANT),
                DayCompliance("Thu 22", 1, 4, 600, 1600, 2, DayStatus.MISSED),
                DayCompliance("Fri 23", 3, 4, 1400, 1600, 5, DayStatus.PARTIAL),
                DayCompliance("Sat 24", 0, 4, 0, 1600, 0, DayStatus.MISSED),
                DayCompliance("Sun 25", 0, 4, 0, 1600, 0, DayStatus.FUTURE)
            )
        )
    )
}
