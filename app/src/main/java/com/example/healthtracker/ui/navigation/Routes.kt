package com.example.healthtracker.ui.navigation

object Routes {
    const val Launch = "launch"
    const val Splash = "splash"
    const val Login = "login"
    const val Signup = "signup"
    const val Home = "home"
    const val LedControl = "led_control/{lightId}"
    const val Schedule = "schedule/{lightId}"
    const val Loop = "loop/{lightId}"
    const val SetTime = "set_time/{lightId}"
    const val RoomSelection = "room_selection"
    
    // New Routine Flow
    const val RoutineLanding = "routine_landing"
    const val RoutineTemplates = "routine_templates"
    const val EditRoutine = "edit_routine"
}
