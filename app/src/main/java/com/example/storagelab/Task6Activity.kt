package com.example.storagelab

import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask6Binding

class Task6Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask6Binding
    private lateinit var db: SQLiteDatabase

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    private fun openDb() {
        if (!::db.isInitialized || !db.isOpen) {
            db = openOrCreateDatabase(
                "school", MODE_PRIVATE, null
            )
        }
    }

    private fun createStudents() {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS students (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT, email TEXT)"
        )
    }

    private fun insertStudents(broken: Boolean = false) {

        db.execSQL(
            "INSERT INTO students (name, email) " +
                    "VALUES ('Bart', 'bart@fox.com')"
        )

        db.execSQL(
            "INSERT INTO students (name, email) " +
                    "VALUES ('Milhouse', 'milhouse@fox.com')"
        )

        if (broken) {
            db.execSQL("INSRT INTO students VALUES (1)")
        } else {
            db.execSQL(
                "INSERT INTO students (name, email) " +
                        "VALUES ('Lisa', 'lisa@fox.com')"
            )
        }

        db.execSQL(
            "INSERT INTO students (name, email) " +
                    "VALUES ('Ralph', 'ralph@fox.com')"
        )
    }

    private fun countStudents(): Int {

        db.rawQuery(
            "SELECT COUNT(*) FROM students", null
        ).use { c ->
            if (c.moveToFirst()) {
                return c.getInt(0)
            }
        }

        return 0
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask6Binding.inflate(layoutInflater)
        setContentView(b.root)

        openDb()

        // RUN PHASE - CREATE TABLE
        b.btnCreate.setOnClickListener {
            openDb()
            createStudents()
            show("Table students is ready")
        }

        // RUN PHASE - INSERT
        b.btnInsert.setOnClickListener {

            try {
                insertStudents()
                show("4 rows inserted")
            } catch (e: Exception) {
                show("Error: ${e.message}")
            }
        }

        // RUN PHASE - COUNT
        b.btnCount.setOnClickListener {

            try {
                show("Row count: ${countStudents()}")
            } catch (e: Exception) {
                show("Cannot count: ${e.message}")
                show("Please create the table again.")
            }
        }

        // MODIFICATION A - BROKEN SQL
        b.btnBad.setOnClickListener {

            openDb()

            try {
                db.execSQL("CREAT TABLE x (id INTEGER)")
            } catch (e: SQLiteException) {
                show("Bad SQL: ${e.message}")
            }
        }

        // MODIFICATION B - WITHOUT TRANSACTION
        b.btnWithoutTransaction.setOnClickListener {

            openDb()
            createStudents()

            val before = countStudents()

            try {
                insertStudents(broken = true)
            } catch (e: SQLiteException) {
                show("SQL error detected")
            }

            val after = countStudents()

            show("Without transaction")
            show("Before: $before")
            show("After: $after")
            show("Rows inserted: ${after - before}")
        }

        // MODIFICATION B - WITH TRANSACTION
        b.btnWithTransaction.setOnClickListener {

            openDb()
            createStudents()

            val before = countStudents()

            db.beginTransaction()

            try {
                insertStudents(broken = true)
                db.setTransactionSuccessful()

            } catch (e: SQLiteException) {
                show("SQL error detected")
            } finally {
                db.endTransaction()
            }

            val after = countStudents()

            show("With transaction")
            show("Before: $before")
            show("After: $after")
            show("Rows inserted: ${after - before}")
        }

        // MODIFICATION C - DELETE DATABASE
        b.btnDrop.setOnClickListener {

            if (db.isOpen) {
                db.close()
            }

            val deleted = deleteDatabase("school")

            show("Database deleted: $deleted")
        }

        // MAKE PHASE - COURSES TABLE
        b.btnCourses.setOnClickListener {

            openDb()

            db.execSQL(
                "CREATE TABLE IF NOT EXISTS courses (" +
                        "code TEXT PRIMARY KEY, " +
                        "title TEXT, credit INTEGER)"
            )

            db.execSQL(
                "INSERT OR REPLACE INTO courses VALUES " +
                        "('CS101', 'Programming', 3)"
            )

            db.execSQL(
                "INSERT OR REPLACE INTO courses VALUES " +
                        "('CS102', 'Database', 3)"
            )

            db.execSQL(
                "INSERT OR REPLACE INTO courses VALUES " +
                        "('CS103', 'Networking', 2)"
            )

            show("Courses table created")
            show("3 course records available")

            db.rawQuery(
                "SELECT COUNT(*) FROM courses WHERE credit = ?",
                arrayOf("3")
            ).use { c ->

                if (c.moveToFirst()) {
                    show("Courses with 3 credits: ${c.getInt(0)}")
                }
            }
        }

        b.btnClearOutput.setOnClickListener {
            b.tvOutput.text = ""
        }
    }

    override fun onDestroy() {

        if (::db.isInitialized && db.isOpen) {
            db.close()
        }

        super.onDestroy()
    }
}