package com.musclelog.app.ui.navigation

object Routes {
    const val BODY = "body"
    const val TODAY = "today"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val SPLIT_EDITOR = "split/{splitId}"
    fun splitEditor(splitId: String) = "split/$splitId"
    const val SPLIT_DAY = "split/{splitId}/day/{dayIndex}"
    fun splitDay(splitId: String, dayIndex: Int) = "split/$splitId/day/$dayIndex"
    const val MUSCLE_LIST = "muscle_list"

    const val MUSCLE = "muscle/{muscleId}"
    fun muscle(muscleId: Long) = "muscle/$muscleId"

    const val EXERCISE = "exercise/{exerciseId}?sessionId={sessionId}&tab={tab}"
    fun exercise(exerciseId: Long, sessionId: Long? = null, tab: Int = 0): String {
        val sid = sessionId ?: -1L
        return "exercise/$exerciseId?sessionId=$sid&tab=$tab"
    }

    const val EXERCISE_EDITOR = "exercise_editor?exerciseId={exerciseId}&primaryMuscleId={primaryMuscleId}"
    fun exerciseEditor(exerciseId: Long? = null, primaryMuscleId: Long? = null): String {
        val eid = exerciseId ?: -1L
        val mid = primaryMuscleId ?: -1L
        return "exercise_editor?exerciseId=$eid&primaryMuscleId=$mid"
    }

    const val SESSION_DETAIL = "session/{sessionId}"
    fun sessionDetail(sessionId: Long) = "session/$sessionId"

    const val EXERCISE_PICKER = "exercise_picker"
}
