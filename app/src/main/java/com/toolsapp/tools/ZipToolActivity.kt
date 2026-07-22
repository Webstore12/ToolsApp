package com.toolsapp.tools

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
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
 * PINs, a small built-in list of common passwords, or a password list file
 * you supply yourself — all tested locally on-device.
 */
class ZipToolActivity : AppCompatActivity() {

    private var selectedZipPath: String? = null
    private var selectedPasswordFilePath: String? = null
    private val isRunning = AtomicBoolean(false)

    private lateinit var txtSelectedFile: EditText
    private lateinit var txtSelectedPasswordFile: EditText
    private lateinit var txtStatus: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var checkNumericMode: CheckBox

    private val pickZipLauncher =
        registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.data?.let { uri -> handlePickedZip(uri) }
            }
        }

    private val pickPasswordFileLauncher =
        registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.data?.let { uri -> handlePickedPasswordFile(uri) }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_zip_tool)

        txtSelectedFile = findViewById(R.id.txtSelectedFile)
        txtSelectedPasswordFile = findViewById(R.id.txtSelectedPasswordFile)
        txtStatus = findViewById(R.id.txtStatus)
        progressBar = findViewById(R.id.progressBar)
        checkNumericMode = findViewById(R.id.checkNumericMode)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        findViewById<View>(R.id.btnPickZip).setOnClickListener { openZipPicker() }
        txtSelectedFile.setOnClickListener { openZipPicker() }

        findViewById<View>(R.id.btnPickPasswordFile).setOnClickListener { openPasswordFilePicker() }
        txtSelectedPasswordFile.setOnClickListener { openPasswordFilePicker() }

        findViewById<View>(R.id.btnStart).setOnClickListener { startRecovery() }
    }

    private fun openZipPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        pickZipLauncher.launch(intent)
    }

    private fun openPasswordFilePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        pickPasswordFileLauncher.launch(intent)
    }

    private fun handlePickedZip(uri: Uri) {
        val name = queryFileName(uri) ?: "selected.zip"
        val destFile = File(cacheDir, name)
        contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(destFile).use { output -> input.copyTo(output) }
        }
        selectedZipPath = destFile.absolutePath
        txtSelectedFile.setText(name)
    }

    private fun handlePickedPasswordFile(uri: Uri) {
        val name = queryFileName(uri) ?: "passwords.txt"
        val destFile = File(cacheDir, "pwlist_$name")
        contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(destFile).use { output -> input.copyTo(output) }
        }
        selectedPasswordFilePath = destFile.absolutePath
        val lineCount = destFile.readLines().size
        txtSelectedPasswordFile.setText("$name ($lineCount passwords)")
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
        txtStatus.text = "> starting recovery..._"

        val useNumeric = checkNumericMode.isChecked
        val customFile = selectedPasswordFilePath

        Thread {
            val found = when {
                useNumeric -> tryNumericPins(path)
                customFile != null -> tryDictionaryFile(path, customFile)
                else -> tryBuiltInDictionary(path)
            }
            runOnUiThread {
                isRunning.set(false)
                txtStatus.text = if (found != null)
                    "> password found: $found"
                else
                    "> no match found in this list_"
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
        val ranges = listOf(4, 5, 6)
        var attempts = 0
        val totalEstimate = 1_110_000
        for (length in ranges) {
            val max = Math.pow(10.0, length.toDouble()).toInt()
            for (i in 0 until max) {
                if (!isRunning.get()) return null
                val candidate = i.toString().padStart(length, '0')
                attempts++
                if (attempts % 500 == 0) {
                    val progress = ((attempts.toDouble() / totalEstimate) * 100).toInt().coerceAtMost(99)
                    runOnUiThread {
                        progressBar.progress = progress
                        txtStatus.text = "> trying: $candidate"
                    }
                }
                if (testPassword(zipPath, candidate)) return candidate
            }
        }
        return null
    }

    private fun tryBuiltInDictionary(zipPath: String): String? {
        val commonPasswords = resources.openRawResource(R.raw.common_passwords)
            .bufferedReader().readLines()
        return runDictionary(zipPath, commonPasswords)
    }

    private fun tryDictionaryFile(zipPath: String, listPath: String): String? {
        val passwords = File(listPath).readLines()
        return runDictionary(zipPath, passwords)
    }

    private fun runDictionary(zipPath: String, candidates: List<String>): String? {
        for ((index, candidate) in candidates.withIndex()) {
            if (!isRunning.get()) return null
            val trimmed = candidate.trim()
            if (trimmed.isEmpty()) continue
            val progress = ((index.toDouble() / candidates.size) * 100).toInt()
            runOnUiThread {
                progressBar.progress = progress
                txtStatus.text = "> trying: $trimmed"
            }
            if (testPassword(zipPath, trimmed)) return trimmed
        }
        return null
    }
}
