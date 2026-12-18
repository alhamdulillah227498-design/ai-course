import Foundation

/// Supabase project config (Android SupabaseConfig.kt ke defaults).
/// Ye publishable (anon) key hai — client app me rakhna safe hai, RLS se data protect hota hai.
/// service_role / secret key kabhi app me mat daalna.
enum Config {
    static let supabaseURL = "https://clwelbnwpxkxjngpfuaa.supabase.co"
    static let supabaseAnonKey = "sb_publishable_sSGkdcOEn_ciYV6A54L2kQ_fPQ87Yvn"
}
