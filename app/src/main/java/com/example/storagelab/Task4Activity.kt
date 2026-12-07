package com.example.storagelab

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask4Binding

class Task4Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask4Binding

    private val prefs by lazy {
        getSharedPreferences(
            "app_prefs",
            Context.MODE_PRIVATE
        )
    }

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask4Binding.inflate(layoutInflater)
        setContentView(b.root)

        // MODIFICATION C - SAVE WRONG TYPE
        b.btnSave.setOnClickListener {

            val name = b.etName.text.toString()

            prefs.edit()
                .putString("name", name)
                .putString("age", "25")
                .putBoolean("dark", true)
                .apply()

            show("Saved age as String: 25")
        }

        // SAVE USING COMMIT
        b.btnCommit.setOnClickListener {

            val ok = prefs.edit()
                .putString("name", b.etName.text.toString())
                .commit()

            show("commit succeeded = $ok")
        }

        // READ WRONG TYPE
        b.btnLoad.setOnClickListener {

            try {

                val name = prefs.getString("name", "")
                val age = prefs.getInt("age", 0)

                show("Loaded: name=$name, age=$age")

            } catch (e: ClassCastException) {

                show("Exception: ClassCastException")
                show("Error: ${e.message}")

            }

            prefs.all.forEach { (k, v) ->
                show("$k = $v (${v?.javaClass?.simpleName})")
            }
        }

        // REMOVE AGE
        b.btnRemoveAge.setOnClickListener {

            prefs.edit()
                .remove("age")
                .apply()

            show("Age removed successfully")
        }

        // CLEAR ALL
        b.btnClear.setOnClickListener {

            prefs.edit()
                .clear()
                .apply()

            show("All preferences cleared")
        }
    }
}