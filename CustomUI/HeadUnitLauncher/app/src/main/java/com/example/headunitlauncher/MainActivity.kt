package com.example.headunitlauncher

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.ComponentActivity

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }

        fun addBtn(text: String, onClick: () -> Unit) = Button(this).apply {
            this.text = text
            setOnClickListener { onClick() }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 24 }
            root.addView(this)
        }

        addBtn("Navigatie") {
            val i = packageManager.getLaunchIntentForPackage("com.google.android.apps.maps")
            if (i != null) startActivity(i) else toast("Maps niet geïnstalleerd")
        }
        addBtn("Bellen") {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:")))
        }
        addBtn("Instellingen") {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }

        setContentView(root)
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}