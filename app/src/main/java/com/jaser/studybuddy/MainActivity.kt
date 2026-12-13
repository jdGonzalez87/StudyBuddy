package com.jaser.studybuddy

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar

class MainActivity : AppCompatActivity() {

    private lateinit var pendingCount: TextView
    private lateinit var completedCount: TextView
    private lateinit var assignmentsContainer: LinearLayout
    private lateinit var noAssignments: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        // Set up StudyBuddy Toolbar

        val toolbar =
            findViewById<Toolbar>(R.id.studyBuddyToolbar)

        setSupportActionBar(toolbar)

        supportActionBar?.setDisplayShowTitleEnabled(false)

        // Connect dashboard elements

        pendingCount =
            findViewById(R.id.tvPendingCount)

        completedCount =
            findViewById(R.id.tvCompletedCount)

        assignmentsContainer =
            findViewById(R.id.assignmentsContainer)

        noAssignments =
            findViewById(R.id.tvNoAssignments)

        val addButton =
            findViewById<Button>(R.id.btnAddAssignment)

        val searchButton =
            findViewById<Button>(R.id.btnSearchAssignments)

        // Open Add Assignment screen

        addButton.setOnClickListener {

            val intent = Intent(
                this,
                AddAssignmentActivity::class.java
            )

            startActivity(intent)
        }

        // Open Search Assignments screen

        searchButton.setOnClickListener {

            val intent = Intent(
                this,
                SearchAssignmentsActivity::class.java
            )

            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()

        loadDashboard()
    }

    private fun loadDashboard() {

        // Load saved assignments

        val assignments =
            AssignmentStorage.getAssignments(this)

        // Update pending counter

        pendingCount.text =
            assignments.count {
                !it.completed
            }.toString()

        // Update completed counter

        completedCount.text =
            assignments.count {
                it.completed
            }.toString()

        // Clear previous assignment cards

        assignmentsContainer.removeAllViews()

        // Show pending assignments only

        val upcomingAssignments =
            assignments.filter {
                !it.completed
            }

        // Display empty state

        if (upcomingAssignments.isEmpty()) {

            noAssignments.text =
                "No upcoming assignments.\n" +
                        "Tap Add Assignment to get started."

            (noAssignments.parent as? LinearLayout)
                ?.removeView(noAssignments)

            assignmentsContainer.addView(noAssignments)

            return
        }

        // Display saved assignments

        for (assignment in upcomingAssignments) {

            val assignmentCard = TextView(this)

            assignmentCard.text =
                "${assignment.name}\n" +
                        "Course: ${assignment.course}\n" +
                        "Due: ${assignment.dueDate}\n" +
                        "Priority: ${assignment.priority}"

            assignmentCard.setTextColor(Color.WHITE)

            assignmentCard.textSize = 16f

            assignmentCard.setPadding(
                20,
                20,
                20,
                20
            )

            assignmentCard.setBackgroundColor(
                Color.parseColor("#333333")
            )

            // Assignment card spacing

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.bottomMargin = 16

            assignmentCard.layoutParams = params

            // Open selected assignment

            assignmentCard.setOnClickListener {

                val intent = Intent(
                    this,
                    AssignmentDetailsActivity::class.java
                )

                intent.putExtra(
                    "ASSIGNMENT_ID",
                    assignment.id
                )

                intent.putExtra(
                    "ASSIGNMENT_NAME",
                    assignment.name
                )

                intent.putExtra(
                    "COURSE_NAME",
                    assignment.course
                )

                intent.putExtra(
                    "DUE_DATE",
                    assignment.dueDate
                )

                intent.putExtra(
                    "PRIORITY",
                    assignment.priority
                )

                intent.putExtra(
                    "NOTES",
                    assignment.notes
                )

                startActivity(intent)
            }

            assignmentsContainer.addView(
                assignmentCard
            )
        }
    }
}