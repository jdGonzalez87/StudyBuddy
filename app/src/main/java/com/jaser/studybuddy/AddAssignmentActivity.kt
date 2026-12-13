package com.jaser.studybuddy

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AddAssignmentActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_add_assignment)

        // Find the input fields
        val assignmentName =
            findViewById<EditText>(R.id.etAssignmentName)

        val courseName =
            findViewById<EditText>(R.id.etCourseName)

        val dueDate =
            findViewById<EditText>(R.id.etDueDate)

        val prioritySpinner =
            findViewById<Spinner>(R.id.spPriority)

        val notes =
            findViewById<EditText>(R.id.etNotes)

        val saveButton =
            findViewById<Button>(R.id.btnSave)

        // Set up priority dropdown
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

        // Save assignment button
        saveButton.setOnClickListener {

            val name = assignmentName.text.toString().trim()
            val course = courseName.text.toString().trim()
            val date = dueDate.text.toString().trim()
            val priority = prioritySpinner.selectedItem.toString()
            val noteText = notes.text.toString().trim()

            // Check required fields
            if (name.isEmpty()) {
                assignmentName.error = "Enter assignment name"
                return@setOnClickListener
            }

            if (course.isEmpty()) {
                courseName.error = "Enter course name"
                return@setOnClickListener
            }

            if (date.isEmpty()) {
                dueDate.error = "Enter due date"
                return@setOnClickListener
            }

            // Create assignment
            val newAssignment = Assignment(
                name = name,
                course = course,
                dueDate = date,
                priority = priority,
                notes = noteText,
                completed = false
            )

            // Save assignment permanently
            AssignmentStorage.addAssignment(
                this,
                newAssignment
            )

            Toast.makeText(
                this,
                "Assignment Saved!",
                Toast.LENGTH_SHORT
            ).show()

            // Open Assignment Details
            val intent = Intent(
                this,
                AssignmentDetailsActivity::class.java
            )

            // Pass the saved assignment ID
            intent.putExtra(
                "ASSIGNMENT_ID",
                newAssignment.id
            )

            // Keep existing data transfer working
            intent.putExtra("ASSIGNMENT_NAME", name)
            intent.putExtra("COURSE_NAME", course)
            intent.putExtra("DUE_DATE", date)
            intent.putExtra("PRIORITY", priority)
            intent.putExtra("NOTES", noteText)

            startActivity(intent)

            finish()
        }
    }
}