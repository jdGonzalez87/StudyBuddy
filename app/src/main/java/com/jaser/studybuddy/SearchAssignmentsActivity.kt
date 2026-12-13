package com.jaser.studybuddy

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SearchAssignmentsActivity : AppCompatActivity() {

    private lateinit var searchInput: EditText
    private lateinit var resultsContainer: LinearLayout
    private lateinit var noResults: TextView

    private var assignments = listOf<Assignment>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search_assignments)

        searchInput = findViewById(R.id.etSearch)
        resultsContainer = findViewById(R.id.searchResultsContainer)
        noResults = findViewById(R.id.tvNoResults)

        val addButton =
            findViewById<Button>(R.id.btnAddAssignment)

        val homeButton =
            findViewById<Button>(R.id.btnHome)

        // Open Add Assignment screen
        addButton.setOnClickListener {
            startActivity(
                Intent(this, AddAssignmentActivity::class.java)
            )
        }

        // Return to Home Dashboard
        homeButton.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
            startActivity(intent)
            finish()
        }

        // Search while typing
        searchInput.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                filterAssignments(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    override fun onResume() {
        super.onResume()

        // Reload saved assignments
        assignments = AssignmentStorage.getAssignments(this)

        filterAssignments(searchInput.text.toString())
    }

    private fun filterAssignments(query: String) {

        val filtered = assignments.filter {
            it.name.contains(query, ignoreCase = true) ||
                    it.course.contains(query, ignoreCase = true)
        }

        displayAssignments(filtered)
    }

    private fun displayAssignments(list: List<Assignment>) {

        resultsContainer.removeAllViews()

        if (list.isEmpty()) {

            noResults.text =
                if (assignments.isEmpty()) {
                    "No assignments added yet."
                } else {
                    "No matching assignments found."
                }

            // Move empty message back into container
            (noResults.parent as? LinearLayout)
                ?.removeView(noResults)

            resultsContainer.addView(noResults)
            return
        }

        for (assignment in list) {

            val card = TextView(this)

            val status =
                if (assignment.completed) "Completed" else "Pending"

            card.text =
                "${assignment.name}\n" +
                        "Course: ${assignment.course}\n" +
                        "Due: ${assignment.dueDate}\n" +
                        "Priority: ${assignment.priority}\n" +
                        "Status: $status"

            card.setTextColor(Color.WHITE)
            card.textSize = 16f
            card.setPadding(24, 24, 24, 24)
            card.setBackgroundColor(
                Color.parseColor("#333333")
            )

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.bottomMargin = 16
            card.layoutParams = params

            // Open selected assignment
            card.setOnClickListener {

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

            resultsContainer.addView(card)
        }
    }
}