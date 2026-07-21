package com.toolsapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.toolsapp.tools.QrToolActivity
import com.toolsapp.tools.TextToolsActivity
import com.toolsapp.tools.UnitConverterActivity
import com.toolsapp.tools.ZipToolActivity
import com.toolsapp.ui.BadgeStyle
import com.toolsapp.ui.ToolAdapter
import com.toolsapp.ui.ToolItem

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val tools = listOf(
            ToolItem(
                name = getString(R.string.tool_zip),
                subtitle = "Recover a forgotten ZIP password",
                targetClass = ZipToolActivity::class.java,
                iconRes = R.drawable.ic_tool_zip,
                badgeStyle = BadgeStyle.PURPLE
            ),
            ToolItem(
                name = getString(R.string.tool_unit),
                subtitle = "Length, weight & temperature",
                targetClass = UnitConverterActivity::class.java,
                iconRes = R.drawable.ic_tool_unit,
                badgeStyle = BadgeStyle.TEAL
            ),
            ToolItem(
                name = getString(R.string.tool_qr),
                subtitle = "Generate a QR from text or a link",
                targetClass = QrToolActivity::class.java,
                iconRes = R.drawable.ic_tool_qr,
                badgeStyle = BadgeStyle.AMBER
            ),
            ToolItem(
                name = getString(R.string.tool_text),
                subtitle = "Case, word count, Base64, hashing",
                targetClass = TextToolsActivity::class.java,
                iconRes = R.drawable.ic_tool_text,
                badgeStyle = BadgeStyle.ROSE
            )
        )

        val recycler = findViewById<RecyclerView>(R.id.recyclerTools)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = ToolAdapter(tools)
    }
}
