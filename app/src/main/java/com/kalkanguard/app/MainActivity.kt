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
        val title = TextView(this).apply { text = "KalkanGuard Pro"; textSize = 24f; setTypeface(null, Typeface.BOLD); setTextColor(Color.parseColor("#38BDF8")); gravity = Gravity.CENTER }
        val stTxt = TextView(this).apply { text = "Koruma Hazir"; textSize = 14f; setTextColor(Color.parseColor("#94A3B8")); setPadding(0, 12, 0, 24); gravity = Gravity.CENTER }
        val vpnBtn = Button(this).apply {
            text = "KORUMAYI BASLAT"; setTextColor(Color.WHITE); setTypeface(null, Typeface.BOLD); background = btn("#0284C7")
            setOnClickListener {
                if (!korumaAktif) {
                    val i = VpnService.prepare(this@MainActivity)
                    if (i != null) startActivityForResult(i, 0) else onActivityResult(0, RESULT_OK, null)
                    korumaAktif = true; text = "KORUMAYI DURDUR"; background = btn("#DC2626"); stTxt.text = "TAM KORUMA AKTIF"; stTxt.setTextColor(Color.parseColor("#4ADE80"))
                } else {
                    stopService(Intent(this@MainActivity, KalkanVpnService::class.java))
                    korumaAktif = false; text = "KORUMAYI BASLAT"; background = btn("#0284C7"); stTxt.text = "Koruma Durduruldu"; stTxt.setTextColor(Color.parseColor("#F87171"))
                }
            }
        }
        hCard.addView(title); hCard.addView(stTxt); hCard.addView(vpnBtn)

        val sCard = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(36, 36, 36, 36); background = kart("#1E293B", "#334155"); layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 32, 0, 0) } }
        val sTitle = TextView(this).apply { text = "Akilli Link Kontrolu"; textSize = 17f; setTypeface(null, Typeface.BOLD); setTextColor(Color.WHITE); setPadding(0, 0, 0, 16) }
        val uIn = EditText(this).apply { hint = "Kontrol edilecek adresi yazin..."; setTextColor(Color.WHITE); setHintTextColor(Color.GRAY); setPadding(28, 24, 28, 24); background = kart("#0F172A", "#334155") }
        val rTxt = TextView(this).apply { textSize = 14f; setPadding(0, 20, 0, 0); setTextColor(Color.WHITE) }
        val sBtn = Button(this).apply {
            text = "BAGLANTIYI ANALIZ ET"; setTextColor(Color.WHITE); background = btn("#334155"); layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 20, 0, 0) }
            setOnClickListener {
                val u = uIn.text.toString().lowercase().trim().removePrefix("https://").removePrefix("http://").removePrefix("www.")
                val k = prefs.getStringSet("kara", emptySet()) ?: emptySet(); val b = prefs.getStringSet("beyaz", emptySet()) ?: emptySet()
                when {
                    u.isEmpty() -> rTxt.text = "Lutfen bir adres girin."
                    b.any { u.contains(it) } -> { rTxt.text = "IZINLI LISTE: Guvenilir site."; rTxt.setTextColor(Color.parseColor("#4ADE80")) }
                    k.any { u.contains(it) } -> { rTxt.text = "KARA LISTE: Engellenmis site!"; rTxt.setTextColor(Color.parseColor("#F87171")) }
                    listOf(".xyz", ".top", ".online", "odeme", "iade", "ceza", "ptt-", "edevlet-").any { u.contains(it) } -> { rTxt.text = "TEHLIKELI SITE: Oltalama suphesi!"; rTxt.setTextColor(Color.parseColor("#F87171")) }
                    else -> { rTxt.text = "GUVENLI GORUNUYOR"; rTxt.setTextColor(Color.parseColor("#4ADE80")) }
                }
            }
        }
        sCard.addView(sTitle); sCard.addView(uIn); sCard.addView(sBtn); sCard.addView(rTxt)

        val lCard = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(36, 36, 36, 36); background = kart("#1E293B", "#334155"); layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 32, 0, 0) } }
        val lTitle = TextView(this).apply { text = "Ozel Kara ve Izinli Liste"; textSize = 17f; setTypeface(null, Typeface.BOLD); setTextColor(Color.WHITE); setPadding(0, 0, 0, 16) }
        val dIn = EditText(this).apply { hint = "Site adi (orn: ornek.com)"; setTextColor(Color.WHITE); setHintTextColor(Color.GRAY); setPadding(28, 24, 28, 24); background = kart("#0F172A", "#334155") }
        val lDisp = TextView(this).apply { textSize = 13f; setTextColor(Color.parseColor("#CBD5E1")); setPadding(0, 20, 0, 0) }
        fun yenile() {
            val k = prefs.getStringSet("kara", emptySet())?.joinToString(", ") ?: ""; val b = prefs.getStringSet("beyaz", emptySet())?.joinToString(", ") ?: ""
            lDisp.text = "Engellenenler: ${k.ifEmpty { "Yok" }}\nIzin Verilenler: ${b.ifEmpty { "Yok" }}"
        }
        yenile()
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 20, 0, 0) } }
        val bBtn = Button(this).apply {
            text = "Engelle"; setTextColor(Color.WHITE); background = btn("#DC2626"); layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(0, 0, 10, 0) }
            setOnClickListener {
                val d = dIn.text.toString().lowercase().trim()
                if (d.isNotEmpty()) {
                    prefs.edit().putStringSet("kara", prefs.getStringSet("kara", emptySet())!!.toMutableSet().apply { add(d) }).putStringSet("beyaz", prefs.getStringSet("beyaz", emptySet())!!.toMutableSet().apply { remove(d) }).apply()
                    dIn.setText(""); yenile()
                }
            }
        }
        val aBtn = Button(this).apply {
            text = "Izin Ver"; setTextColor(Color.WHITE); background = btn("#16A34A"); layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(10, 0, 0, 0) }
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
