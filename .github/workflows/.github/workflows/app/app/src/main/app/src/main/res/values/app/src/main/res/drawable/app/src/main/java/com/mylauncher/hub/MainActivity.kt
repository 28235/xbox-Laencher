package com.mylauncher.hub

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextClock
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val accent = Color.parseColor("#3DDC84")
    private val panel = Color.parseColor("#1C2A22")
    private lateinit var appsContainer: LinearLayout

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hideBars()
        setContentView(buildUi())
    }

    override fun onResume() {
        super.onResume()
        hideBars()
        fillApps()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideBars()
    }

    // The launcher stays on the home screen when Back is pressed.
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
    }

    @Suppress("DEPRECATION")
    private fun hideBars() {
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
    }

    // ---------------------------------------------------------------- UI

    private fun buildUi(): View {
        val bg = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.parseColor("#0A0F0C"), Color.parseColor("#0F3D22"))
        )
        val scroll = ScrollView(this)
        scroll.background = bg
        scroll.isFillViewport = true
        scroll.clipToPadding = false
        scroll.setPadding(dp(40), dp(24), dp(40), dp(24))

        val content = LinearLayout(this)
        content.orientation = LinearLayout.VERTICAL
        content.clipChildren = false
        scroll.addView(content)

        content.addView(header())

        content.addView(sectionTitle("الألعاب والخدمات"))
        content.addView(
            row(
                tile("☁️", null, "اللعب السحابي", true) {
                    openUrl("https://www.xbox.com/play")
                },
                tile("🛡️", null, "VPN / المنطقة", true,
                    onLong = { pickVpnApp() }) { openVpn() },
                tile("🌐", null, "المتصفح", true) {
                    openUrl("https://www.google.com")
                }
            )
        )

        content.addView(sectionTitle("الإعدادات"))
        content.addView(
            row(
                tile("⚙️", null, "كل الإعدادات", true) { startSafe(Intent(Settings.ACTION_SETTINGS)) },
                tile("📶", null, "الشبكة", true) { startSafe(Intent(Settings.ACTION_WIFI_SETTINGS)) },
                tile("🖥️", null, "الشاشة", true) { startSafe(Intent(Settings.ACTION_DISPLAY_SETTINGS)) },
                tile("🔊", null, "الصوت", true) { startSafe(Intent(Settings.ACTION_SOUND_SETTINGS)) },
                tile("🎮", null, "البلوتوث / يد التحكم", true) { startSafe(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) }
            )
        )

        content.addView(sectionTitle("تطبيقاتي  (ضغطة مطولة = معلومات التطبيق / حذف)"))
        appsContainer = LinearLayout(this)
        appsContainer.orientation = LinearLayout.VERTICAL
        appsContainer.clipChildren = false
        content.addView(appsContainer)

        return scroll
    }

    private fun header(): View {
        val bar = LinearLayout(this)
        bar.orientation = LinearLayout.HORIZONTAL
        bar.gravity = Gravity.CENTER_VERTICAL
        bar.setPadding(0, 0, 0, dp(8))

        val logo = TextView(this)
        logo.text = "G"
        logo.setTextColor(Color.BLACK)
        logo.textSize = 24f
        logo.typeface = Typeface.DEFAULT_BOLD
        logo.gravity = Gravity.CENTER
        val circle = GradientDrawable()
        circle.shape = GradientDrawable.OVAL
        circle.setColor(accent)
        logo.background = circle
        logo.layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
        bar.addView(logo)

        val title = TextView(this)
        title.text = "GameHub"
        title.setTextColor(Color.WHITE)
        title.textSize = 24f
        title.typeface = Typeface.DEFAULT_BOLD
        title.setPadding(dp(14), 0, 0, 0)
        bar.addView(title)

        val spacer = View(this)
        spacer.layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
        bar.addView(spacer)

        val clock = TextClock(this)
        clock.format24Hour = "HH:mm  •  EEEE d MMMM"
        clock.format12Hour = "HH:mm  •  EEEE d MMMM"
        clock.setTextColor(Color.WHITE)
        clock.textSize = 18f
        bar.addView(clock)

        return bar
    }

    private fun sectionTitle(text: String): View {
        val t = TextView(this)
        t.text = text
        t.setTextColor(accent)
        t.textSize = 18f
        t.typeface = Typeface.DEFAULT_BOLD
        t.setPadding(dp(8), dp(18), 0, dp(4))
        return t
    }

    private fun row(vararg views: View): View {
        val h = HorizontalScrollView(this)
        h.isHorizontalScrollBarEnabled = false
        h.clipChildren = false
        h.clipToPadding = false
        h.setPadding(dp(10), dp(10), dp(10), dp(10))
        val l = LinearLayout(this)
        l.orientation = LinearLayout.HORIZONTAL
        l.clipChildren = false
        views.forEach { l.addView(it) }
        h.addView(l)
        return h
    }

    private fun shape(color: Int, focused: Boolean): GradientDrawable {
        val g = GradientDrawable()
        g.cornerRadius = dp(14).toFloat()
        g.setColor(if (focused) Color.parseColor("#2A4535") else color)
        g.setStroke(dp(3), if (focused) Color.WHITE else Color.TRANSPARENT)
        return g
    }

    private fun tile(
        emoji: String?,
        icon: Drawable?,
        label: String,
        big: Boolean,
        onLong: (() -> Unit)? = null,
        onClick: () -> Unit
    ): View {
        val w = if (big) 220 else 130
        val h = if (big) 140 else 130

        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.gravity = Gravity.CENTER
        val lp = LinearLayout.LayoutParams(dp(w), dp(h))
        lp.setMargins(dp(8), dp(8), dp(8), dp(8))
        box.layoutParams = lp
        box.isFocusable = true
        box.isClickable = true
        box.background = shape(panel, false)

        if (emoji != null) {
            val e = TextView(this)
            e.text = emoji
            e.textSize = 34f
            e.gravity = Gravity.CENTER
            box.addView(e)
        }
        if (icon != null) {
            val img = ImageView(this)
            img.setImageDrawable(icon)
            img.layoutParams = LinearLayout.LayoutParams(dp(56), dp(56))
            box.addView(img)
        }
        val t = TextView(this)
        t.text = label
        t.setTextColor(Color.WHITE)
        t.textSize = if (big) 16f else 13f
        t.gravity = Gravity.CENTER
        t.maxLines = 1
        t.ellipsize = TextUtils.TruncateAt.END
        t.setPadding(dp(6), dp(8), dp(6), 0)
        box.addView(t)

        box.setOnFocusChangeListener { v, focused ->
            val s = if (focused) 1.08f else 1f
            v.animate().scaleX(s).scaleY(s).setDuration(120).start()
            v.background = shape(panel, focused)
        }
        box.setOnClickListener { onClick() }
        box.setOnLongClickListener {
            if (onLong != null) {
                onLong()
                true
            } else false
        }
        return box
    }

    // ---------------------------------------------------------------- apps

    private fun loadApps(): List<ResolveInfo> {
        val pm = packageManager
        val all = ArrayList<ResolveInfo>()
        all.addAll(
            pm.queryIntentActivities(
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0
            )
        )
        all.addAll(
            pm.queryIntentActivities(
                Intent(Intent.ACTION_MAIN).addCategory("android.intent.category.LEANBACK_LAUNCHER"), 0
            )
        )
        return all
            .filter { it.activityInfo.packageName != packageName }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(pm).toString().lowercase() }
    }

    private fun fillApps() {
        appsContainer.removeAllViews()
        val pm = packageManager
        loadApps().chunked(6).forEach { chunk ->
            val views = chunk.map { ri ->
                val pkg = ri.activityInfo.packageName
                tile(
                    null,
                    ri.loadIcon(pm),
                    ri.loadLabel(pm).toString(),
                    false,
                    onLong = {
                        startSafe(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:$pkg")
                            )
                        )
                    }
                ) { launch(ri) }
            }
            appsContainer.addView(row(*views.toTypedArray()))
        }
    }

    private fun launch(ri: ResolveInfo) {
        val i = Intent(Intent.ACTION_MAIN)
        i.setClassName(ri.activityInfo.packageName, ri.activityInfo.name)
        startSafe(i)
    }

    // ---------------------------------------------------------------- VPN / region

    private fun openVpn() {
        val pkg = getSharedPreferences("hub", MODE_PRIVATE).getString("vpn_pkg", null)
        val target = if (pkg == null) null else loadApps().firstOrNull { it.activityInfo.packageName == pkg }
        if (target == null) pickVpnApp() else launch(target)
    }

    private fun pickVpnApp() {
        val apps = loadApps()
        val names = apps.map { it.loadLabel(packageManager).toString() }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("اختر تطبيق الـVPN لاختيار المنطقة")
            .setItems(names) { _, i ->
                getSharedPreferences("hub", MODE_PRIVATE).edit()
                    .putString("vpn_pkg", apps[i].activityInfo.packageName).apply()
                launch(apps[i])
            }
            .setNeutralButton("إعدادات VPN") { _, _ ->
                startSafe(Intent(Settings.ACTION_VPN_SETTINGS))
            }
            .show()
    }

    // ---------------------------------------------------------------- helpers

    private fun openUrl(url: String) {
        startSafe(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    private fun startSafe(intent: Intent) {
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "تعذّر الفتح على هذا الجهاز", Toast.LENGTH_SHORT).show()
        }
    }
}
