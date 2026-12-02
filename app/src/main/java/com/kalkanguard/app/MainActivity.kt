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
    private var quizIndex = 0
    private val sorular = listOf(
        Triple("Hangisi resmi e-Devlet adresidir?", "turkiye.gov.tr", "edevlet-iade-sorgu.xyz"),
        Triple("Hangisi guvenli PTT kargo adresidir?", "ptt.gov.tr", "ptt-kargo-odeme.online"),
        Triple("Hangisi sahte banka oltalama linkidir?", "ziraat-bakiye-iade.top", "ziraatbank.com.tr")
    )
    private fun kart(r: String, k: String) = GradientDrawable().apply { setColor(Color.parseColor(r)); cornerRadius = 32f; setStroke(3, Color.parseColor(k)) }
    private fun btn(r: String) = GradientDrawable().apply { setColor(Color.parseColor(r)); cornerRadius = 24f }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("KalkanPrefs", Context.MODE_PRIVATE)
        val scroll = ScrollView(this).apply { setBackgroundColor(Color.parseColor("#0B1120")) }
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(44, 64, 44, 64) }

        val hCard = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 40, 40, 40); background = kart("#1E293B", "#334155"); gravity = Gravity.CENTER }
        val title = TextView(this).apply { text = "KalkanGuard Pro v2"; textSize = 24f; setTypeface(null, Typeface.BOLD); setTextColor(Color.parseColor("#38BDF8")); gravity = Gravity.CENTER }
        val stTxt = TextView(this).apply { text = "Koruma Hazir"; textSize = 14f; setTextColor(Color.parseColor("#94A3B8")); setPadding(0, 10, 0, 16); gravity = Gravity.CENTER }
        val statTxt = TextView(this).apply { textSize = 13f; setTextColor(Color.parseColor("#CBD5E1")); setPadding(0, 0, 0, 20); gravity = Gravity.CENTER }
        fun sayacYenile() { statTxt.text = "Tarama: ${prefs.getInt("tarama", 0)}  |  Tespit Edilen Tehdit: ${prefs.getInt("engel", 0)}" }
        sayacYenile()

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
        hCard.addView(title); hCard.addView(stTxt); hCard.addView(statTxt); hCard.addView(vpnBtn)
        val sCard = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(36, 36, 36, 36); background = kart("#1E293B", "#334155"); layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 32, 0, 0) } }
        val sTitle = TextView(this).apply { text = "Gelismis Sahte Kurum & Link Analizi"; textSize = 17f; setTypeface(null, Typeface.BOLD); setTextColor(Color.WHITE); setPadding(0, 0, 0, 16) }
        val uIn = EditText(this).apply { hint = "Kontrol edilecek adresi yazin..."; setTextColor(Color.WHITE); setHintTextColor(Color.GRAY); setPadding(28, 24, 28, 24); background = kart("#0F172A", "#334155") }
        val rTxt = TextView(this).apply { textSize = 14f; setPadding(0, 20, 0, 0); setTextColor(Color.WHITE) }
        val sBtn = Button(this).apply {
            text = "BAGLANTIYI ANALIZ ET"; setTextColor(Color.WHITE); background = btn("#334155"); layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 20, 0, 0) }
            setOnClickListener {
                val u = uIn.text.toString().lowercase().trim().removePrefix("https://").removePrefix("http://").removePrefix("www.")
                if (u.isEmpty()) { rTxt.text = "Lutfen bir adres girin."; return@setOnClickListener }
                prefs.edit().putInt("tarama", prefs.getInt("tarama", 0) + 1).apply()
                val k = prefs.getStringSet("kara", emptySet()) ?: emptySet(); val b = prefs.getStringSet("beyaz", emptySet()) ?: emptySet()
                val kurumlar = mapOf("edevlet" to "turkiye.gov.tr", "ptt" to "ptt.gov.tr", "hgs" to "ptt.gov.tr", "ziraat" to "ziraatbank.com.tr", "garanti" to "garantibbva.com.tr", "isbank" to "isbank.com.tr", "akbank" to "akbank.com")
                val sahte = kurumlar.entries.firstOrNull { u.contains(it.key) && !u.endsWith(it.value) }
                val riskli = listOf(".xyz", ".top", ".online", ".club", ".info", "odeme", "iade", "ceza", "icra", "vergi").any { u.contains(it) }
                when {
                    b.any { u.contains(it) } -> { rTxt.text = "IZINLI LISTE: Guvenilir site."; rTxt.setTextColor(Color.parseColor("#4ADE80")) }
                    k.any { u.contains(it) } || sahte != null || riskli -> {
                        prefs.edit().putInt("engel", prefs.getInt("engel", 0) + 1).apply()
                        rTxt.text = "TEHLIKELI SITE: ${if (sahte != null) "Sahte ${sahte.key.uppercase()} taklidi!" else "Yuksek oltalama riski!"}"
                        rTxt.setTextColor(Color.parseColor("#F87171"))
                    }
                    else -> { rTxt.text = "GUVENLI GORUNUYOR"; rTxt.setTextColor(Color.parseColor("#4ADE80")) }
                }
                sayacYenile()
            }
        }
        sCard.addView(sTitle); sCard.addView(uIn); sCard.addView(sBtn); sCard.addView(rTxt)

        val lCard = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(36, 36, 36, 36); background = kart("#1E293B", "#334155"); layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 32, 0, 0) } }
        val lTitle = TextView(this).apply { text = "Ozel Kara ve Izinli Liste"; textSize = 17f; setTypeface(null, Typeface.BOLD); setTextColor(Color.WHITE); setPadding(0, 0, 0, 16) }
        val dIn = EditText(this).apply { hint = "Site adi (orn: ornek.com)"; setTextColor(Color.WHITE); setHintTextColor(Color.GRAY); setPadding(28, 24, 28, 24); background = kart("#0F172A", "#334155") }
        val itemsContainer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, 20, 0, 0) }
        fun yenile() {
            itemsContainer.removeAllViews()
            val kara = prefs.getStringSet("kara", emptySet()) ?: emptySet(); val beyaz = prefs.getStringSet("beyaz", emptySet()) ?: emptySet()
            if (kara.isEmpty() && beyaz.isEmpty()) { itemsContainer.addView(TextView(this).apply { text = "Henuz kayitli site yok."; textSize = 13f; setTextColor(Color.GRAY) }); return }
            fun satir(site: String, tur: String) {
                val s = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(24, 14, 24, 14); background = kart("#0F172A", "#334155"); layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 10, 0, 0) } }
                val e = TextView(this).apply { text = if (tur == "kara") "[ENGEL] $site" else "[IZIN] $site"; setTextColor(if (tur == "kara") Color.parseColor("#F87171") else Color.parseColor("#4ADE80")); textSize = 14f; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
                val x = Button(this).apply { text = "X"; setTextColor(Color.WHITE); background = btn("#475569"); setOnClickListener { prefs.edit().putStringSet(tur, prefs.getStringSet(tur, emptySet())!!.toMutableSet().apply { remove(site) }).apply(); yenile() } }
                s.addView(e); s.addView(x); itemsContainer.addView(s)
            }
            kara.forEach { satir(it, "kara") }; beyaz.forEach { satir(it, "beyaz") }
        }
        yenile()
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 20, 0, 0) } }
        val bBtn = Button(this).apply { text = "Engelle"; setTextColor(Color.WHITE); background = btn("#DC2626"); layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(0, 0, 10, 0) }; setOnClickListener { val d = dIn.text.toString().lowercase().trim(); if (d.isNotEmpty()) { prefs.edit().putStringSet("kara", prefs.getStringSet("kara", emptySet())!!.toMutableSet().apply { add(d) }).putStringSet("beyaz", prefs.getStringSet("beyaz", emptySet())!!.toMutableSet().apply { remove(d) }).apply(); dIn.setText(""); yenile() } } }
        val aBtn = Button(this).apply { text = "Izin Ver"; setTextColor(Color.WHITE); background = btn("#16A34A"); layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(10, 0, 0, 0) }; setOnClickListener { val d = dIn.text.toString().lowercase().trim(); if (d.isNotEmpty()) { prefs.edit().putStringSet("beyaz", prefs.getStringSet("beyaz", emptySet())!!.toMutableSet().apply { add(d) }).putStringSet("kara", prefs.getStringSet("kara", emptySet())!!.toMutableSet().apply { remove(d) }).apply(); dIn.setText(""); yenile() } } }
        row.addView(bBtn); row.addView(aBtn); lCard.addView(lTitle); lCard.addView(dIn); lCard.addView(row); lCard.addView(itemsContainer)

        val qCard = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(36, 36, 36, 36); background = kart("#1E293B", "#334155"); layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 32, 0, 0) } }
        val qTitle = TextView(this).apply { text = "Oltalama Farkindalik Testi"; textSize = 17f; setTypeface(null, Typeface.BOLD); setTextColor(Color.parseColor("#38BDF8")); setPadding(0, 0, 0, 12) }
        val qSoru = TextView(this).apply { textSize = 14f; setTextColor(Color.WHITE); setPadding(0, 0, 0, 16) }
        val qSonuc = TextView(this).apply { textSize = 13f; setPadding(0, 14, 0, 0) }
        val opt1 = Button(this).apply { setTextColor(Color.WHITE); background = btn("#334155"); layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 0, 0, 12) } }
        val opt2 = Button(this).apply { setTextColor(Color.WHITE); background = btn("#334155") }
        fun soruYukle() {
            val s = sorular[quizIndex % sorular.size]; qSoru.text = s.first; opt1.text = s.second; opt2.text = s.third
            opt1.setOnClickListener { val d = (quizIndex % 3) != 2; qSonuc.text = if (d) "Dogru! Resmi uzantiyi taniyorsunuz." else "Yanlis! Sahte oltalama adresi."; qSonuc.setTextColor(Color.parseColor(if (d) "#4ADE80" else "#F87171")); quizIndex++; soruYukle() }
            opt2.setOnClickListener { val d = (quizIndex % 3) == 2; qSonuc.text = if (d) "Dogru! Sahte linki yakaladiniz." else "Dikkat! Resmi kurumlar .xyz/.online kullanmaz."; qSonuc.setTextColor(Color.parseColor(if (d) "#4ADE80" else "#F87171")); quizIndex++; soruYukle() }
        }
        soruYukle(); qCard.addView(qTitle); qCard.addView(qSoru); qCard.addView(opt1); qCard.addView(opt2); qCard.addView(qSonuc)

        
        // Dis uygulamadan (WhatsApp/SMS) tiklanan linki yakala
        val gelenUrl = intent?.dataString
        if (!gelenUrl.isNullOrEmpty()) {
            val (tehlikeli, mesaj) = LinkKontrol.analizEt(this, gelenUrl)
            sayacYenile()
            if (tehlikeli) {
                stTxt.text = "DURDURULDU! $gelenUrl\n$mesaj"
                stTxt.setTextColor(Color.parseColor("#EF4444"))
                hCard.background = kart("#450A0A", "#EF4444")
            } else {
                val hedef = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(gelenUrl))
                val paketler = packageManager.queryIntentActivities(hedef, 0).map { it.activityInfo.packageName }.filter { it != packageName }
                if (paketler.isNotEmpty()) {
                    hedef.setPackage(paketler.first())
                    startActivity(hedef)
                    finish()
                    return
                }
            }
        }

        root.addView(hCard); root.addView(sCard); root.addView(lCard); root.addView(qCard); scroll.addView(root); setContentView(scroll)
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) { super.onActivityResult(requestCode, resultCode, data); if (resultCode == RESULT_OK) startService(Intent(this, KalkanVpnService::class.java)) }
}
