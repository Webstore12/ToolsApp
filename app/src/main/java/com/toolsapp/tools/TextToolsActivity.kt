package com.toolsapp.tools

import android.os.Bundle
import android.util.Base64
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.chip.Chip
import com.toolsapp.R
import java.security.MessageDigest

class TextToolsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_text_tools)

        val editInput = findViewById<EditText>(R.id.editTextInput)
        val txtOutput = findViewById<TextView>(R.id.txtOutput)

        findViewById<android.widget.ImageView>(R.id.btnBack).setOnClickListener { finish() }

        findViewById<Chip>(R.id.chipUpper).setOnClickListener {
            txtOutput.text = editInput.text.toString().uppercase()
        }
        findViewById<Chip>(R.id.chipLower).setOnClickListener {
            txtOutput.text = editInput.text.toString().lowercase()
        }
        findViewById<Chip>(R.id.chipWordCount).setOnClickListener {
            val text = editInput.text.toString().trim()
            val words = if (text.isEmpty()) 0 else text.split(Regex("\\s+")).size
            txtOutput.text = "Words: $words | Characters: ${editInput.text.length}"
        }
        findViewById<Chip>(R.id.chipBase64Encode).setOnClickListener {
            val bytes = editInput.text.toString().toByteArray(Charsets.UTF_8)
            txtOutput.text = Base64.encodeToString(bytes, Base64.NO_WRAP)
        }
        findViewById<Chip>(R.id.chipBase64Decode).setOnClickListener {
            txtOutput.text = try {
                String(Base64.decode(editInput.text.toString(), Base64.NO_WRAP), Charsets.UTF_8)
            } catch (e: Exception) {
                "Invalid Base64 input"
            }
        }
        findViewById<Chip>(R.id.chipSha256).setOnClickListener {
            txtOutput.text = sha256(editInput.text.toString())
        }
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
