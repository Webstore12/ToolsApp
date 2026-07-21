package com.toolsapp.tools

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.toolsapp.R

class QrToolActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_qr_tool)

        val editInput = findViewById<EditText>(R.id.editQrInput)
        val imgQr = findViewById<ImageView>(R.id.imgQrCode)

        findViewById<android.widget.ImageView>(R.id.btnBack).setOnClickListener { finish() }

        findViewById<android.view.View>(R.id.btnGenerateQr).setOnClickListener {
            val text = editInput.text.toString()
            if (text.isBlank()) {
                Toast.makeText(this, "Enter some text first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val bitmap = generateQrBitmap(text, 600)
            imgQr.setImageBitmap(bitmap)
        }
    }

    private fun generateQrBitmap(text: String, size: Int): Bitmap {
        val writer = QRCodeWriter()
        val bitMatrix = writer.encode(text, BarcodeFormat.QR_CODE, size, size)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        for (x in 0 until size) {
            for (y in 0 until size) {
                bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
            }
        }
        return bitmap
    }
}
