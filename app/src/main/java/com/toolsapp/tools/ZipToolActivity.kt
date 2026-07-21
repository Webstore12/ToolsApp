package com.toolsapp.tools

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Button
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.toolsapp.R
import net.lingala.zip4j.ZipFile
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.atomic.AtomicBoolean

/**
 * ZIP Password Recovery Tool.
 *
 * Intended use: recovering a password on a ZIP archive that YOU created or
 * legitimately own but have forgotten the password for. It tries numeric
 * PINs or a small built-in list of common passwords against the archive
 * locally on-device.
 */
class ZipToolActivity : AppCompatActivity() {

    private var selectedZipPath: String? = null
    private val isRunning = AtomicBoolean(false)

    private lateinit var txtSelectedFile: TextView
    private lateinit var txtStatus: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var radioGroup: RadioGroup

    private val pickFileLauncher =
        registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.data?.let { uri -> handlePickedFile(uri) }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_zip_tool)

        txtSelectedFile = findViewById(R.id.txtSelectedFile)
        txtStatus = findViewById(R.id.txtStatus)
        progressBar = findViewById(R.id.progressBar)
        radioGroup = findViewById(R.id.radioMode)

        findViewById<Button>(R.id.btnPickZip).setOnClickListener { openFilePicker() }
        findViewById<Button>(R.id.btnStart).setOnClickListener { startRecovery() }
    }

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        pickFileLauncher.launch(intent)
    }

    private fun handlePickedFile(uri: Uri) {
        val name = queryFileName(uri) ?: "selected.zip"
        val destFile = File(cacheDir, name)
        contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(destFile).use { output -> input.copyTo(output) }
        }
        selectedZipPath = destFile.absolutePath
        txtSelectedFile.text = "Selected: $name"
    }

    private fun queryFileName(uri: Uri): String? {
        var name: String? = null
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && idx >= 0) name = cursor.getString(idx)
        }
        return name
    }

    private fun startRecovery() {
        val path = selectedZipPath
        if (path == null) {
            Toast.makeText(this, "Select a ZIP file first", Toast.LENGTH_SHORT).show()
            return
        }
        if (isRunning.get()) return
        isRunning.set(true)
        progressBar.progress = 0
        txtStatus.text = "Running..."

        val useNumeric = findViewById<RadioButton>(R.id.radioNumeric).isChecked

        Thread {
            val found = if (useNumeric) tryNumericPins(path) else tryDictionary(path)
            runOnUiThread {
                isRunning.set(false)
                txtStatus.text = if (found != null) "Password found: $found" else "No match found in this list"
            }
        }.start()
    }

    private fun testPassword(zipPath: String, password: String): Boolean {
        return try {
            val zipFile = ZipFile(zipPath, password.toCharArray())
            val headers = zipFile.fileHeaders
            if (headers.isEmpty()) return false
            val testDir = File(cacheDir, "zip_test_${System.currentTimeMillis()}")
            testDir.mkdirs()
            zipFile.extractFile(headers[0], testDir.absolutePath)
            testDir.deleteRecursively()
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun tryNumericPins(zipPath: String): String? {
        // Tries 4 to 6 digit numeric PINs - covers common lightweight ZIP passwords.
        val ranges = listOf(4, 5, 6)
        var attempts = 0
        val totalEstimate = 1_110_000 // rough total for progress bar feel
        for (length in ranges) {
            val max = Math.pow(10.0, length.toDouble()).toInt()
            for (i in 0 until max) {
                if (!isRunning.get()) return null
                val candidate = i.toString().padStart(length, '0')
                attempts++
                if (attempts % 500 == 0) {
                    val progress = ((attempts.toDouble() / totalEstimate) * 100).toInt().coerceAtMost(99)
                    runOnUiThread { progressBar.progress = progress }
                }
                if (testPassword(zipPath, candidate)) return candidate
            }
        }
        return null
    }

    private fun tryDictionary(zipPath: String): String? {
        val commonPasswords = resources.openRawResource(R.raw.common_passwords)
            .bufferedReader().readLines()
        for ((index, candidate) in commonPasswords.withIndex()) {
            if (!isRunning.get()) return null
            val progress = ((index.toDouble() / commonPasswords.size) * 100).toInt()
            runOnUiThread { progressBar.progress = progress }
            if (testPassword(zipPath, candidate.trim())) return candidate.trim()
        }
        return null
    }
}
