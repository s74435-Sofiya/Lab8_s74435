package com.example.storagelab

import android.content.ContentValues
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask7Binding

class Task7Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask7Binding
    private val helper by lazy { DbHelper(this) }
    private val db by lazy { helper.writableDatabase }

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    private fun listStudents() {

        db.rawQuery(
            "SELECT id, name, email FROM students ORDER BY id",
            null
        ).use { c ->

            show("--- ${c.count} rows ---")

            while (c.moveToNext()) {
                show(
                    "${c.getInt(0)} | " +
                            "${c.getString(1)} | " +
                            c.getString(2)
                )
            }
        }
    }

    private fun emailExists(
        email: String,
        excludeId: String = ""
    ): Boolean {

        return db.rawQuery(
            "SELECT id FROM students WHERE email = ? AND id != ?",
            arrayOf(email, excludeId)
        ).use { c ->
            c.moveToFirst()
        }
    }

    private fun validInput(
        name: String,
        email: String
    ): Boolean {

        if (name.isBlank()) {
            show("Error: Name cannot be blank")
            return false
        }

        if (!email.contains("@")) {
            show("Error: Invalid email")
            return false
        }

        return true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask7Binding.inflate(layoutInflater)
        setContentView(b.root)

        // OPEN DATABASE
        show("Database version: ${db.version}")

        // INSERT SAMPLE STUDENTS
        b.btnSample.setOnClickListener {

            b.tvOutput.text = ""

            val students = listOf(
                "Bart" to "bart@fox.com",
                "Milhouse" to "milhouse@fox.com",
                "Lisa" to "lisa@fox.com",
                "Ralph" to "ralph@fox.com"
            )

            var inserted = 0

            for ((name, email) in students) {

                if (!emailExists(email)) {

                    val cv = ContentValues().apply {
                        put("name", name)
                        put("email", email)
                    }

                    if (db.insert("students", null, cv) != -1L) {
                        inserted++
                    }
                }
            }

            show("$inserted sample students inserted")
            listStudents()
        }

        // CREATE
        b.btnInsert.setOnClickListener {

            b.tvOutput.text = ""

            val name = b.etName.text.toString().trim()
            val email = b.etEmail.text.toString().trim()

            if (!validInput(name, email)) {
                return@setOnClickListener
            }

            if (emailExists(email)) {
                show("Error: Email already exists")
                return@setOnClickListener
            }

            val cv = ContentValues().apply {
                put("name", name)
                put("email", email)
            }

            val rowId = db.insert("students", null, cv)

            show(
                if (rowId == -1L)
                    "Insert failed"
                else
                    "New row, id = $rowId"
            )

            listStudents()
        }

        // READ
        b.btnList.setOnClickListener {
            b.tvOutput.text = ""
            listStudents()
        }

        // UPDATE
        b.btnUpdate.setOnClickListener {

            b.tvOutput.text = ""

            val id = b.etId.text.toString()
            val email = b.etEmail.text.toString().trim()

            if (!email.contains("@")) {
                show("Error: Invalid email")
                return@setOnClickListener
            }

            if (emailExists(email, id)) {
                show("Error: Email already exists")
                return@setOnClickListener
            }

            val cv = ContentValues().apply {
                put("email", email)
            }

            val n = db.update(
                "students",
                cv,
                "id = ?",
                arrayOf(id)
            )

            show("$n rows updated")
            listStudents()
        }

        // DELETE WITH CONFIRMATION
        b.btnDelete.setOnClickListener {

            val id = b.etId.text.toString()

            AlertDialog.Builder(this)
                .setTitle("Confirm Delete")
                .setMessage("Delete student ID $id?")
                .setPositiveButton("Delete") { _, _ ->

                    b.tvOutput.text = ""

                    val n = db.delete(
                        "students",
                        "id = ?",
                        arrayOf(id)
                    )

                    show("$n rows deleted")
                    listStudents()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        // UNSAFE SEARCH - LAB DEMONSTRATION ONLY
        b.btnSearchUnsafe.setOnClickListener {

            val q = b.etName.text.toString()

            try {

                db.rawQuery(
                    "SELECT id, name FROM students " +
                            "WHERE name = '$q'",
                    null
                ).use { c ->

                    show("[unsafe] ${c.count} results")
                }

            } catch (e: Exception) {
                show("SQL error: ${e.message}")
            }
        }

        // SAFE SEARCH
        b.btnSearchSafe.setOnClickListener {

            val q = b.etName.text.toString()

            db.rawQuery(
                "SELECT id, name FROM students WHERE name = ?",
                arrayOf(q)
            ).use { c ->

                show("[safe] ${c.count} results")
            }
        }

        // MODIFICATION B - REPLACE
        b.btnReplace.setOnClickListener {

            b.tvOutput.text = ""

            val id = b.etId.text.toString().toIntOrNull()
            val name = b.etName.text.toString().trim()
            val email = b.etEmail.text.toString().trim()

            if (id == null) {
                show("Error: Enter a valid ID")
                return@setOnClickListener
            }

            if (!validInput(name, email)) {
                return@setOnClickListener
            }

            if (emailExists(email, id.toString())) {
                show("Error: Email already exists")
                return@setOnClickListener
            }

            val cv = ContentValues().apply {
                put("id", id)
                put("name", name)
                put("email", email)
            }

            val result = db.replace("students", null, cv)

            show("Replace result: $result")
            listStudents()
        }

        // MODIFICATION C - EXECSQL UPDATE
        b.btnExecUpdate.setOnClickListener {

            b.tvOutput.text = ""

            val id = b.etId.text.toString()
            val email = b.etEmail.text.toString().trim()

            if (!email.contains("@")) {
                show("Error: Invalid email")
                return@setOnClickListener
            }

            if (emailExists(email, id)) {
                show("Error: Email already exists")
                return@setOnClickListener
            }

            db.execSQL(
                "UPDATE students SET email = ? WHERE id = ?",
                arrayOf<Any>(email, id)
            )

            show("execSQL update executed")
            listStudents()
        }

        // SHOW DATABASE COLUMNS
        b.btnSchema.setOnClickListener {

            b.tvOutput.text = ""

            show("Database version: ${db.version}")

            db.rawQuery(
                "PRAGMA table_info(students)",
                null
            ).use { c ->

                val index = c.getColumnIndexOrThrow("name")

                while (c.moveToNext()) {
                    show("Column: ${c.getString(index)}")
                }
            }

            listStudents()
        }

        b.btnClear.setOnClickListener {
            b.tvOutput.text = ""
        }
    }

    override fun onDestroy() {
        helper.close()
        super.onDestroy()
    }
}