package com.toolsapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.toolsapp.tools.QrToolActivity
import com.toolsapp.tools.TextToolsActivity
import com.toolsapp.tools.UnitConverterActivity
import com.toolsapp.tools.ZipToolActivity
import com.toolsapp.ui.ToolAdapter
import com.toolsapp.ui.ToolItem

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val tools = listOf(
            ToolItem(getString(R.string.tool_zip), ZipToolActivity::class.java),
            ToolItem(getString(R.string.tool_unit), UnitConverterActivity::class.java),
            ToolItem(getString(R.string.tool_qr), QrToolActivity::class.java),
            ToolItem(getString(R.string.tool_text), TextToolsActivity::class.java)
        )

        val recycler = findViewById<RecyclerView>(R.id.recyclerTools)
        recycler.layoutManager = GridLayoutManager(this, 2)
        recycler.adapter = ToolAdapter(tools)
    }
}
