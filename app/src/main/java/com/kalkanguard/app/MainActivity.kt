package com.kalkanguard.app
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import android.graphics.Color

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(48, 80, 48, 48); setBackgroundColor(Color.parseColor("#0F172A"))
        }
        val title = TextView(this).apply {
            text = "🛡️ KalkanGuard Pro"; textSize = 26f; setTextColor(Color.parseColor("#38BDF8"))
        }
        val status = TextView(this).apply {
            text = "Durum: Korumayı başlatmak için butona dokunun"; textSize = 15f; setTextColor(Color.LTGRAY); setPadding(0, 20, 0, 40)
        }
        val input = EditText(this).apply {
            hint = "Kontrol edilecek linki yazın..."; setTextColor(Color.WHITE); setHintTextColor(Color.GRAY)
        }
        val resText = TextView(this).apply {
            textSize = 16f; setPadding(0, 24, 0, 24); setTextColor(Color.WHITE)
        }
        val checkBtn = Button(this).apply {
            text = "🔍 Bağlantıyı Analiz Et"
            setOnClickListener {
                val u = input.text.toString().lowercase()
                val risk = listOf(".xyz", ".top", ".online", "odeme", "iade", "ceza", "ptt-", "edevlet-").any { u.contains(it) }
                if (risk) { resText.text = "🛑 TEHLİKELİ SİTE! Oltalama ve sahte kurum şüphesi."; resText.setTextColor(Color.parseColor("#EF4444")) }
                else { resText.text = "✅ GÜVENLİ GÖRÜNÜYOR"; resText.setTextColor(Color.parseColor("#22C55E")) }
            }
        }
        val vpnBtn = Button(this).apply {
            text = "🛡️ Tam Telefon Korumasını Başlat"
            setOnClickListener {
                val intent = VpnService.prepare(this@MainActivity)
                if (intent != null) startActivityForResult(intent, 0) else onActivityResult(0, RESULT_OK, null)
            }
        }
        layout.addView(title); layout.addView(status); layout.addView(vpnBtn); layout.addView(input); layout.addView(checkBtn); layout.addView(resText)
        setContentView(layout)
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK) startService(Intent(this, KalkanVpnService::class.java))
    }
}
