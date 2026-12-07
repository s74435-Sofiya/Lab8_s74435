package com.example.storagelab

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityNoteManagerBinding
import java.io.IOException

class NoteManagerActivity : AppCompatActivity() {

    private lateinit var b: ActivityNoteManagerBinding

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
    }

    private fun validName(name: String): Boolean {
        if (name.isBlank()) {
            show("File name cannot be empty")
            return false
        }

        if (name.contains("/") || name.contains("\\")
            || name == "." || name == "..") {
            show("Invalid file name")
            return false
        }

        return true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityNoteManagerBinding.inflate(layoutInflater)
        setContentView(b.root)

        // SAVE BUTTON
        b.btnSave.setOnClickListener {
            val name = b.etFileName.text.toString().trim()
            val content = b.etContent.text.toString()

            if (validName(name)) {
                try {
                    openFileOutput(name, MODE_PRIVATE).use {
                        it.write(content.toByteArray())
                    }

                    show("Saved: $name")

                } catch (e: IOException) {
                    show("Unable to save file")
                }
            }
        }

        // LIST BUTTON
        b.btnList.setOnClickListener {
            val files = fileList()

            if (files.isEmpty()) {
                show("No files found")
            } else {
                show("Available files:")

                files.forEach {
                    show(it)
                }
            }
        }

        // DELETE BUTTON
        b.btnDelete.setOnClickListener {
            val name = b.etFileName.text.toString().trim()

            if (validName(name)) {
                val deleted = deleteFile(name)

                if (deleted) {
                    show("Deleted: $name")
                } else {
                    show("Failed to delete: $name")
                }
            }
        }
    }
}