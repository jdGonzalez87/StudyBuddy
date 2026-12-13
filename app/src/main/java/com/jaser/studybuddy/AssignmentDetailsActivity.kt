package com.jaser.studybuddy

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class AssignmentDetailsActivity : AppCompatActivity() {

    private lateinit var detailsText: TextView
    private lateinit var completeButton: Button
    private lateinit var editButton: Button
    private lateinit var deleteButton: Button

    private var currentAssignment: Assignment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_assignment_details)

        detailsText = findViewById(R.id.tvAssignmentDetails)
        completeButton = findViewById(R.id.btnMarkComplete)
        editButton = findViewById(R.id.btnEditAssignment)
        deleteButton = findViewById(R.id.btnDeleteAssignment)

        val addButton =
            findViewById<Button>(R.id.btnAddAssignment)

        val homeButton =
            findViewById<Button>(R.id.btnHome)

        // Mark assignment complete or pending
        completeButton.setOnClickListener {
            toggleCompletion()
        }

        // Edit assignment information
        editButton.setOnClickListener {
            showEditDialog()
        }

        // Delete assignment
        deleteButton.setOnClickListener {
            confirmDelete()
        }

        // Add another assignment
        addButton.setOnClickListener {
            startActivity(
                Intent(this, AddAssignmentActivity::class.java)
            )
        }

        // Return to dashboard
        homeButton.setOnClickListener {
            goHome()
        }

        loadAssignment()
    }

    override fun onResume() {
        super.onResume()
        loadAssignment()
    }

    private fun loadAssignment() {

        val assignmentId =
            intent.getStringExtra("ASSIGNMENT_ID")

        currentAssignment =
            if (assignmentId != null) {
                AssignmentStorage.getAssignments(this)
                    .find { it.id == assignmentId }
            } else {
                null
            }

        displayAssignment()
    }

    private fun displayAssignment() {

        val assignment = currentAssignment

        if (assignment == null) {

            detailsText.text = "No Assignment Selected"

            completeButton.isEnabled = false
            editButton.isEnabled = false
            deleteButton.isEnabled = false

            return
        }

        completeButton.isEnabled = true
        editButton.isEnabled = true
        deleteButton.isEnabled = true

        val status =
            if (assignment.completed) "Completed" else "Pending"

        detailsText.text = """
            Assignment: ${assignment.name}

            Course: ${assignment.course}

            Due Date: ${assignment.dueDate}

            Priority: ${assignment.priority}

            Status: $status

            Notes:
            ${assignment.notes}
        """.trimIndent()

        completeButton.text =
            if (assignment.completed) {
                "Mark Pending"
            } else {
                "Mark Complete"
            }
    }

    private fun toggleCompletion() {

        val assignment = currentAssignment ?: return

        val updatedAssignment = assignment.copy(
            completed = !assignment.completed
        )

        AssignmentStorage.updateAssignment(
            this,
            updatedAssignment
        )

        currentAssignment = updatedAssignment

        displayAssignment()

        Toast.makeText(
            this,
            if (updatedAssignment.completed) {
                "Assignment Completed!"
            } else {
                "Assignment Marked Pending"
            },
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun showEditDialog() {

        val assignment = currentAssignment ?: return

        val scrollView = ScrollView(this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 20)
        }

        scrollView.addView(layout)

        fun createField(
            label: String,
            value: String
        ): EditText {

            val title = TextView(this).apply {
                text = label
                textSize = 16f
            }

            layout.addView(title)

            val input = EditText(this).apply {
                setText(value)
                setSingleLine(true)
            }

            layout.addView(input)

            return input
        }

        val nameInput = createField(
            "Assignment Name",
            assignment.name
        )

        val courseInput = createField(
            "Course Name",
            assignment.course
        )

        val dateInput = createField(
            "Due Date (MM/DD/YYYY)",
            assignment.dueDate
        )

        val priorityLabel = TextView(this).apply {
            text = "Priority"
            textSize = 16f
        }

        layout.addView(priorityLabel)

        val prioritySpinner = Spinner(this)

        val priorities = arrayOf(
            "Low",
            "Medium",
            "High"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            priorities
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        prioritySpinner.adapter = adapter

        val priorityIndex =
            priorities.indexOf(assignment.priority)

        prioritySpinner.setSelection(
            if (priorityIndex >= 0) priorityIndex else 0
        )

        layout.addView(prioritySpinner)

        val notesInput = createField(
            "Notes",
            assignment.notes
        )

        notesInput.setSingleLine(false)
        notesInput.minLines = 3
        notesInput.inputType =
            InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_MULTI_LINE

        val dialog = AlertDialog.Builder(this)
            .setTitle("Edit Assignment")
            .setView(scrollView)
            .setPositiveButton("Save Changes", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
            ).setOnClickListener {

                val name =
                    nameInput.text.toString().trim()

                val course =
                    courseInput.text.toString().trim()

                val date =
                    dateInput.text.toString().trim()

                val notes =
                    notesInput.text.toString().trim()

                if (name.isEmpty()) {
                    nameInput.error = "Enter assignment name"
                    return@setOnClickListener
                }

                if (course.isEmpty()) {
                    courseInput.error = "Enter course name"
                    return@setOnClickListener
                }

                if (date.isEmpty()) {
                    dateInput.error = "Enter due date"
                    return@setOnClickListener
                }

                val updatedAssignment = assignment.copy(
                    name = name,
                    course = course,
                    dueDate = date,
                    priority = prioritySpinner.selectedItem.toString(),
                    notes = notes
                )

                AssignmentStorage.updateAssignment(
                    this,
                    updatedAssignment
                )

                currentAssignment = updatedAssignment

                displayAssignment()

                Toast.makeText(
                    this,
                    "Assignment Updated!",
                    Toast.LENGTH_SHORT
                ).show()

                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun confirmDelete() {

        val assignment = currentAssignment ?: return

        AlertDialog.Builder(this)
            .setTitle("Delete Assignment")
            .setMessage(
                "Are you sure you want to delete " +
                        "\"${assignment.name}\"?"
            )
            .setPositiveButton("Delete") { _, _ ->

                AssignmentStorage.deleteAssignment(
                    this,
                    assignment.id
                )

                Toast.makeText(
                    this,
                    "Assignment Deleted",
                    Toast.LENGTH_SHORT
                ).show()

                goHome()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun goHome() {

        val intent = Intent(
            this,
            MainActivity::class.java
        )

        intent.addFlags(
            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
        )

        startActivity(intent)

        finish()
    }
}