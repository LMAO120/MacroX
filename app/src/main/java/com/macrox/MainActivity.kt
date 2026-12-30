package com.macrox.app

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import android.net.Uri
import android.graphics.BitmapFactory
import android.view.Gravity
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var templateInfo: TextView
    private var templateUri: Uri? = null
    private val picker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            templateUri = uri
            getSharedPreferences("macrox", MODE_PRIVATE).edit().putString("template_uri", uri.toString()).apply()
            templateInfo.text = "Template: ${uri.lastPathSegment ?: "gambar dipilih"}"
            MacroAccessibilityService.templateUri = uri
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val saved = getSharedPreferences("macrox", MODE_PRIVATE).getString("template_uri", null)
        if (saved != null) { templateUri = Uri.parse(saved); MacroAccessibilityService.templateUri = templateUri }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(22, 24, 22, 24); setBackgroundColor(Color.rgb(245,247,251))
        }
        val title = TextView(this).apply { text="MacroX"; textSize=30f; setTextColor(Color.rgb(25,35,65)); typeface=Typeface.DEFAULT_BOLD }
        val sub = TextView(this).apply { text="Automation studio"; textSize=14f; setTextColor(Color.GRAY) }
        status = TextView(this).apply { text="Status: siap"; textSize=15f; setTextColor(Color.rgb(40,120,80)); setPadding(0,18,0,12) }
        templateInfo = TextView(this).apply { text=if(templateUri==null) "Template: belum dipilih" else "Template: tersimpan"; setTextColor(Color.DKGRAY) }
        page.addView(title); page.addView(sub); page.addView(status)
        page.addView(section("1. Aktifkan layanan MacroX"))
        page.addView(button("Buka pengaturan Accessibility") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })
        page.addView(section("2. Pilih gambar target"))
        page.addView(templateInfo)
        page.addView(button("Pilih gambar dari galeri") { picker.launch(arrayOf("image/*")) })
        page.addView(section("3. Jalankan automation"))
        page.addView(button("Mulai deteksi gambar + auto click") {
            if (MacroAccessibilityService.instance == null) {
                status.text = "Aktifkan layanan Accessibility terlebih dahulu."
            } else if (templateUri == null) {
                status.text = "Pilih gambar target terlebih dahulu."
            } else {
                MacroAccessibilityService.instance?.startImageLoop()
                status.text = "Status: deteksi berjalan"
            }
        })
        page.addView(button("Stop automation") {
            MacroAccessibilityService.instance?.stopLoop()
            status.text = "Status: dihentikan"
        })
        page.addView(section("Pengaturan"))
        page.addView(TextView(this).apply {
            text="Mode saat ini: pencarian template layar penuh • klik sekali saat cocok • jeda 1,2 detik.\n\nCatatan: Android akan meminta izin Accessibility. MacroX hanya melakukan gesture ketika kamu menekan Mulai."
            textSize=13f; setTextColor(Color.DKGRAY); setPadding(0,8,0,12)
        })
        setContentView(ScrollView(this).apply { addView(page) })
    }

    private fun section(s:String)=TextView(this).apply { text=s; textSize=17f; typeface=Typeface.DEFAULT_BOLD; setTextColor(Color.rgb(35,48,80)); setPadding(0,22,0,8) }
    private fun button(s:String, action:()->Unit)=Button(this).apply {
        text=s; isAllCaps=false; setTextColor(Color.WHITE); setBackgroundColor(Color.rgb(70,95,255))
        setOnClickListener { action() }
        val p=LinearLayout.LayoutParams(-1,-2); p.bottomMargin=8; layoutParams=p
    }
}
