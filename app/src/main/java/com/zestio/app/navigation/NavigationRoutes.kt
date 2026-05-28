package com.zestio.app.navigation

sealed class NavigationRoutes {

    sealed class Auth(val route: String) : NavigationRoutes() {
        object Graph : Auth("auth_graph")
        object Splash : Auth("auth/splash")
        object Login : Auth("auth/login")
        object Onboarding : Auth("auth/onboarding")
        object RoleSelect : Auth("auth/role_select")
    }

    sealed class Owner(val route: String) : NavigationRoutes() {
        object Graph : Owner("owner_graph")
        object Dashboard : Owner("owner/dashboard")
        object Staff : Owner("owner/staff")
        object Membership : Owner("owner/membership")
        object Pos : Owner("owner/pos")
        object Schedule : Owner("owner/schedule")
    }

    sealed class Trainer(val route: String) : NavigationRoutes() {
        object Graph : Trainer("trainer_graph")
        object Roster : Trainer("trainer/roster")
        object ProgramBuilder : Trainer("trainer/program_builder")
        object Chat : Trainer("trainer/chat")
        object Payroll : Trainer("trainer/payroll")
    }

    sealed class Dietitian(val route: String) : NavigationRoutes() {
        object Graph : Dietitian("dietitian_graph")
        object Clients : Dietitian("dietitian/clients")
        object MealBuilder : Dietitian("dietitian/meal_builder")
        object Library : Dietitian("dietitian/library")
        object Compliance : Dietitian("dietitian/compliance")
    }

    sealed class Trainee(val route: String) : NavigationRoutes() {
        object Graph : Trainee("trainee_graph")
        object Home : Trainee("trainee/home")
        object Workout : Trainee("trainee/workout")
        object MealLogger : Trainee("trainee/meal_logger")
        object Progress : Trainee("trainee/progress")
        object Profile : Trainee("trainee/profile")
    }
}
