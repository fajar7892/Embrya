package com.example.embrya.data

import com.example.embrya.BuildConfig
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

internal class CloudFailure(val status: Int, message: String) : Exception(message)

internal interface CloudApi {
    fun call(path: String, input: JSONObject = JSONObject(), token: String? = null): String
}

internal class SupabaseApi : CloudApi {
    override fun call(path: String, input: JSONObject, token: String?): String {
        val url = BuildConfig.SUPABASE_URL.trimEnd('/')
        val key = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        require(url.startsWith("https://") && key.startsWith("sb_publishable_"))
        val conn = URL("$url/$path").openConnection() as HttpURLConnection
        try {
            conn.instanceFollowRedirects = false
            conn.requestMethod = "POST"
            conn.connectTimeout = 8000
            conn.readTimeout = 20000
            conn.doOutput = true
            conn.setRequestProperty("apikey", key)
            conn.setRequestProperty("Content-Type", "application/json")
            if (token != null) conn.setRequestProperty("Authorization", "Bearer $token")
            conn.outputStream.use { it.write(input.toString().toByteArray()) }
            val status = conn.responseCode
            if (status !in 200..299) {
                val error = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw CloudFailure(status, when {
                    "email_address_invalid" in error -> "Gunakan alamat email aktif yang dapat menerima tautan konfirmasi."
                    "email_address_not_authorized" in error -> "Layanan email Embrya belum dapat mengirim konfirmasi ke alamat ini. Hubungi pengelola aplikasi."
                    "over_email_send_rate_limit" in error -> "Batas pengiriman email tercapai. Periksa kotak masuk dan spam sebelum mencoba lagi nanti."
                    "user_already_exists" in error || "email_exists" in error -> "Email sudah terdaftar. Silakan masuk."
                    "weak_password" in error -> "Gunakan sandi yang lebih kuat dengan huruf besar, huruf kecil, angka, dan simbol."
                    "signup_disabled" in error -> "Pendaftaran sedang dinonaktifkan oleh pengelola."
                    path.endsWith("signup") && "sending confirmation" in error -> "Email konfirmasi gagal dikirim. Hubungi pengelola Embrya."
                    path.endsWith("signup") && status >= 500 && input.optJSONObject("data")?.optJSONObject("embrya")?.optString("role") == "PAKAR" ->
                        "Profil Pakar belum tersimpan. Pastikan kode undangan masih berlaku dan belum digunakan."
                    status == 409 -> "Perubahan bersamaan. Catatan lokal dipertahankan."
                    status == 429 -> "Terlalu banyak permintaan. Coba lagi nanti."
                    status == 404 -> "Layanan data Embrya belum tersedia."
                    "email_not_confirmed" in error -> "Konfirmasi email Anda sebelum masuk."
                    path.endsWith("signup") -> "Pendaftaran gagal. Hubungi pengelola Embrya jika masalah berlanjut (kode $status)."
                    path.startsWith("auth/") -> "Email atau kata sandi salah, atau sesi berakhir."
                    else -> "Data belum tersinkron. Coba lagi nanti."
                })
            }
            return conn.inputStream.bufferedReader().use { it.readText() }
        } finally { conn.disconnect() }
    }
}

internal class CloudSession(private val api: CloudApi, result: JSONObject) {
    private var access = result.getString("access_token")
    private var refresh = result.getString("refresh_token")
    val uid = java.util.UUID.fromString(result.getJSONObject("user").getString("id"))
    fun rpc(name: String, args: JSONObject = JSONObject()): String {
        val path = "rest/v1/rpc/embrya_$name"
        return try {
            api.call(path, args, access)
        } catch (error: CloudFailure) {
            if (error.status != 401) throw error
            val next = JSONObject(api.call("auth/v1/token?grant_type=refresh_token",
                JSONObject().put("refresh_token", refresh)))
            access = next.getString("access_token")
            refresh = next.getString("refresh_token")
            api.call(path, args, access)
        }
    }
    fun signOut() { api.call("auth/v1/logout?scope=local", JSONObject(), access) }
}
