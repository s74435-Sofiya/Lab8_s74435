package com.example.storagelab

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.storagelab.databinding.ActivityTask10Binding
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class Task10Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask10Binding

    private val dao by lazy {
        AppDb.get(this).students()
    }

    private val courseDao by lazy {
        AppDb.get(this).courses()
    }

    private val search = MutableStateFlow("")
    private val creditFilter = MutableStateFlow<Int?>(null)

    private fun show(msg: String) {
        b.tvStatus.text = msg
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask10Binding.inflate(layoutInflater)
        setContentView(b.root)

        // AUTOMATIC STUDENT AND COURSE LIST
        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                launch {

                    search.flatMapLatest { term ->
                        dao.search(term)
                    }.collect { list ->

                        b.tvOutput.text =
                            "Students: ${list.size}\n" +
                                    list.joinToString("\n") {
                                        "${it.id} | ${it.name} | ${it.email}"
                                    }
                    }
                }

                launch {

                    creditFilter.flatMapLatest { credit ->

                        if (credit == null)
                            courseDao.all()
                        else
                            courseDao.filter(credit)

                    }.collect { list ->

                        b.tvCourses.text =
                            "Courses: ${list.size}\n" +
                                    list.joinToString("\n") {
                                        "${it.code} | ${it.title} | ${it.credit}"
                                    }
                    }
                }
            }
        }

        // SAMPLE STUDENTS
        b.btnSample.setOnClickListener {

            lifecycleScope.launch {

                if (dao.countSafe() == 0) {

                    dao.insert(
                        RoomStudent(
                            name = "Bart",
                            email = "bart@fox.com"
                        )
                    )

                    dao.insert(
                        RoomStudent(
                            name = "Lisa",
                            email = "lisa@fox.com"
                        )
                    )

                    dao.insert(
                        RoomStudent(
                            name = "Ralph",
                            email = "ralph@fox.com"
                        )
                    )

                    show("3 sample students inserted")

                } else {
                    show("Students already exist")
                }
            }
        }

        // INSERT
        b.btnInsert.setOnClickListener {

            val name = b.etName.text.toString()
            val email = b.etEmail.text.toString()

            if (name.isBlank() || !email.contains("@")) {
                show("Enter a valid name and email")
                return@setOnClickListener
            }

            lifecycleScope.launch {

                dao.insert(
                    RoomStudent(
                        name = name,
                        email = email
                    )
                )

                show("Student inserted")
            }
        }

        // UPDATE
        b.btnUpdate.setOnClickListener {

            val id = b.etId.text.toString().toIntOrNull()
                ?: return@setOnClickListener

            val name = b.etName.text.toString()
            val email = b.etEmail.text.toString()

            if (name.isBlank() || !email.contains("@")) {
                show("Enter a valid name and email")
                return@setOnClickListener
            }

            lifecycleScope.launch {

                dao.update(RoomStudent(id, name, email))

                show("Update executed")
            }
        }

        // DELETE
        b.btnDelete.setOnClickListener {

            val id = b.etId.text.toString().toIntOrNull()
                ?: return@setOnClickListener

            lifecycleScope.launch {

                dao.delete(RoomStudent(id, "", ""))

                show("Delete executed")
            }
        }

        // INVESTIGATION 3
        b.btnCountMain.setOnClickListener {

            try {
                show("Count: ${dao.countNow()}")

            } catch (e: Exception) {

                show("${e.javaClass.simpleName}: ${e.message}")
            }
        }

        // SAFE COUNT
        b.btnCountSafe.setOnClickListener {

            lifecycleScope.launch {
                show("Safe count: ${dao.countSafe()}")
            }
        }

        // MODIFICATION C - LIVE SEARCH
        b.etSearch.doAfterTextChanged {
            search.value = it.toString()
        }

        // MAKE PHASE - ADD COURSE
        b.btnAddCourse.setOnClickListener {

            val code = b.etCode.text.toString()
            val title = b.etTitle.text.toString()
            val credit = b.etCredit.text.toString().toIntOrNull()

            if (code.isBlank() ||
                title.isBlank() ||
                credit == null ||
                credit <= 0
            ) {
                show("Enter valid course details")
                return@setOnClickListener
            }

            lifecycleScope.launch {

                courseDao.add(
                    Course(code, title, credit)
                )

                show("Course saved")
            }
        }

        // DELETE COURSE
        b.btnDeleteCourse.setOnClickListener {

            val code = b.etCode.text.toString()

            lifecycleScope.launch {

                courseDao.delete(code)
                show("Course delete executed")
            }
        }

        // FILTER COURSES
        b.btnFilterCourse.setOnClickListener {

            creditFilter.value =
                b.etCredit.text.toString().toIntOrNull()
        }

        b.btnAllCourses.setOnClickListener {
            creditFilter.value = null
        }
    }
}