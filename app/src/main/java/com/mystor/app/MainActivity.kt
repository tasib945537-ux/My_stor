package com.mystor.app

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import android.text.Editable
import android.text.TextWatcher

class MainActivity : Activity() {
    data class Source(val name: String, val kind: String, val detail: String, val url: String)
    private val sources = listOf(
        Source("F-Droid", "Apps", "Free and open-source Android apps", "https://f-droid.org/"),
        Source("IzzyOnDroid", "Apps", "Curated free and open-source apps", "https://apt.izzysoft.de/fdroid/"),
        Source("GitHub Releases", "Apps & Games", "Find releases published by developers", "https://github.com/releases"),
        Source("Google Play", "Apps & Games", "Official publisher listings and updates", "https://play.google.com/store")
    )
    private lateinit var list: LinearLayout
    private var selected = "All"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 24, 20, 20)
            setBackgroundColor(Color.rgb(12, 15, 24))
        }
        val title = TextView(this).apply {
            text = "MY STOR"
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER_VERTICAL
        }
        root.addView(title)
        root.addView(TextView(this).apply {
            text = "Free apps & games • Trusted sources"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, 4, 0, 18)
        })
        val search = EditText(this).apply {
            hint = "Search sources..."
            setSingleLine(true)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setPadding(14, 10, 14, 10)
            setBackgroundColor(Color.rgb(30, 35, 49))
        }
        root.addView(search)
        val tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 14, 0, 14) }
        listOf("All", "Apps", "Games").forEach { tab ->
            val b = Button(this).apply { text = tab; setOnClickListener { selected = tab; render(search.text.toString()) } }
            tabs.addView(b, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }
        root.addView(tabs)
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val scroll = ScrollView(this).apply { addView(list) }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { render(s?.toString() ?: "") }
            override fun afterTextChanged(s: Editable?) {}
        })
        root.addView(Button(this).apply {
            text = "Browse free sources"
            setOnClickListener { open("https://f-droid.org/") }
        })
        setContentView(root)
        render("")
    }

    private fun render(query: String) {
        list.removeAllViews()
        sources.filter { (selected == "All" || it.kind.contains(selected)) &&
            (it.name.contains(query, true) || it.detail.contains(query, true) || it.kind.contains(query, true)) }
            .forEach { source ->
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(16, 14, 16, 14)
                    setBackgroundColor(Color.rgb(27, 33, 47))
                }
                card.addView(TextView(this).apply { text = source.name; textSize = 19f; setTextColor(Color.WHITE) })
                card.addView(TextView(this).apply { text = source.detail; textSize = 14f; setTextColor(Color.LTGRAY); setPadding(0, 5, 0, 8) })
                card.addView(Button(this).apply { text = "Open source"; setOnClickListener { open(source.url) } })
                val lp = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 12 }
                list.addView(card, lp)
            }
        if (list.childCount == 0) list.addView(TextView(this).apply { text = "No sources found"; setTextColor(Color.WHITE) })
    }

    private fun open(url: String) {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}
