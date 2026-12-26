package com.example.data.supabase

import android.content.Context
import android.content.SharedPreferences

object SupabaseConfig {

    private const val PREFS_NAME = "supabase_config_prefs"
    private const val KEY_URL = "supabase_project_url"
    private const val KEY_ANON_KEY = "supabase_anon_key"

    // Default Supabase project configuration provided by user
    const val DEFAULT_SUPABASE_URL = "https://clwelbnwpxkxjngpfuaa.supabase.co"
    const val DEFAULT_ANON_KEY = "sb_publishable_sSGkdcOEn_ciYV6A54L2kQ_fPQ87Yvn"

    fun getSupabaseUrl(context: Context): String {
        // Ignore any saved custom/placeholder config: always use the real
        // default project (same as iOS). A stale custom URL in prefs made
        // Android load an empty project while iPhone showed all data.
        clearStaleCustomConfig(context)
        return DEFAULT_SUPABASE_URL
    }

    private fun clearStaleCustomConfig(context: Context) {
        try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val u = prefs.getString(KEY_URL, null)?.trim().orEmpty()
            val k = prefs.getString(KEY_ANON_KEY, null)?.trim().orEmpty()
            if ((u.isNotEmpty() && cleanUrl(u) != DEFAULT_SUPABASE_URL) ||
                (k.isNotEmpty() && k != DEFAULT_ANON_KEY)) {
                prefs.edit().remove(KEY_URL).remove(KEY_ANON_KEY).apply()
            }
        } catch (_: Exception) {}
    }

    @Suppress("unused")
    private fun legacyGetSupabaseUrl(context: Context): String {

        // Check if injected via BuildConfig
        try {
            val buildConfigClass = Class.forName("com.example.BuildConfig")
            val field = buildConfigClass.getField("SUPABASE_URL")
            val buildUrl = field.get(null) as? String
            if (!buildUrl.isNullOrEmpty()) return cleanUrl(buildUrl)
        } catch (_: Exception) {}

        return DEFAULT_SUPABASE_URL
    }

    fun getAnonKey(context: Context): String {
        clearStaleCustomConfig(context)
        return DEFAULT_ANON_KEY
    }

    @Suppress("unused")
    private fun legacyGetAnonKey(context: Context): String {

        try {
            val buildConfigClass = Class.forName("com.example.BuildConfig")
            val field = buildConfigClass.getField("SUPABASE_ANON_KEY")
            val buildKey = field.get(null) as? String
            if (!buildKey.isNullOrEmpty()) return buildKey
        } catch (_: Exception) {}

        return DEFAULT_ANON_KEY
    }

    fun saveConfig(context: Context, url: String, anonKey: String) {
        // Custom config disabled: keep default project so data never splits.
        clearStaleCustomConfig(context)
    }

    fun isConfigured(context: Context): Boolean {
        val url = getSupabaseUrl(context)
        val key = getAnonKey(context)
        return url.isNotBlank() && key.isNotBlank()
    }

    private fun cleanUrl(raw: String): String {
        var clean = raw.trim()
        if (clean.endsWith("/")) clean = clean.substring(0, clean.length - 1)
        if (!clean.startsWith("http://") && !clean.startsWith("https://")) {
            clean = "https://$clean"
        }
        return clean
    }

    /**
     * Complete PostgreSQL Schema script that users can run in Supabase SQL Editor
     * to set up all tables and RLS policies in one click.
     */
    val SQL_SCHEMA_SCRIPT = """
        -- ============================================================
        -- Supabase Setup Script for MrAarif Store Learning & App Platform
        -- ============================================================

        -- 1. COURSES TABLE
        CREATE TABLE IF NOT EXISTS public.courses (
            id TEXT PRIMARY KEY,
            title TEXT NOT NULL,
            category_id TEXT,
            category_name TEXT,
            description TEXT,
            price NUMERIC DEFAULT 0,
            original_price NUMERIC DEFAULT 0,
            discount_percent INTEGER DEFAULT 0,
            banner_url TEXT,
            video_url TEXT,
            notes_url TEXT,
            qr_url TEXT,
            upi_id TEXT,
            episodes JSONB DEFAULT '[]'::jsonb,
            views_count BIGINT DEFAULT 0,
            coupon20 TEXT DEFAULT '',
            coupon50 TEXT DEFAULT '',
            coupon100 TEXT DEFAULT '',
            coupon20_qr TEXT DEFAULT '',
            coupon50_qr TEXT DEFAULT '',
            coupon100_qr TEXT DEFAULT '',
            is_coming_soon BOOLEAN DEFAULT false,
            created_at TIMESTAMPTZ DEFAULT NOW(),
            updated_at TIMESTAMPTZ DEFAULT NOW()
        );

        -- 2. STORE APPS TABLE
        CREATE TABLE IF NOT EXISTS public.store_apps (
            id TEXT PRIMARY KEY,
            title TEXT NOT NULL,
            category TEXT DEFAULT 'Tools',
            logo TEXT,
            screenshots JSONB DEFAULT '[]'::jsonb,
            description TEXT,
            is_free BOOLEAN DEFAULT true,
            price NUMERIC DEFAULT 0,
            original_price NUMERIC DEFAULT 0,
            discount_percent INTEGER DEFAULT 0,
            qr_code_url TEXT,
            download_url TEXT,
            rating TEXT DEFAULT '4.9',
            downloads_count TEXT DEFAULT '10K+',
            timestamp BIGINT,
            upi_id TEXT,
            size TEXT DEFAULT '25 MB',
            opens_count BIGINT DEFAULT 0,
            coupon20 TEXT DEFAULT '',
            coupon50 TEXT DEFAULT '',
            coupon100 TEXT DEFAULT '',
            coupon20_qr TEXT DEFAULT '',
            coupon50_qr TEXT DEFAULT '',
            coupon100_qr TEXT DEFAULT '',
            version TEXT DEFAULT '1.0.0',
            is_software BOOLEAN DEFAULT false,
            updated_at TIMESTAMPTZ DEFAULT NOW()
        );

        -- 3. CATEGORIES TABLE
        CREATE TABLE IF NOT EXISTS public.categories (
            id TEXT PRIMARY KEY,
            name TEXT NOT NULL,
            type TEXT DEFAULT 'COURSE'
        );

        -- 4. PROMOTIONS TABLE
        CREATE TABLE IF NOT EXISTS public.promotions (
            id TEXT PRIMARY KEY,
            img TEXT NOT NULL,
            link TEXT DEFAULT ''
        );

        -- 5. NOTIFICATIONS TABLE
        CREATE TABLE IF NOT EXISTS public.notifications (
            id TEXT PRIMARY KEY,
            target_type TEXT DEFAULT 'ALL',
            target_email TEXT DEFAULT '',
            target_user_id TEXT DEFAULT '',
            message TEXT NOT NULL,
            link TEXT DEFAULT '',
            timestamp BIGINT,
            icon TEXT DEFAULT 'fa-bell',
            created_at TIMESTAMPTZ DEFAULT NOW()
        );

        -- 6. PAYMENTS TABLE
        CREATE TABLE IF NOT EXISTS public.payments (
            id TEXT PRIMARY KEY,
            user_id TEXT NOT NULL,
            user_email TEXT NOT NULL,
            course_id TEXT NOT NULL,
            course_title TEXT NOT NULL,
            amount NUMERIC DEFAULT 0,
            screenshot TEXT,
            transaction_id TEXT,
            status TEXT DEFAULT 'PENDING',
            timestamp BIGINT,
            user_upi_id TEXT DEFAULT '',
            created_at TIMESTAMPTZ DEFAULT NOW()
        );

        -- 7. SUPPORT CHATS TABLE
        CREATE TABLE IF NOT EXISTS public.support_chats (
            id TEXT PRIMARY KEY,
            sender_uid TEXT NOT NULL,
            sender_name TEXT,
            sender_email TEXT,
            recipient_uid TEXT,
            message TEXT NOT NULL,
            is_from_admin BOOLEAN DEFAULT false,
            is_user_premium BOOLEAN DEFAULT false,
            timestamp BIGINT
        );

        -- 8. USER OWNED COURSES TABLE
        CREATE TABLE IF NOT EXISTS public.user_courses (
            user_id TEXT NOT NULL,
            course_id TEXT NOT NULL,
            unlocked_at TIMESTAMPTZ DEFAULT NOW(),
            PRIMARY KEY (user_id, course_id)
        );

        -- 9. APP SETTINGS & ADMIN SETTINGS
        CREATE TABLE IF NOT EXISTS public.app_settings (
            id TEXT PRIMARY KEY DEFAULT 'global',
            data JSONB NOT NULL,
            updated_at TIMESTAMPTZ DEFAULT NOW()
        );

        CREATE TABLE IF NOT EXISTS public.admin_settings (
            id TEXT PRIMARY KEY DEFAULT 'global',
            upi TEXT DEFAULT '',
            qr TEXT DEFAULT '',
            updated_at TIMESTAMPTZ DEFAULT NOW()
        );

        -- 10. HIGHLIGHTS & LIVE SESSIONS
        CREATE TABLE IF NOT EXISTS public.highlights (
            id TEXT PRIMARY KEY,
            title TEXT NOT NULL,
            media_url TEXT,
            thumbnail_url TEXT,
            is_video BOOLEAN DEFAULT false,
            views_count BIGINT DEFAULT 0,
            likes_count BIGINT DEFAULT 0,
            timestamp BIGINT
        );

        CREATE TABLE IF NOT EXISTS public.live_session (
            id TEXT PRIMARY KEY DEFAULT 'global',
            description TEXT,
            link TEXT,
            price NUMERIC DEFAULT 0,
            status TEXT DEFAULT 'OFF'
        );

        CREATE TABLE IF NOT EXISTS public.prompt_posts (
            id TEXT PRIMARY KEY,
            title TEXT NOT NULL,
            created_at BIGINT,
            updated_at BIGINT,
            blocks JSONB DEFAULT '[]'::jsonb
        );

        CREATE TABLE IF NOT EXISTS public.admin_emails (
            email TEXT PRIMARY KEY,
            added_at BIGINT,
            is_primary BOOLEAN DEFAULT false
        );

        -- UNIVERSAL KV / DOCUMENT SYNC TABLE (Provides instant fallback compatibility)
        CREATE TABLE IF NOT EXISTS public.app_sync_data (
            key TEXT PRIMARY KEY,
            value JSONB NOT NULL,
            updated_at TIMESTAMPTZ DEFAULT NOW()
        );

        -- Enable RLS and create public access policies
        ALTER TABLE public.courses ENABLE ROW LEVEL SECURITY;
        ALTER TABLE public.store_apps ENABLE ROW LEVEL SECURITY;
        ALTER TABLE public.categories ENABLE ROW LEVEL SECURITY;
        ALTER TABLE public.promotions ENABLE ROW LEVEL SECURITY;
        ALTER TABLE public.notifications ENABLE ROW LEVEL SECURITY;
        ALTER TABLE public.payments ENABLE ROW LEVEL SECURITY;
        ALTER TABLE public.support_chats ENABLE ROW LEVEL SECURITY;
        ALTER TABLE public.user_courses ENABLE ROW LEVEL SECURITY;
        ALTER TABLE public.app_settings ENABLE ROW LEVEL SECURITY;
        ALTER TABLE public.admin_settings ENABLE ROW LEVEL SECURITY;
        ALTER TABLE public.highlights ENABLE ROW LEVEL SECURITY;
        ALTER TABLE public.live_session ENABLE ROW LEVEL SECURITY;
        ALTER TABLE public.prompt_posts ENABLE ROW LEVEL SECURITY;
        ALTER TABLE public.admin_emails ENABLE ROW LEVEL SECURITY;
        ALTER TABLE public.app_sync_data ENABLE ROW LEVEL SECURITY;

        CREATE POLICY "Allow public all access on courses" ON public.courses FOR ALL USING (true) WITH CHECK (true);
        CREATE POLICY "Allow public all access on store_apps" ON public.store_apps FOR ALL USING (true) WITH CHECK (true);
        CREATE POLICY "Allow public all access on categories" ON public.categories FOR ALL USING (true) WITH CHECK (true);
        CREATE POLICY "Allow public all access on promotions" ON public.promotions FOR ALL USING (true) WITH CHECK (true);
        CREATE POLICY "Allow public all access on notifications" ON public.notifications FOR ALL USING (true) WITH CHECK (true);
        CREATE POLICY "Allow public all access on payments" ON public.payments FOR ALL USING (true) WITH CHECK (true);
        CREATE POLICY "Allow public all access on support_chats" ON public.support_chats FOR ALL USING (true) WITH CHECK (true);
        CREATE POLICY "Allow public all access on user_courses" ON public.user_courses FOR ALL USING (true) WITH CHECK (true);
        CREATE POLICY "Allow public all access on app_settings" ON public.app_settings FOR ALL USING (true) WITH CHECK (true);
        CREATE POLICY "Allow public all access on admin_settings" ON public.admin_settings FOR ALL USING (true) WITH CHECK (true);
        CREATE POLICY "Allow public all access on highlights" ON public.highlights FOR ALL USING (true) WITH CHECK (true);
        CREATE POLICY "Allow public all access on live_session" ON public.live_session FOR ALL USING (true) WITH CHECK (true);
        CREATE POLICY "Allow public all access on prompt_posts" ON public.prompt_posts FOR ALL USING (true) WITH CHECK (true);
        CREATE POLICY "Allow public all access on admin_emails" ON public.admin_emails FOR ALL USING (true) WITH CHECK (true);
        CREATE POLICY "Allow public all access on app_sync_data" ON public.app_sync_data FOR ALL USING (true) WITH CHECK (true);
    """.trimIndent()
}
