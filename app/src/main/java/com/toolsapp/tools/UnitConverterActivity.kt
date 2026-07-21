package com.toolsapp.tools

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.toolsapp.R

class UnitConverterActivity : AppCompatActivity() {

    // category -> (unit name -> factor relative to base unit)
    private val categories = linkedMapOf(
        "Length" to linkedMapOf(
            "Meters" to 1.0,
            "Kilometers" to 1000.0,
            "Miles" to 1609.34,
            "Feet" to 0.3048,
            "Inches" to 0.0254,
            "Centimeters" to 0.01
        ),
        "Weight" to linkedMapOf(
            "Kilograms" to 1.0,
            "Grams" to 0.001,
            "Pounds" to 0.453592,
            "Ounces" to 0.0283495
        ),
        "Temperature" to linkedMapOf(
            "Celsius" to 0.0,
            "Fahrenheit" to 1.0,
            "Kelvin" to 2.0
        )
    )

    private lateinit var spinnerCategory: Spinner
    private lateinit var spinnerFrom: Spinner
    private lateinit var spinnerTo: Spinner
    private lateinit var editInput: EditText
    private lateinit var txtResult: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_unit_converter)

        findViewById<android.widget.ImageView>(R.id.btnBack).setOnClickListener { finish() }

        spinnerCategory = findViewById(R.id.spinnerCategory)
        spinnerFrom = findViewById(R.id.spinnerFromUnit)
        spinnerTo = findViewById(R.id.spinnerToUnit)
        editInput = findViewById(R.id.editInputValue)
        txtResult = findViewById(R.id.txtResult)

        spinnerCategory.adapter = ArrayAdapter(
            this, R.layout.spinner_item, categories.keys.toList()
        ).also { it.setDropDownViewResource(R.layout.spinner_dropdown_item) }

        spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: android.view.View?, pos: Int, id: Long) {
                populateUnitSpinners(categories.keys.toList()[pos])
            }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }

        val unitSelectListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: android.view.View?, pos: Int, id: Long) = convert()
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }
        spinnerFrom.onItemSelectedListener = unitSelectListener
        spinnerTo.onItemSelectedListener = unitSelectListener

        editInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) = convert()
        })

        populateUnitSpinners(categories.keys.first())
    }

    private fun populateUnitSpinners(category: String) {
        val units = categories[category]!!.keys.toList()
        val adapter = ArrayAdapter(this, R.layout.spinner_item, units)
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
        spinnerFrom.adapter = adapter
        spinnerTo.adapter = adapter
        if (units.size > 1) spinnerTo.setSelection(1)
        convert()
    }

    private fun convert() {
        val category = spinnerCategory.selectedItem as? String ?: return
        val fromUnit = spinnerFrom.selectedItem as? String ?: return
        val toUnit = spinnerTo.selectedItem as? String ?: return
        val input = editInput.text.toString().toDoubleOrNull()

        if (input == null) {
            txtResult.text = "-"
            return
        }

        val result = if (category == "Temperature") {
            convertTemperature(input, fromUnit, toUnit)
        } else {
            val units = categories[category]!!
            val baseValue = input * units[fromUnit]!!
            baseValue / units[toUnit]!!
        }

        txtResult.text = "${"%.4f".format(result)} $toUnit"
    }

    private fun convertTemperature(value: Double, from: String, to: String): Double {
        // Convert to Celsius first
        val celsius = when (from) {
            "Celsius" -> value
            "Fahrenheit" -> (value - 32) * 5 / 9
            "Kelvin" -> value - 273.15
            else -> value
        }
        return when (to) {
            "Celsius" -> celsius
            "Fahrenheit" -> celsius * 9 / 5 + 32
            "Kelvin" -> celsius + 273.15
            else -> celsius
        }
    }
}
