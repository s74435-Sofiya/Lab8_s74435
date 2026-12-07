package com.example.storagelab

import android.database.SQLException
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask9Binding
import java.util.Scanner

class Task9Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask9Binding
    private lateinit var db: SQLiteDatabase

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    private fun openDb() {
        db = openOrCreateDatabase(
            "import_demo", MODE_PRIVATE, null
        )
    }

    private fun resetDb() {
        if (::db.isInitialized && db.isOpen) {
            db.close()
        }

        deleteDatabase("import_demo")
        openDb()
    }

    // ORIGINAL IMPORT ALGORITHM
    private fun importSql(
        database: SQLiteDatabase,
        resId: Int
    ): Int {

        var count = 0
        var query = ""

        Scanner(
            resources.openRawResource(resId)
        ).use { scan ->

            while (scan.hasNextLine()) {

                query += scan.nextLine() + "\n"

                if (query.trim().endsWith(";")) {

                    database.execSQL(query)
                    count++
                    query = ""
                }
            }
        }

        return count
    }

    // MODIFICATION C - IMPROVED IMPORT
    private fun importImproved(
        database: SQLiteDatabase,
        resId: Int
    ): Int {

        var count = 0
        val query = StringBuilder()

        Scanner(
            resources.openRawResource(resId)
        ).use { scan ->

            while (scan.hasNextLine()) {

                val line = scan.nextLine().trim()

                if (line.isBlank() ||
                    line.startsWith("--")
                ) {
                    continue
                }

                query.append(line).append("\n")

                if (query.toString().trim().endsWith(";")) {

                    database.execSQL(query.toString())
                    count++
                    query.clear()
                }
            }
        }

        return count
    }

    private fun tableExists(table: String): Boolean {

        return db.rawQuery(
            "SELECT name FROM sqlite_master " +
                    "WHERE type = 'table' AND name = ?",
            arrayOf(table)
        ).use {
            it.moveToFirst()
        }
    }

    private fun countRows(table: String): Int {

        if (!tableExists(table)) return 0

        return db.rawQuery(
            "SELECT COUNT(*) FROM $table", null
        ).use { c ->
            if (c.moveToFirst()) c.getInt(0) else 0
        }
    }

    private fun listCourses() {

        if (!tableExists("courses")) {
            show("Courses table does not exist")
            return
        }

        db.rawQuery(
            "SELECT code, title, credit FROM courses",
            null
        ).use { c ->

            show("--- ${c.count} courses ---")

            while (c.moveToNext()) {
                show(
                    "${c.getString(0)} | " +
                            "${c.getString(1)} | " +
                            c.getInt(2)
                )
            }
        }
    }

    // TRANSACTION IMPORT
    private fun transactionImport(
        resId: Int,
        improved: Boolean = false
    ) {

        db.beginTransaction()

        try {

            val n = if (improved) {
                importImproved(db, resId)
            } else {
                importSql(db, resId)
            }

            db.setTransactionSuccessful()
            show("$n statements executed")

        } catch (e: SQLException) {

            show("Import cancelled: ${e.message}")

        } finally {
            db.endTransaction()
        }
    }

    private fun importRelated() {

        resetDb()

        db.setForeignKeyConstraintsEnabled(true)

        transactionImport(
            R.raw.school_related,
            improved = true
        )

        show("Lecturers: ${countRows("lecturers")}")
        show("Courses: ${countRows("courses")}")
        listCourses()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask9Binding.inflate(layoutInflater)
        setContentView(b.root)

        openDb()

        // RUN PHASE
        b.btnImport.setOnClickListener {

            try {

                val n = importSql(
                    db, R.raw.school_seed
                )

                show("$n statements executed")

            } catch (e: SQLException) {

                show("${e.javaClass.simpleName}")
                show("${e.message}")
            }
        }

        b.btnList.setOnClickListener {
            listCourses()
        }

        // MODIFICATION A
        b.btnBroken.setOnClickListener {

            b.tvOutput.text = ""
            resetDb()

            show("Testing broken SQL transaction")

            transactionImport(R.raw.school_broken)

            show("Rows remaining: ${countRows("courses")}")
        }

        // MODIFICATION B AND C
        b.btnRepeat.setOnClickListener {

            b.tvOutput.text = ""
            resetDb()

            show("First import:")

            transactionImport(
                R.raw.school_repeat,
                improved = true
            )

            show("Row count: ${countRows("courses")}")

            show("Second import:")

            transactionImport(
                R.raw.school_repeat,
                improved = true
            )

            show("Row count: ${countRows("courses")}")
            show("Comments and blank lines ignored")
        }

        // MAKE PHASE
        b.btnRelated.setOnClickListener {

            b.tvOutput.text = ""
            show("Importing related tables")
            importRelated()
        }

        // RESET AND REIMPORT
        b.btnReset.setOnClickListener {

            b.tvOutput.text = ""
            show("Resetting database")
            importRelated()
        }

        b.btnClear.setOnClickListener {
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