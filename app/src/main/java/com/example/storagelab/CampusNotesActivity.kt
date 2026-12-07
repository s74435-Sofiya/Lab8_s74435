package com.example.storagelab

import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.storagelab.databinding.ActivityCampusNotesBinding
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class CampusNotesActivity : AppCompatActivity() {

    private lateinit var b: ActivityCampusNotesBinding

    private val dao by lazy {
        CampusDb.get(this).notes()
    }

    private val settings by lazy {
        CampusSettings(applicationContext)
    }

    private val search = MutableStateFlow("")

    private var selectedImage: Uri? = null
    private var exportId: Int? = null

    // PHOTO PICKER
    private val picker = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->

        if (uri != null) {
            selectedImage = uri
            b.tvAttachment.text = "Image selected"
            showPreview(uri)
        }
    }

    // SAF EXPORT
    private val exporter = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->

        val id = exportId

        if (uri != null && id != null) {

            runTask {

                val note = dao.getById(id)
                    ?: error("Note not found")

                withContext(Dispatchers.IO) {

                    val output = contentResolver
                        .openOutputStream(uri)
                        ?: error("Cannot open export file")

                    output.use {
                        it.write(
                            "${note.title}\n\n${note.body}"
                                .toByteArray(Charsets.UTF_8)
                        )
                    }
                }

                show("Note exported successfully")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        b = ActivityCampusNotesBinding.inflate(layoutInflater)
        setContentView(b.root)

        exportId = savedInstanceState
            ?.getInt("exportId", -1)
            ?.takeIf { it > 0 }

        // ROOM FLOW
        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                launch {

                    search.flatMapLatest {
                        dao.search(it)
                    }.collect { notes ->

                        b.tvNotes.text =
                            "Total Notes: ${notes.size}\n\n" +
                                    notes.joinToString("\n\n") {

                                        val date = SimpleDateFormat(
                                            "dd/MM/yyyy HH:mm",
                                            Locale.getDefault()
                                        ).format(Date(it.createdAt))

                                        "${it.id}. ${it.title}\n" +
                                                "${it.body}\n" +
                                                "Created: $date\n" +
                                                "Attachment: " +
                                                if (it.attachmentPath != null)
                                                    "Yes"
                                                else
                                                    "No"
                                    }
                    }
                }

                // DATASTORE
                launch {

                    settings.settings.collect { (name, dark) ->

                        b.etDisplayName.setText(name)
                        b.swDark.isChecked = dark

                        b.tvWelcome.text =
                            if (name.isBlank())
                                "Welcome!"
                            else
                                "Welcome, $name!"

                        applyDarkMode(dark)
                    }
                }
            }
        }

        // SAVE SETTINGS
        b.btnSaveSettings.setOnClickListener {

            val name = b.etDisplayName.text.toString()
            val dark = b.swDark.isChecked

            runTask {
                settings.save(name, dark)
                show("Settings saved")
            }
        }

        // PICK IMAGE
        b.btnPickImage.setOnClickListener {

            picker.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts
                        .PickVisualMedia.ImageOnly
                )
            )
        }

        // ADD NOTE
        b.btnAdd.setOnClickListener {

            val title = b.etTitle.text.toString().trim()
            val body = b.etBody.text.toString()
            val image = selectedImage

            if (title.isBlank()) {
                show("Enter note title")
                return@setOnClickListener
            }

            runTask {

                val path = image?.let {
                    copyToPrivate(it)
                }

                try {

                    dao.insert(
                        CampusNote(
                            title = title,
                            body = body,
                            createdAt = System.currentTimeMillis(),
                            attachmentPath = path
                        )
                    )

                } catch (e: Exception) {

                    deleteAttachment(path)
                    throw e
                }

                clearForm()
                show("Note added successfully")
            }
        }

        // LOAD NOTE
        b.btnLoad.setOnClickListener {

            val id = getId()
                ?: return@setOnClickListener

            runTask {

                val note = dao.getById(id)
                    ?: error("Note not found")

                b.etTitle.setText(note.title)
                b.etBody.setText(note.body)

                selectedImage = null

                if (note.attachmentPath != null) {

                    b.tvAttachment.text = "Saved attachment"

                    showPreview(
                        Uri.fromFile(File(note.attachmentPath))
                    )

                } else {

                    b.tvAttachment.text = "No attachment"
                    b.ivAttachment.visibility = View.GONE
                }

                show("Note loaded")
            }
        }

        // UPDATE NOTE
        b.btnUpdate.setOnClickListener {

            val id = getId()
                ?: return@setOnClickListener

            val title = b.etTitle.text.toString().trim()
            val body = b.etBody.text.toString()
            val image = selectedImage

            if (title.isBlank()) {
                show("Enter note title")
                return@setOnClickListener
            }

            runTask {

                val old = dao.getById(id)
                    ?: error("Note not found")

                val newPath = image?.let {
                    copyToPrivate(it)
                }

                try {

                    dao.update(
                        old.copy(
                            title = title,
                            body = body,
                            attachmentPath =
                                newPath ?: old.attachmentPath
                        )
                    )

                } catch (e: Exception) {

                    deleteAttachment(newPath)
                    throw e
                }

                if (newPath != null) {
                    deleteAttachment(old.attachmentPath)
                }

                clearForm()
                show("Note updated successfully")
            }
        }

        // DELETE NOTE
        b.btnDelete.setOnClickListener {

            val id = getId()
                ?: return@setOnClickListener

            runTask {

                val note = dao.getById(id)
                    ?: error("Note not found")

                dao.delete(note)

                deleteAttachment(note.attachmentPath)

                clearForm()
                show("Note and attachment deleted")
            }
        }

        // EXPORT NOTE
        b.btnExport.setOnClickListener {

            val id = getId()
                ?: return@setOnClickListener

            runTask {

                val note = dao.getById(id)
                    ?: error("Note not found")

                exportId = id

                val filename = note.title.replace(
                    Regex("[^a-zA-Z0-9 _-]"),
                    "_"
                )

                exporter.launch("$filename.txt")
            }
        }

        // LIVE SEARCH
        b.etSearch.doAfterTextChanged {
            search.value = it.toString()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {

        outState.putInt("exportId", exportId ?: -1)

        super.onSaveInstanceState(outState)
    }

    // COPY IMAGE TO INTERNAL STORAGE
    private suspend fun copyToPrivate(uri: Uri): String =
        withContext(Dispatchers.IO) {

            val dir = File(filesDir, "attachments")

            if (!dir.exists()) {
                check(dir.mkdirs()) {
                    "Cannot create attachment folder"
                }
            }

            val out = File(
                dir,
                "img_${UUID.randomUUID()}"
            )

            try {

                val input = contentResolver
                    .openInputStream(uri)
                    ?: error("Cannot open selected image")

                input.use { source ->

                    out.outputStream().use { output ->
                        source.copyTo(output)
                    }
                }

                out.absolutePath

            } catch (e: Exception) {

                out.delete()
                throw e
            }
        }

    // DELETE ATTACHMENT FILE
    private suspend fun deleteAttachment(path: String?) {

        withContext(Dispatchers.IO) {

            path?.let {
                File(it).delete()
            }
        }
    }

    // IMAGE PREVIEW
    private fun showPreview(uri: Uri) {

        runTask {

            val bitmap = withContext(Dispatchers.IO) {

                val options = BitmapFactory.Options().apply {
                    inJustDecodeBounds = true
                }

                contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(
                        it, null, options
                    )
                }

                var sample = 1

                while (
                    options.outWidth / sample > 1000 ||
                    options.outHeight / sample > 1000
                ) {
                    sample *= 2
                }

                options.inJustDecodeBounds = false
                options.inSampleSize = sample

                contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(
                        it, null, options
                    )
                }
            }

            b.ivAttachment.setImageBitmap(bitmap)

            b.ivAttachment.visibility =
                if (bitmap != null)
                    View.VISIBLE
                else
                    View.GONE
        }
    }

    private fun getId(): Int? {

        val id = b.etNoteId.text
            .toString().toIntOrNull()

        if (id == null || id <= 0) {
            show("Enter valid Note ID")
            return null
        }

        return id
    }

    private fun clearForm() {

        b.etNoteId.text.clear()
        b.etTitle.text.clear()
        b.etBody.text.clear()

        selectedImage = null

        b.tvAttachment.text = "No attachment"
        b.ivAttachment.setImageDrawable(null)
        b.ivAttachment.visibility = View.GONE
    }

    private fun show(message: String) {
        b.tvStatus.text = message
    }

    private fun runTask(block: suspend () -> Unit) {

        lifecycleScope.launch {

            try {
                block()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                show("Error: ${e.message}")
            }
        }
    }

    // DARK MODE
    private fun applyDarkMode(dark: Boolean) {

        val background =
            if (dark) Color.rgb(25, 25, 25)
            else Color.WHITE

        val foreground =
            if (dark) Color.WHITE
            else Color.BLACK

        b.mainLayout.setBackgroundColor(background)

        fun updateViews(view: View) {

            if (view is TextView &&
                view !is android.widget.Button
            ) {
                view.setTextColor(foreground)
                view.setHintTextColor(Color.GRAY)
            }

            if (view is ViewGroup) {

                for (i in 0 until view.childCount) {
                    updateViews(view.getChildAt(i))
                }
            }
        }

        updateViews(b.mainLayout)
    }
}