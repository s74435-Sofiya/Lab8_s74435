package com.example.storagelab

import android.content.ContentValues
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask8Binding

class Task8Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask8Binding
    private val helper by lazy { DbHelper(this) }
    private val db by lazy { helper.writableDatabase }

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    private fun clearOutput() {
        b.tvOutput.text = ""
        b.lvStudents.adapter = null
    }

    private fun seedIfEmpty() {

        val empty = db.rawQuery(
            "SELECT COUNT(*) FROM students", null
        ).use {
            it.moveToFirst() && it.getInt(0) == 0
        }

        if (!empty) return

        listOf(
            "Bart" to "bart@fox.com",
            "Milhouse" to "milhouse@fox.com",
            "Lisa" to "lisa@fox.com",
            "Ralph" to "ralph@fox.com"
        ).forEach { (n, e) ->

            db.insert(
                "students",
                null,
                ContentValues().apply {
                    put("name", n)
                    put("email", e)
                }
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask8Binding.inflate(layoutInflater)
        setContentView(b.root)

        seedIfEmpty()

        // RUN PHASE - CURSOR LOOP
        b.btnLoop.setOnClickListener {

            clearOutput()

            db.rawQuery(
                "SELECT id, email FROM students ORDER BY id",
                null
            ).use { c ->

                if (c.moveToFirst()) {

                    do {
                        val id = c.getInt(
                            c.getColumnIndexOrThrow("id")
                        )

                        val email = c.getString(
                            c.getColumnIndexOrThrow("email")
                        )

                        show("$id: $email")

                    } while (c.moveToNext())

                } else {
                    show("No rows")
                }
            }
        }

        // INVESTIGATE - TRACE CURSOR
        b.btnTrace.setOnClickListener {

            clearOutput()

            db.rawQuery(
                "SELECT id, email FROM students ORDER BY id",
                null
            ).use { c ->

                show("count=${c.count}")
                show("pos=${c.position}")
                show("beforeFirst=${c.isBeforeFirst}")

                show(
                    "moveToFirst=${c.moveToFirst()} " +
                            "pos=${c.position} " +
                            "isFirst=${c.isFirst}"
                )

                show(
                    "moveToLast=${c.moveToLast()} " +
                            "pos=${c.position} " +
                            "isLast=${c.isLast}"
                )

                val moved = c.moveToPosition(2)

                show("moveToPosition(2)=$moved")

                if (moved) {
                    show("email=${c.getString(1)}")
                }

                show(
                    "moveToPosition(99)=" +
                            "${c.moveToPosition(99)} " +
                            "pos=${c.position}"
                )

                show("column 0 name = ${c.getColumnName(0)}")
            }
        }

        // INVESTIGATE - CURSOR ERRORS
        b.btnCrash.setOnClickListener {

            clearOutput()

            db.rawQuery(
                "SELECT id, email FROM students",
                null
            ).use { c ->

                try {
                    show(c.getString(1))
                } catch (e: Exception) {
                    show(
                        "${e.javaClass.simpleName}: ${e.message}"
                    )
                }

                try {
                    c.getColumnIndexOrThrow("nama")
                } catch (e: Exception) {
                    show(
                        "${e.javaClass.simpleName}: ${e.message}"
                    )
                }
            }
        }

        // MODIFICATION A - QUERY()
        b.btnQuery.setOnClickListener {

            clearOutput()

            db.query(
                "students",
                arrayOf("id", "email"),
                "name LIKE ?",
                arrayOf("L%"),
                null,
                null,
                "id DESC"
            ).use { c ->

                show("Query results: ${c.count}")

                while (c.moveToNext()) {
                    show("${c.getInt(0)}: ${c.getString(1)}")
                }
            }
        }

        // MODIFICATION B - REVERSE ORDER
        b.btnReverse.setOnClickListener {

            clearOutput()

            db.rawQuery(
                "SELECT id, email FROM students ORDER BY id",
                null
            ).use { c ->

                show("Reverse order:")

                if (c.moveToLast()) {

                    do {
                        show(
                            "${c.getInt(0)}: ${c.getString(1)}"
                        )
                    } while (c.moveToPrevious())

                } else {
                    show("No rows")
                }
            }
        }

        // MODIFICATION C - EMPTY RESULT
        b.btnEmpty.setOnClickListener {

            clearOutput()

            db.rawQuery(
                "SELECT id, email FROM students WHERE name LIKE ?",
                arrayOf("Z%")
            ).use { c ->

                show("Search: Z%")
                show("Count: ${c.count}")
                show("moveToFirst(): ${c.moveToFirst()}")

                if (c.count == 0) {
                    show("No rows found")
                }
            }
        }

        // MAKE PHASE - SEARCH AND LISTVIEW
        b.btnSearch.setOnClickListener {

            clearOutput()

            val term = b.etSearch.text.toString()
            val students = helper.search(term)

            val items = students.map {
                "${it.name} (${it.email})"
            }

            b.lvStudents.adapter = ArrayAdapter(
                this,
                android.R.layout.simple_list_item_1,
                items
            )

            show("Search: $term")
            show("Count: ${students.size}")

            if (students.isEmpty()) {
                show("No results")
            }
        }
    }

    override fun onDestroy() {
        helper.close()
        super.onDestroy()
    }
}