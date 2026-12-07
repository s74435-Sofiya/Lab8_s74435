package com.example.storagelab

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.webkit.MimeTypeMap
import androidx.annotation.RequiresApi
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask3Binding

class Task3Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask3Binding

    private var selectedUri: Uri? = null
    private var summary = ""

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    // PHOTO PICKER
    private val pickImage = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            b.ivPreview.setImageURI(uri)
            show("Picked: $uri")
        } else {
            show("No image picked")
        }
    }

    // CREATE DOCUMENT
    private val createDoc = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        uri?.let {
            contentResolver.openOutputStream(it)?.use { os ->
                os.write(
                    "Receipt #001\nTotal: RM25.00\n".toByteArray()
                )
            }
            show("Saved: $it")
        }
    }

    // OPEN DOCUMENT
    private val openDoc = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val text = contentResolver.openInputStream(it)
                ?.bufferedReader()?.use { r ->
                    r.readText()
                }

            show(text ?: "Could not be read")
        }
    }

    // EXPORT SUMMARY USING SAF
    private val exportSummary = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        uri?.let {
            try {
                val output = contentResolver.openOutputStream(it)
                    ?: error("Cannot open summary file")

                output.use { os ->
                    os.write(summary.toByteArray())
                }

                show("Summary exported successfully")
                show("Saved: $it")

            } catch (e: Exception) {
                show("Export error: ${e.message}")
            }
        }
    }

    // SAVE CYAN IMAGE
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveBitmapToPictures() {

        val bmp = Bitmap.createBitmap(
            400, 400, Bitmap.Config.ARGB_8888
        )

        Canvas(bmp).drawColor(Color.CYAN)

        val values = ContentValues().apply {
            put(
                MediaStore.Images.Media.DISPLAY_NAME,
                "task3_${System.currentTimeMillis()}.png"
            )
            put(
                MediaStore.Images.Media.MIME_TYPE,
                "image/png"
            )
            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + "/StorageLab"
            )
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val uri = contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        )

        if (uri == null) {
            show("Failed to create MediaStore entry")
            return
        }

        contentResolver.openOutputStream(uri)?.use {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
        }

        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)

        contentResolver.update(uri, values, null, null)

        show("Saved: $uri")
    }

    // QUERY MEDIASTORE
    private fun listImages() {

        val proj = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME
        )

        contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            proj,
            null,
            null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )?.use { c ->

            show("Visible images: ${c.count}")

            val nameIdx = c.getColumnIndexOrThrow(
                MediaStore.Images.Media.DISPLAY_NAME
            )

            var n = 0

            while (c.moveToNext() && n < 5) {
                show(" - ${c.getString(nameIdx)}")
                n++
            }
        }
    }

    // MAKE PHASE - COPY TO GALLERY
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun copyToGallery() {

        val sourceUri = selectedUri

        if (sourceUri == null) {
            show("Please pick an image first")
            return
        }

        val name = b.etImageName.text.toString().trim()

        if (name.isEmpty()) {
            show("Please enter an image name")
            return
        }

        if (name.contains("/") || name.contains("\\")) {
            show("Invalid image name")
            return
        }

        val mimeType = contentResolver.getType(sourceUri)

        if (mimeType == null || !mimeType.startsWith("image/")) {
            show("Unsupported image type")
            return
        }

        val extension = MimeTypeMap.getSingleton()
            .getExtensionFromMimeType(mimeType) ?: "img"

        val fileName = "${name}.$extension"

        val values = ContentValues().apply {
            put(
                MediaStore.Images.Media.DISPLAY_NAME,
                fileName
            )
            put(
                MediaStore.Images.Media.MIME_TYPE,
                mimeType
            )
            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + "/StorageLab"
            )
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        var destinationUri: Uri? = null

        try {

            val destination = contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                values
            ) ?: error("Cannot create image copy")

            destinationUri = destination

            val size = contentResolver.openInputStream(sourceUri)
                ?.use { input ->

                    val output = contentResolver
                        .openOutputStream(destination)
                        ?: error("Cannot open destination")

                    output.use {
                        input.copyTo(it)
                    }

                } ?: error("Cannot read selected image")

            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)

            contentResolver.update(
                destination,
                values,
                null,
                null
            )

            summary = """
                Image Copy Summary
                Name: $fileName
                Size: $size bytes
                Location: Pictures/StorageLab
            """.trimIndent()

            show("Image copied successfully")
            show(summary)

        } catch (e: Exception) {

            destinationUri?.let {
                contentResolver.delete(it, null, null)
            }

            show("Error: ${e.message}")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask3Binding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnPick.setOnClickListener {
            pickImage.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }

        b.btnSaveDoc.setOnClickListener {
            createDoc.launch("receipt.txt")
        }

        b.btnOpenDoc.setOnClickListener {
            openDoc.launch(arrayOf("text/plain"))
        }

        b.btnSaveMedia.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveBitmapToPictures()
            } else {
                show("Requires Android 10 or higher")
            }
        }

        b.btnQueryMedia.setOnClickListener {
            listImages()
        }

        b.btnCopyGallery.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                copyToGallery()
            } else {
                show("Requires Android 10 or higher")
            }
        }

        b.btnExportSummary.setOnClickListener {
            if (summary.isEmpty()) {
                show("Please copy an image first")
            } else {
                exportSummary.launch("image_summary.txt")
            }
        }
    }
}