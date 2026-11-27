package com.first72.ui.navigation

object Routes {
    const val HOME = "home"
    const val GUIDES = "guides"
    const val GUIDE_DETAIL = "guides/{guideId}"
    const val CHECKLIST = "checklist"
    const val EMERGENCY_KIT = "emergency_kit"
    const val AI_ASSISTANT = "ai_assistant"
    const val SETTINGS = "settings"
    const val FIRST_72_HOURS = "first_72_hours"
    const val FAMILY_PLAN = "family_plan"
    const val OFFLINE_CENTER = "offline_center"
    const val SOS_SAFETY = "sos_safety"

    fun guideDetail(guideId: String) = "guides/$guideId"
}
