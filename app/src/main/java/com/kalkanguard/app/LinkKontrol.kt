package com.kalkanguard.app
import android.content.Context

object LinkKontrol {
    fun analizEt(ctx: Context, hamUrl: String): Pair<Boolean, String> {
        val prefs = ctx.getSharedPreferences("KalkanPrefs", Context.MODE_PRIVATE)
        val u = hamUrl.lowercase().trim().removePrefix("https://").removePrefix("http://").removePrefix("www.").split("/")[0]
        if (u.isEmpty()) return Pair(false, "Bos adres")
        prefs.edit().putInt("tarama", prefs.getInt("tarama", 0) + 1).apply()

        val kara = prefs.getStringSet("kara", emptySet()) ?: emptySet()
        val beyaz = prefs.getStringSet("beyaz", emptySet()) ?: emptySet()
        if (beyaz.any { u == it || u.endsWith(".$it") }) return Pair(false, "IZINLI LISTE: Guvenilir site.")

        val kurumlar = mapOf("edevlet" to "turkiye.gov.tr", "ptt" to "ptt.gov.tr", "hgs" to "ptt.gov.tr", "ziraat" to "ziraatbank.com.tr", "garanti" to "garantibbva.com.tr", "isbank" to "isbank.com.tr", "akbank" to "akbank.com", "yapikredi" to "yapikredi.com.tr")
        val sahte = kurumlar.entries.firstOrNull { u.contains(it.key) && u != it.value && !u.endsWith(".${it.value}") }
        val riskli = listOf(".xyz", ".top", ".online", ".club", ".info", ".icu", ".vip", "odeme", "iade", "ceza", "icra", "vergi").any { u.contains(it) }

        return if (kara.any { u == it || u.endsWith(".$it") } || sahte != null || riskli) {
            prefs.edit().putInt("engel", prefs.getInt("engel", 0) + 1).apply()
            val sebep = when {
                kara.any { u.contains(it) } -> "Ozel Kara Listenizde engelli!"
                sahte != null -> "Sahte ${sahte.key.uppercase()} oltalama sitesi!"
                else -> "Yuksek oltalama/dolandiricilik riski!"
            }
            Pair(true, "TEHLIKELI LINK ENGELLENDI: $sebep")
        } else {
            Pair(false, "GUVENLI GORUNUYOR: Risk tespit edilmedi.")
        }
    }
}
