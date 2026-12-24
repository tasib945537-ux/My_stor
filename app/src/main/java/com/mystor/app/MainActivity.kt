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
    data class Entry(val name: String, val category: String, val detail: String, val url: String, val access: String = "Free")
    private val entries = listOf(
        Entry("Minecraft", "Games", "Official Minecraft listing • paid game; check current price", "https://play.google.com/store/apps/details?id=com.mojang.minecraftpe", "Paid"),
        Entry("Roblox", "Games", "Official game platform listing", "https://play.google.com/store/apps/details?id=com.roblox.client"),
        Entry("Free Fire", "Games", "Official game listing", "https://play.google.com/store/apps/details?id=com.dts.freefireth"),
        Entry("Among Us", "Games", "Official game listing • availability and price may vary", "https://play.google.com/store/apps/details?id=com.innersloth.spacemafia", "Check store"),
        Entry("F-Droid", "App Stores", "Free and open-source Android app catalogue", "https://f-droid.org/"),
        Entry("IzzyOnDroid", "App Stores", "Curated free and open-source Android apps", "https://apt.izzysoft.de/fdroid/"),
        Entry("GitHub Releases", "Developer Tools", "Apps and games released by their developers", "https://github.com/releases"),
        Entry("Google Play", "App Stores", "Official publisher listings, pricing and updates", "https://play.google.com/store"),
        Entry("Firefox", "Browsers", "Official browser listing", "https://play.google.com/store/apps/details?id=org.mozilla.firefox"),
        Entry("Brave Browser", "Browsers", "Official browser listing", "https://play.google.com/store/apps/details?id=com.brave.browser"),
        Entry("VLC", "Media", "Free media player", "https://play.google.com/store/apps/details?id=org.videolan.vlc"),
        Entry("Krita", "Creativity", "Digital painting app information", "https://krita.org/"),
        Entry("Wikipedia", "Education", "Free encyclopedia app", "https://play.google.com/store/apps/details?id=org.wikipedia"),
        Entry("Khan Academy", "Education", "Free learning app", "https://play.google.com/store/apps/details?id=org.khanacademy.android"),
        Entry("Telegram", "Communication", "Official app listing", "https://play.google.com/store/apps/details?id=org.telegram.messenger"),
        Entry("Signal", "Communication", "Official app listing", "https://play.google.com/store/apps/details?id=org.thoughtcrime.securesms"),
        Entry("Organic Maps", "Maps", "Free offline maps", "https://play.google.com/store/apps/details?id=app.organicmaps"),
        Entry("Amaze File Manager", "Utilities", "Open-source file manager", "https://f-droid.org/packages/com.amaze.filemanager/"),
        Entry("KeePassDX", "Security", "Open-source password manager", "https://f-droid.org/packages/com.kunzisoft.keepass.libre/"),
        Entry("SimpleX Chat", "Communication", "Privacy-focused messenger", "https://simplex.chat/")
    )

    private lateinit var list: LinearLayout
    private var selected = "All"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 22, 18, 18)
            setBackgroundColor(Color.rgb(12, 15, 24))
        }
        root.addView(TextView(this).apply {
            text = "MY STOR"
            textSize = 29f
            setTextColor(Color.WHITE)
        })
        root.addView(TextView(this).apply {
            text = "Apps, games and more from the web"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, 4, 0, 14)
        })
        val search = EditText(this).apply {
            hint = "Search Minecraft, apps, games..."
            setSingleLine(true)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setPadding(14, 10, 14, 10)
            setBackgroundColor(Color.rgb(30, 35, 49))
        }
        root.addView(search)
        val categoryScroll = HorizontalScrollView(this)
        val tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 10, 0, 10) }
        listOf("All", "Games", "Browsers", "Education", "Communication", "Media", "Utilities", "Creativity", "Maps", "App Stores", "Developer Tools").forEach { tab ->
            tabs.addView(Button(this).apply {
                text = tab
                setOnClickListener { selected = tab; render(search.text.toString()) }
            })
        }
        categoryScroll.addView(tabs)
        root.addView(categoryScroll)
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(ScrollView(this).apply { addView(list) }, LinearLayout.LayoutParams(-1, 0, 1f))
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { render(s?.toString() ?: "") }
            override fun afterTextChanged(s: Editable?) {}
        })
        setContentView(root)
        render("")
    }

    private fun render(query: String) {
        list.removeAllViews()
        entries.filter { (selected == "All" || it.category == selected) &&
            (it.name.contains(query, true) || it.detail.contains(query, true) || it.category.contains(query, true)) }
            .forEach { entry ->
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(15, 13, 15, 13)
                    setBackgroundColor(Color.rgb(27, 33, 47))
                }
                card.addView(TextView(this).apply {
                    text = entry.name
                    textSize = 19f
                    setTextColor(Color.WHITE)
                })
                card.addView(TextView(this).apply {
                    text = "${entry.category} • ${entry.access}\n${entry.detail}"
                    textSize = 13f
                    setTextColor(Color.LTGRAY)
                    setPadding(0, 5, 0, 7)
                })
                card.addView(Button(this).apply {
                    text = if (entry.access == "Paid") "View official store page" else "Open official source"
                    setOnClickListener { open(entry.url) }
                })
                list.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 10 })
            }
        if (list.childCount == 0) list.addView(TextView(this).apply {
            text = "No matching apps yet. Try another search."
            setTextColor(Color.WHITE)
        })
    }

    private fun open(url: String) {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}
