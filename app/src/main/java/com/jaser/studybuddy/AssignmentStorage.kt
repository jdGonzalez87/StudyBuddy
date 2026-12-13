package com.jaser.studybuddy

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class Assignment(
    val id: String = UUID.randomUUID().toString(),
    var name: String,
    var course: String,
    var dueDate: String,
    var priority: String,
    var notes: String,
    var completed: Boolean = false
)

object AssignmentStorage {

    private const val PREFS_NAME = "StudyBuddyPrefs"
    private const val KEY_ASSIGNMENTS = "assignments"

    // Save all assignments
    fun saveAssignments(
        context: Context,
        assignments: List<Assignment>
    ) {
        val jsonArray = JSONArray()

        for (assignment in assignments) {

            val jsonObject = JSONObject()

            jsonObject.put("id", assignment.id)
            jsonObject.put("name", assignment.name)
            jsonObject.put("course", assignment.course)
            jsonObject.put("dueDate", assignment.dueDate)
            jsonObject.put("priority", assignment.priority)
            jsonObject.put("notes", assignment.notes)
            jsonObject.put("completed", assignment.completed)

            jsonArray.put(jsonObject)
        }

        val preferences = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        preferences.edit()
            .putString(KEY_ASSIGNMENTS, jsonArray.toString())
            .apply()
    }

    // Load saved assignments
    fun getAssignments(context: Context): MutableList<Assignment> {

        val assignments = mutableListOf<Assignment>()

        val preferences = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        val jsonString = preferences.getString(
            KEY_ASSIGNMENTS,
            "[]"
        ) ?: "[]"

        try {

            val jsonArray = JSONArray(jsonString)

            for (i in 0 until jsonArray.length()) {

                val jsonObject = jsonArray.getJSONObject(i)

                val assignment = Assignment(
                    id = jsonObject.optString("id"),
                    name = jsonObject.optString("name"),
                    course = jsonObject.optString("course"),
                    dueDate = jsonObject.optString("dueDate"),
                    priority = jsonObject.optString("priority"),
                    notes = jsonObject.optString("notes"),
                    completed = jsonObject.optBoolean(
                        "completed",
                        false
                    )
                )

                assignments.add(assignment)
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }

        return assignments
    }

    // Add a new assignment
    fun addAssignment(
        context: Context,
        assignment: Assignment
    ) {

        val assignments = getAssignments(context)

        assignments.add(assignment)

        saveAssignments(context, assignments)
    }

    // Update an existing assignment
    fun updateAssignment(
        context: Context,
        updatedAssignment: Assignment
    ) {

        val assignments = getAssignments(context)

        val index = assignments.indexOfFirst {
            it.id == updatedAssignment.id
        }

        if (index != -1) {

            assignments[index] = updatedAssignment

            saveAssignments(context, assignments)
        }
    }

    // Delete an assignment
    fun deleteAssignment(
        context: Context,
        assignmentId: String
    ) {

        val assignments = getAssignments(context)

        assignments.removeAll {
            it.id == assignmentId
        }

        saveAssignments(context, assignments)
    }

    // Count pending assignments
    fun getPendingCount(context: Context): Int {

        return getAssignments(context).count {
            !it.completed
        }
    }

    // Count completed assignments
    fun getCompletedCount(context: Context): Int {

        return getAssignments(context).count {
            it.completed
        }
    }
}
