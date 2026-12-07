package com.example.storagelab

import android.os.Bundle
import android.os.Environment
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask2Binding
import java.io.File
import java.io.FileNotFoundException
import java.util.Scanner

class Task2Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask2Binding

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask2Binding.inflate(layoutInflater)
        setContentView(b.root)

        // WRITE BUTTON - Modification A
        b.btnWrite.setOnClickListener {
            val text = b.etInput.text.toString()

            openFileOutput("note.txt", MODE_APPEND).use {
                it.write(
                    ("${System.currentTimeMillis()}: $text\n")
                        .toByteArray()
                )
            }

            show("Written: $text")
        }

        // READ BUTTON - Modification B
        b.btnRead.setOnClickListener {
            try {
                openFileInput("note.txt")
                    .bufferedReader().use { br ->

                        var n = 1

                        br.forEachLine {
                            show("${n++}. $it")
                        }
                    }

            } catch (e: FileNotFoundException) {
                show("note.txt does not exist yet")
            }
        }

        // INFO BUTTON
        b.btnInfo.setOnClickListener {
            val f = File(filesDir, "note.txt")

            show("filesDir = ${filesDir.absolutePath}")
            show("cacheDir = ${cacheDir.absolutePath}")
            show("exists = ${f.exists()}")
            show("length = ${f.length()} bytes")
        }

        // CACHE BUTTON
        b.btnCache.setOnClickListener {
            File(cacheDir, "temp.txt")
                .writeText("temporary data")

            show("Written to cacheDir")
        }

        // EXTERNAL BUTTON
        b.btnExternal.setOnClickListener {
            val dir = getExternalFilesDir(null)

            if (Environment.getExternalStorageState() ==
                Environment.MEDIA_MOUNTED && dir != null
            ) {
                File(dir, "ext.txt")
                    .writeText("external app-specific data")

                show("Written to: ${dir.absolutePath}")

            } else {
                show("External storage is not available")
            }
        }

        // RAW BUTTON - Modification C
        b.btnRaw.setOnClickListener {
            Scanner(
                resources.openRawResource(R.raw.sample)
            ).use { sc ->
                while (sc.hasNextLine()) {
                    show(sc.nextLine())
                }
            }
        }
    }
}