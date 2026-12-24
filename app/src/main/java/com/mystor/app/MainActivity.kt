package com.mystor.app

import android.app.Activity
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.os.Environment
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.graphics.Color
import android.widget.*
import android.text.Editable
import android.text.TextWatcher
import org.json.JSONArray
import java.net.URL

class MainActivity : Activity() {
    data class Entry(val name: String, val category: String, val detail: String, val url: String, val access: String = "Free", val downloadUrl: String = "", val sha256: String = "", val version: String = "", val source: String = "")
    private val entries = mutableListOf(
        Entry("Minecraft", "Games", "Official listing • paid game; check current price", "https://play.google.com/store/apps/details?id=com.mojang.minecraftpe", "Paid"),
        Entry("Roblox", "Games", "Official Google Play listing", "https://play.google.com/store/apps/details?id=com.roblox.client"),
        Entry("Free Fire", "Games", "Official Google Play listing", "https://play.google.com/store/apps/details?id=com.dts.freefireth"),
        Entry("Among Us", "Games", "Official listing • availability and price may vary", "https://play.google.com/store/apps/details?id=com.innersloth.spacemafia", "Check store"),
        Entry("F-Droid", "App Stores", "Free and open-source Android app catalogue", "https://f-droid.org/"),
        Entry("IzzyOnDroid", "App Stores", "Curated free and open-source Android apps", "https://apt.izzysoft.de/fdroid/"),
        Entry("GitHub Releases", "Developer Tools", "Apps published by their developers", "https://github.com/releases"),
        Entry("Google Play", "App Stores", "Official publisher listings and updates", "https://play.google.com/store"),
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
    private lateinit var status: TextView
    private lateinit var search: EditText
    private var selected = "All"
    private val catalogUrl = "https://raw.githubusercontent.com/tasib945537-ux/My_stor/main/catalog/apps.json"
    private val downloadHashes = mutableMapOf<Long, String>()
    private val downloads by lazy { getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager }
    private val downloadReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != DownloadManager.ACTION_DOWNLOAD_COMPLETE) return
            val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
            val expected = downloadHashes.remove(id) ?: return
            downloads.query(DownloadManager.Query().setFilterById(id)).use { cursor ->
                if (!cursor.moveToFirst()) return
                val statusIndex = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                if (statusIndex < 0 || cursor.getInt(statusIndex) != DownloadManager.STATUS_SUCCESSFUL) {
                    status.text = "Download failed. Open the official source page."
                    return
                }
            }
            val uri = downloads.getUriForDownloadedFile(id) ?: return
            try {
                val actual = contentResolver.openInputStream(uri)?.use { input ->
                    val digest = java.security.MessageDigest.getInstance("SHA-256")
                    val buffer = ByteArray(8192)
                    while (true) { val n = input.read(buffer); if (n <= 0) break; digest.update(buffer, 0, n) }
                    digest.digest().joinToString("") { "%02x".format(it) }
                } ?: ""
                if (!actual.equals(expected, true)) {
                    status.text = "Security check failed: APK hash does not match catalogue."
                    return
                }
                val install = Intent(Intent.ACTION_INSTALL_PACKAGE).apply {
                    data = uri
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                status.text = "Hash matched • opening Android installer..."
                startActivity(install)
            } catch (e: Exception) {
                status.text = "Install could not start: " + (e.message ?: "unknown error")
            }
        }
    }
    private val categories = listOf("All", "Games", "Browsers", "Education", "Communication", "Media", "Utilities", "Creativity", "Maps", "App Stores", "Developer Tools", "Security")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 18, 16, 12)
            setBackgroundColor(Color.rgb(12, 15, 24))
        }
        root.addView(TextView(this).apply {
            text = "MY STOR"
            textSize = 29f
            setTextColor(Color.WHITE)
        })
        root.addView(TextView(this).apply {
            text = "Discover apps • games • updates"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, 3, 0, 8)
        })
        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        actions.addView(Button(this).apply {
            text = "Install APK"
            setOnClickListener { chooseApk() }
        }, LinearLayout.LayoutParams(0, -2, 1f))
        actions.addView(Button(this).apply {
            text = "Refresh"
            setOnClickListener { loadCatalog() }
        }, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(actions)
        status = TextView(this).apply {
            text = "Ready • Install only apps you trust"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(2, 3, 2, 5)
        }
        root.addView(status)
        search = EditText(this).apply {
            hint = "Search apps and games..."
            setSingleLine(true)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setPadding(14, 9, 14, 9)
            setBackgroundColor(Color.rgb(30, 35, 49))
        }
        root.addView(search)
        val categoryScroll = HorizontalScrollView(this)
        val tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 7, 0, 7) }
        categories.forEach { tab ->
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
        val filter = IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            registerReceiver(downloadReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(downloadReceiver, filter)
        }
        render("")
        loadCatalog()
    }

    private fun loadCatalog() {
        status.text = "Checking live catalogue..."
        Thread {
            try {
                val connection = URL(catalogUrl).openConnection()
                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                val body = connection.getInputStream().bufferedReader().use { it.readText() }
                val json = JSONArray(body)
                val fresh = mutableListOf<Entry>()
                for (i in 0 until json.length()) {
                    val item = json.getJSONObject(i)
                    val name = item.optString("name")
                    val category = item.optString("category")
                    val detail = item.optString("detail")
                    val url = item.optString("url")
                    val access = item.optString("access", "Free")
                    val downloadUrl = item.optString("downloadUrl")
                    val sha256 = item.optString("sha256")
                    val version = item.optString("version")
                    val source = item.optString("source")
                    if (name.isNotBlank() && url.startsWith("https://")) fresh.add(Entry(name, category, detail, url, access, downloadUrl, sha256, version, source))
                }
                runOnUiThread {
                    if (fresh.isNotEmpty()) {
                        entries.clear()
                        entries.addAll(fresh)
                        status.text = "Live catalogue loaded • ${entries.size} listings"
                    } else status.text = "Using built-in catalogue"
                    render(search.text.toString())
                }
            } catch (_: Exception) {
                runOnUiThread { status.text = "Offline • showing saved catalogue" }
            }
        }.start()
    }

    private fun render(query: String) {
        list.removeAllViews()
        entries.filter { (selected == "All" || it.category == selected) &&
            (it.name.contains(query, true) || it.detail.contains(query, true) || it.category.contains(query, true)) }
            .forEach { entry ->
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(14, 12, 14, 12)
                    setBackgroundColor(Color.rgb(27, 33, 47))
                }
                card.addView(TextView(this).apply {
                    text = entry.name
                    textSize = 18f
                    setTextColor(Color.WHITE)
                })
                card.addView(TextView(this).apply {
                    text = "${entry.category} • ${entry.access}\n${entry.detail}"
                    textSize = 12f
                    setTextColor(Color.LTGRAY)
                    setPadding(0, 4, 0, 6)
                })
                if (entry.downloadUrl.startsWith("https://") && entry.sha256.matches(Regex("[a-fA-F0-9]{64}"))) {
                    card.addView(Button(this).apply {
                        text = if (entry.version.isNotBlank()) "Download & Install • " + entry.version else "Download & Install"
                        setOnClickListener { downloadAndInstall(entry) }
                    })
                }
                card.addView(Button(this).apply {
                    text = if (entry.access == "Paid") "View official store page" else "View source / details"
                    setOnClickListener { open(entry.url) }
                })
                list.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 9 })
            }
        if (list.childCount == 0) list.addView(TextView(this).apply {
            text = "No matching apps. Try another search."
            setTextColor(Color.WHITE)
        })
    }


    private fun downloadAndInstall(entry: Entry) {
        try {
            if (android.os.Build.VERSION.SDK_INT >= 26 && !packageManager.canRequestPackageInstalls()) {
                status.text = "Allow My Stor to request installs, then tap Download & Install again."
                startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:$packageName")))
                return
            }
            val request = DownloadManager.Request(Uri.parse(entry.downloadUrl)).apply {
                setTitle(entry.name)
                setDescription("Source: " + entry.url)
                setMimeType("application/vnd.android.package-archive")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setAllowedOverMetered(true)
                setAllowedOverRoaming(false)
                setDestinationInExternalFilesDir(this@MainActivity, Environment.DIRECTORY_DOWNLOADS, entry.name.replace(Regex("[^A-Za-z0-9._-]"), "_") + ".apk")
            }
            val id = downloads.enqueue(request)
            downloadHashes[id] = entry.sha256.lowercase()
            status.text = "Downloading " + entry.name + " • Android will ask before installation."
        } catch (e: Exception) {
            status.text = "Download could not start: " + (e.message ?: "unknown error")
        }
    }

    override fun onDestroy() {
        try { unregisterReceiver(downloadReceiver) } catch (_: Exception) {}
        super.onDestroy()
    }

    private fun chooseApk() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/vnd.android.package-archive"
        }
        startActivityForResult(intent, 410)
    }

    @Deprecated("Legacy activity result used for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != 410 || resultCode != RESULT_OK) return
        val apkUri = data?.data ?: return
        if (android.os.Build.VERSION.SDK_INT >= 26 && !packageManager.canRequestPackageInstalls()) {
            status.text = "Allow My Stor to request installs, then choose the APK again."
            startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:$packageName")))
            return
        }
        try {
            val install = Intent(Intent.ACTION_INSTALL_PACKAGE).apply {
                this.data = apkUri
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(install)
        } catch (e: Exception) {
            status.text = "Could not open Android installer: ${e.message ?: "unknown error"}"
        }
    }

    private fun open(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            Toast.makeText(this, "No app can open this link", Toast.LENGTH_SHORT).show()
        }
    }
}
