package com.astra.app.data.remote

import com.astra.app.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage
import io.ktor.client.engine.okhttp.OkHttp

/**
 * Singleton holder for ASTRA's SupabaseClient with Auth, Postgrest, Realtime (WebSockets via OkHttp),
 * and Storage plugins.
 */
object SupabaseManager {

    const val WORKOUT_PHOTOS_BUCKET = "workout-photos"

    @Volatile
    private var cachedClient: SupabaseClient? = null

    fun hasValidConfig(): Boolean {
        val url = BuildConfig.SUPABASE_URL.trim()
        val key = BuildConfig.SUPABASE_ANON_KEY.trim()
        return url.startsWith("https://", ignoreCase = true) && key.isNotBlank()
    }

    fun hasGoogleWebClientId(): Boolean = BuildConfig.GOOGLE_WEB_CLIENT_ID.trim().isNotBlank()

    fun clientOrNull(): SupabaseClient? {
        if (!hasValidConfig()) return null
        return cachedClient ?: synchronized(this) {
            cachedClient ?: createSupabaseClient(
                supabaseUrl = BuildConfig.SUPABASE_URL.trim(),
                supabaseKey = BuildConfig.SUPABASE_ANON_KEY.trim()
            ) {
                httpEngine = OkHttp.create()
                install(Auth)
                install(Postgrest)
                install(Realtime)
                install(Storage)
            }.also { cachedClient = it }
        }
    }

    val client: SupabaseClient
        get() = clientOrNull()
            ?: error("Supabase configuration missing. Check SUPABASE_URL and SUPABASE_ANON_KEY in local.properties.")
}
