package com.kalkanguard.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.VpnService
import android.os.Bundle
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private var korumaAktif = false

    private fun kartStili(renk: String, kenarlik: String): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.parseColor(renk))
            cornerRadius = 32f
            setStroke(3, Color.parseColor(kenarlik))
        }
    }

    private fun butonStili(renk: String): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.parseColor(renk))
            cornerRadius = 24f
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("KalkanPrefs", Context.MODE_PRIVATE)

        val scroll = ScrollView(this).apply { setBackgroundColor(Color.parseColor("#0B1120")) }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(44, 64, 44, 64)
        }

        // Başlık Kartı
        val headerCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
            background = kartStili("#1E293B", "#334155")
            gravity = Gravity.CENTER
        }
        val title = TextView(this).apply {
            text = "🛡️ KalkanGuard Pro"
            textSize = 24f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#38BDF8"))
            gravity = Gravity.CENTER
        }
        val statusText = TextView(this).apply {
            text = "● Koruma Hazır (Başlatmak için dokunun)"
            textSize = 14f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 12, 0, 28)
            gravity = Gravity.CENTER
        }
        val vpnBtn = Button(this).apply {
            text = "KORUMAYI BAŞLAT"
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            background = butonStili("#0284C7")
            setPadding(32, 28, 32, 28)
            setOnClickListener {
                if (!korumaAktif) {
                    val intent = VpnService.prepare(this@MainActivity)
                    if (intent != null) startActivityForResult(intent, 0) else onActivityResult(0, RESULT_OK, null)
                    korumaAktif = true
                    text = "KORUMAYI DURDUR"
                    background = butonStili("#DC2626")
                    statusText.text = "● TAM KORUMA AKTİF (Ağ Filtreleniyor)"
                    statusText.setTextColor(Color.parseColor("#4ADE80"))
                } else {
                    stopService(Intent(this@MainActivity, KalkanVpnService::class.java))
                    korumaAktif = false
                    text = "KORUMAYI BAŞLAT"
                    background = butonStili("#0284C7")
                    statusText.text = "● Koruma Durduruldu"
                    statusText.setTextColor(Color.parseColor("#F87171"))
                }
            }
        }
        headerCard.addView(title); headerCard.addView(statusText); headerCard.addView(vpnBtn)

        // Bağlantı Analiz Kartı
        val scanCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 36, 36, 36)
            background = kartStili("#1E293B", "#334155")
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.setMargins(0, 32, 0, 0)
            layoutParams = lp
        }
        val scanTitle = TextView(this).apply {
            text = "🔍 Akıllı Link Kontrolü"
            textSize = 17f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, 16)
        }
        val urlInput = EditText(this).apply {
            hint = "Kontrol edilecek adresi yazın..."
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#64748B"))
            setPadding(28, 24, 28, 24)
            background = kartStili("#0F172A", "#334155")
        }
        val resText = TextView(this).apply {
            textSize = 14f
            setPadding(0, 20, 0, 0)
            setTextColor(Color.WHITE)
        }
        val scanBtn = Button(this).apply {
            text = "BAĞLANTIYI ANALİZ ET"
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            background = butonStili("#334155")
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.setMargins(0, 20, 0, 0)
            layoutParams = lp
            setOnClickListener {
                val u = urlInput.text.toString().lowercase().trim().removePrefix("https://").removePrefix("http://").removePrefix("www.")
                val kara = prefs.getStringSet("kara", emptySet()) ?: emptySet()
                val beyaz = prefs.getStringSet("beyaz", emptySet()) ?: emptySet()
                when {
                    u.isEmpty() -> resText.text = "Lütfen bir adres girin."
                    beyaz.any { u.contains(it) } -> {
                        resText.text = "✅ İZİNLİ LİSTE: Güvenilir olarak işaretlediniz."
                        resText.setTextColor(Color.parseColor("#4ADE80"))
                    }
                    kara.any { u.contains(it) } -> {
                        resText.text = "🛑 KARA LİSTE: Sizin tarafınızdan engellenmiş!"
                        resText.setTextColor(Color.parseColor("#F87171"))
                    }
                    listOf(".xyz", ".top", ".online", "odeme", "iade", "ceza", "ptt-", "edevlet-").any { u.contains(it) } -> {
                        resText.text = "🛑 TEHLİKELİ SİTE: Oltalama ve sahte kurum şüphesi!"
                        resText.setTextColor(Color.parseColor("#F87171"))
                    }
                    else -> {
                        resText.text = "✅ GÜVENLİ GÖRÜNÜYOR: Risk tespit edilmedi."
                        resText.setTextColor(Color.parseColor("#4ADE80"))
                    }
                }
            }
        }
        scanCard.addView(scanTitle); scanCard.addView(urlInput); scanCard.addView(scanBtn); scanCard.addView(resText)

        // Özel Kara Liste & İzinli Liste Kartı
        val listCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 36, 36, 36)
            background = kartStili("#1E293B", "#334155")
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.setMargins(0, 32, 0, 0)
            layoutParams = lp
        }
        val listTitle = TextView(this).apply {
            text = "📋 Özel Kara & İzinli Liste"
            textSize = 17f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, 16)
        }
        val domainInput = EditText(this).apply {
            hint = "Site adı (örn: ornek.com)"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#64748B"))
            setPadding(28, 24, 28, 24)
            background = kartStili("#0F172A", "#334155")
        }
        val listDisplay = TextView(this).apply {
            textSize = 13f
            setTextColor(Color.parseColor("#CBD5E1"))
            setPadding(0, 20, 0, 0)
        }
        fun listeyiYenile() {
            val k = prefs.getStringSet("kara", emptySet())?.joinToString(", ") ?: "Boş"
            val b = prefs.getStringSet("beyaz", emptySet())?.joinToString(", ") ?: "Boş"
            listDisplay.text = "🚫 Engellenenler: ${if (k.isEmpty()) "Yok" else k}\n✅ İzin Verilenler: ${if (b.isEmpty()) "Yok" else b}"
        }
        listeyiYenile()

        val btnRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.setMargins(0, 20, 0, 0)
            layoutParams = lp
        }
        val blockBtn = Button(this).apply {
            text = "🚫 Engelle"
            setTextColor(Color.WHITE)
            background = butonStili("#DC2626")
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(0, 0, 10, 0) }
            setOnClickListener {
                val d = domainInput.text.toString().lowercase().trim()
                if (d.isNotEmpty()) {
                    val k = prefs.getStringSet("kara", emptySet())!!.toMutableSet().apply { add(d) }
                    val b = prefs.getStringSet("beyaz", emptySet())!!.toMutableSet().apply { remove(d) }
                    prefs.edit().putStringSet("kara", k).putStringSet("beyaz", b).apply()
                    domainInput.setText("")
                    listeyiYenile()
                }
            }
        }
        val allowBtn = Button(this).apply {
            text = "✅ İzin Ver"
            setTextColor(Color.WHITE)
            background = butonStili("#16A34A")
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(10, 0, 0, 0) }
            setOnClickListener {
                val d = domainInput.text.toString().lowercase().trim()
                if (d.isNotEmpty()) {
                    val b = prefs.getStringSet("beyaz", emptySet())!!.toMutableSet().apply { add(d) }
                    val k = prefs.getStringSet("kara", emptySet())!!.toMutableSet().apply { remove(d) }


cd ~/KalkanGuard-Android && mkdir -p app/src/main/res/drawable app/src/main/res/mipmap-anydpi-v26 && python3 -c '
s = "http://android.com"
open("app/src/main/res/drawable/ic_kalkan.xml","w").write(f"<vector xmlns:android=\"{s}\" android:width=\"108dp\" android:height=\"108dp\" android:viewportWidth=\"24\" android:viewportHeight=\"24\"><path android:fillColor=\"#0F172A\" android:pathData=\"M0,0h24v24h-24z\"/><path android:fillColor=\"#38BDF8\" android:pathData=\"M12,2L4,5v6.09c0,5.05 3.41,9.76 8,10.91c4.59,-1.15 8,-5.86 8,-10.91V5L12,2z\"/><path android:fillColor=\"#0F172A\" android:pathData=\"M10.5,14.5l-2.5,-2.5l1.41,-1.41l1.09,1.08l3.59,-3.59l1.41,1.41z\"/></vector>")
open("app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml","w").write(f"<adaptive-icon xmlns:android=\"{s}\"><background android:drawable=\"@drawable/ic_kalkan\"/><foreground android:drawable=\"@drawable/ic_kalkan\"/></adaptive-icon>")
'

cat << 'EOF' > app/src/main/java/com/kalkanguard/app/MainActivity.kt
package com.kalkanguard.app
import android.app.Activity
import android.content.*
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.net.VpnService
import android.os.Bundle
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private var korumaAktif = false
    private fun kart(r: String, k: String) = GradientDrawable().apply { setColor(Color.parseColor(r)); cornerRadius = 32f; setStroke(3, Color.parseColor(k)) }
    private fun btn(r: String) = GradientDrawable().apply { setColor(Color.parseColor(r)); cornerRadius = 24f }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("KalkanPrefs", Context.MODE_PRIVATE)
        val scroll = ScrollView(this).apply { setBackgroundColor(Color.parseColor("#0B1120")) }
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(44, 64, 44, 64) }

        val hCard = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 40, 40, 40); background = kart("#1E293B", "#334155"); gravity = Gravity.CENTER }
        val title = TextView(this).apply { text = "🛡️ KalkanGuard Pro"; textSize = 24f; setTypeface(null, Typeface.BOLD); setTextColor(Color.parseColor("#38BDF8")); gravity = Gravity.CENTER }
        val stTxt = TextView(this).apply { text = "● Koruma Hazır"; textSize = 14f; setTextColor(Color.parseColor("#94A3B8")); setPadding(0, 12, 0, 24); gravity = Gravity.CENTER }
        val vpnBtn = Button(this).apply {
            text = "KORUMAYI BAŞLAT"; setTextColor(Color.WHITE); setTypeface(null, Typeface.BOLD); background = btn("#0284C7")
            setOnClickListener {
                if (!korumaAktif) {
                    val i = VpnService.prepare(this@MainActivity)
                    if (i != null) startActivityForResult(i, 0) else onActivityResult(0, RESULT_OK, null)
                    korumaAktif = true; text = "KORUMAYI DURDUR"; background = btn("#DC2626"); stTxt.text = "● TAM KORUMA AKTİF"; stTxt.setTextColor(Color.parseColor("#4ADE80"))
                } else {
                    stopService(Intent(this@MainActivity, KalkanVpnService::class.java))
                    korumaAktif = false; text = "KORUMAYI BAŞLAT"; background = btn("#0284C7"); stTxt.text = "● Koruma Durduruldu"; stTxt.setTextColor(Color.parseColor("#F87171"))
                }
            }
        }
        hCard.addView(title); hCard.addView(stTxt); hCard.addView(vpnBtn)
        val sCard = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(36, 36, 36, 36); background = kart("#1E293B", "#334155"); layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 32, 0, 0) } }
        val sTitle = TextView(this).apply { text = "🔍 Akıllı Link Kontrolü"; textSize = 17f; setTypeface(null, Typeface.BOLD); setTextColor(Color.WHITE); setPadding(0, 0, 0, 16) }
        val uIn = EditText(this).apply { hint = "Kontrol edilecek adresi yazın..."; setTextColor(Color.WHITE); setHintTextColor(Color.GRAY); setPadding(28, 24, 28, 24); background = kart("#0F172A", "#334155") }
        val rTxt = TextView(this).apply { textSize = 14f; setPadding(0, 20, 0, 0); setTextColor(Color.WHITE) }
        val sBtn = Button(this).apply {
            text = "BAĞLANTIYI ANALİZ ET"; setTextColor(Color.WHITE); background = btn("#334155"); layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 20, 0, 0) }
            setOnClickListener {
                val u = uIn.text.toString().lowercase().trim().removePrefix("https://").removePrefix("http://").removePrefix("www.")
                val k = prefs.getStringSet("kara", emptySet()) ?: emptySet(); val b = prefs.getStringSet("beyaz", emptySet()) ?: emptySet()
                when {
                    u.isEmpty() -> rTxt.text = "Lütfen bir adres girin."
                    b.any { u.contains(it) } -> { rTxt.text = "✅ İZİNLİ LİSTE: Güvenilir site."; rTxt.setTextColor(Color.parseColor("#4ADE80")) }
                    k.any { u.contains(it) } -> { rTxt.text = "🛑 KARA LİSTE: Engellenmiş site!"; rTxt.setTextColor(Color.parseColor("#F87171")) }
                    listOf(".xyz", ".top", ".online", "odeme", "iade", "ceza", "ptt-", "edevlet-").any { u.contains(it) } -> { rTxt.text = "🛑 TEHLİKELİ SİTE: Oltalama şüphesi!"; rTxt.setTextColor(Color.parseColor("#F87171")) }
                    else -> { rTxt.text = "✅ GÜVENLİ GÖRÜNÜYOR"; rTxt.setTextColor(Color.parseColor("#4ADE80")) }
                }
            }
        }
        sCard.addView(sTitle); sCard.addView(uIn); sCard.addView(sBtn); sCard.addView(rTxt)

        val lCard = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(36, 36, 36, 36); background = kart("#1E293B", "#334155"); layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 32, 0, 0) } }
        val lTitle = TextView(this).apply { text = "📋 Özel Kara & İzinli Liste"; textSize = 17f; setTypeface(null, Typeface.BOLD); setTextColor(Color.WHITE); setPadding(0, 0, 0, 16) }
        val dIn = EditText(this).apply { hint = "Site adı (örn: ornek.com)"; setTextColor(Color.WHITE); setHintTextColor(Color.GRAY); setPadding(28, 24, 28, 24); background = kart("#0F172A", "#334155") }
        val lDisp = TextView(this).apply { textSize = 13f; setTextColor(Color.parseColor("#CBD5E1")); setPadding(0, 20, 0, 0) }
        fun yenile() {
            val k = prefs.getStringSet("kara", emptySet())?.joinToString(", ") ?: ""; val b = prefs.getStringSet("beyaz", emptySet())?.joinToString(", ") ?: ""
            lDisp.text = "🚫 Engellenenler: ${k.ifEmpty { "Yok" }}\n✅ İzin Verilenler: ${b.ifEmpty { "Yok" }}"
        }
        yenile()
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 20, 0, 0) } }
        val bBtn = Button(this).apply {
            text = "🚫 Engelle"; setTextColor(Color.WHITE); background = btn("#DC2626"); layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(0, 0, 10, 0) }
            setOnClickListener {
                val d = dIn.text.toString().lowercase().trim()
                if (d.isNotEmpty()) {
                    prefs.edit().putStringSet("kara", prefs.getStringSet("kara", emptySet())!!.toMutableSet().apply { add(d) }).putStringSet("beyaz", prefs.getStringSet("beyaz", emptySet())!!.toMutableSet().apply { remove(d) }).apply()
                    dIn.setText(""); yenile()
                }
            }
        }
        val aBtn = Button(this).apply {
            text = "✅ İzin Ver"; setTextColor(Color.WHITE); background = btn("#16A34A"); layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(10, 0, 0, 0) }
            setOnClickListener {
                val d = dIn.text.toString().lowercase().trim()
                if (d.isNotEmpty()) {
                    prefs.edit().putStringSet("beyaz", prefs.getStringSet("beyaz", emptySet())!!.toMutableSet().apply { add(d) }).putStringSet("kara", prefs.getStringSet("kara", emptySet())!!.toMutableSet().apply { remove(d) }).apply()
                    dIn.setText(""); yenile()
                }
            }
        }
        row.addView(bBtn); row.addView(aBtn); lCard.addView(lTitle); lCard.addView(dIn); lCard.addView(row); lCard.addView(lDisp)
        root.addView(hCard); root.addView(sCard); root.addView(lCard); scroll.addView(root); setContentView(scroll)
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) { super.onActivityResult(requestCode, resultCode, data); if (resultCode == RESULT_OK) startService(Intent(this, KalkanVpnService::class.java)) }
}
