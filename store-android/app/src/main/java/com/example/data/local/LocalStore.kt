package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.AdminRoleRecord
import com.example.data.model.AdminSettings
import com.example.data.model.AppNotification
import com.example.data.model.AppSettings
import com.example.data.model.Category
import com.example.data.model.Course
import com.example.data.model.CourseEpisode
import com.example.data.model.LiveSession
import com.example.data.model.PaymentRecord
import com.example.data.model.PromptPost
import com.example.data.model.PromptPostBlock
import com.example.data.model.Promotion
import com.example.data.model.StoreApp
import org.json.JSONArray
import org.json.JSONObject

class LocalStore(context: Context) {

    private val appContext: Context = context.applicationContext
    private val prefs: SharedPreferences = appContext.getSharedPreferences("app_local_store", Context.MODE_PRIVATE)

    init {
        // Ensure default dummy watch history is completely removed on first run
        if (!prefs.getBoolean("clean_initial_watch_history_v2", false)) {
            prefs.all.keys.filter { it.startsWith("watch_history_") }.forEach { k ->
                prefs.edit().remove(k).apply()
            }
            prefs.edit().putBoolean("clean_initial_watch_history_v2", true).apply()
        }

        // Clean out legacy demo courses, apps, and highlights so only admin-added content appears
        if (!prefs.getBoolean("clean_demo_defaults_v5", false)) {
            val rawCourses = prefs.getString("saved_courses", null)
            if (rawCourses != null && (rawCourses.contains("c_1") || rawCourses.contains("AI Video Full Course in Hindi") || rawCourses.contains("USA Full Course in Hindi"))) {
                prefs.edit().remove("saved_courses").apply()
            }
            val rawApps = prefs.getString("cached_store_apps", null)
            if (rawApps != null && (rawApps.contains("app_1") || rawApps.contains("Lightroom") || rawApps.contains("SuperVPN"))) {
                prefs.edit().remove("cached_store_apps").apply()
            }
            val rawHl = prefs.getString("saved_highlights_list", null)
            if (rawHl != null && (rawHl.contains("hl_1") || rawHl.contains("Viral Hooks") || rawHl.contains("Editing Secret"))) {
                prefs.edit().remove("saved_highlights_list").apply()
            }
            prefs.edit().putBoolean("clean_demo_defaults_v5", true).apply()
        }
    }

    var hasSeededInitialDefaults: Boolean
        get() = prefs.getBoolean("has_seeded_initial", true)
        set(value) = prefs.edit().putBoolean("has_seeded_initial", value).apply()

    fun saveCourses(courses: List<Course>) {
        val array = JSONArray()
        for (c in courses) {
            val obj = JSONObject().apply {
                put("id", c.id)
                put("title", c.title)
                put("categoryId", c.categoryId)
                put("categoryName", c.categoryName)
                put("description", c.description)
                put("price", c.price)
                put("originalPrice", c.originalPrice)
                put("discountPercent", c.discountPercent)
                put("bannerUrl", c.bannerUrl)
                put("videoUrl", c.videoUrl)
                put("notesUrl", c.notesUrl)
                put("qrUrl", c.qrUrl)
                put("upiId", c.upiId)
                put("coupon20", c.coupon20)
                put("coupon50", c.coupon50)
                put("coupon100", c.coupon100)
                put("coupon20Qr", c.coupon20Qr)
                put("coupon50Qr", c.coupon50Qr)
                put("coupon100Qr", c.coupon100Qr)
                put("isComingSoon", c.isComingSoon)

                val epArr = JSONArray()
                for (ep in c.episodes) {
                    val epObj = JSONObject().apply {
                        put("id", ep.id)
                        put("episodeNumber", ep.episodeNumber)
                        put("title", ep.title)
                        put("description", ep.description)
                        put("videoUrl", ep.videoUrl)
                        put("duration", ep.duration)
                        put("notesUrl", ep.notesUrl)
                        put("isFree", ep.isFree)
                    }
                    epArr.put(epObj)
                }
                put("episodes", epArr)
            }
            array.put(obj)
        }
        prefs.edit().putString("saved_courses", array.toString()).apply()
    }

    fun loadCourses(): List<Course> {
        val raw = prefs.getString("saved_courses", null) ?: return emptyList()
        val list = mutableListOf<Course>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val id = obj.optString("id", "")
                val title = obj.optString("title", "")
                val catId = obj.optString("categoryId", "")
                val catName = obj.optString("categoryName", "")
                val desc = obj.optString("description", "")
                val price = obj.optDouble("price", 0.0)
                val originalPrice = obj.optDouble("originalPrice", 0.0)
                val discountPercent = obj.optInt("discountPercent", 0)
                val banner = obj.optString("bannerUrl", "")
                val video = obj.optString("videoUrl", "")
                val notes = obj.optString("notesUrl", "")
                val qr = obj.optString("qrUrl", "")
                val upi = obj.optString("upiId", "")
                val coupon20 = obj.optString("coupon20", "")
                val coupon50 = obj.optString("coupon50", "")
                val coupon100 = obj.optString("coupon100", "")
                val coupon20Qr = obj.optString("coupon20Qr", "")
                val coupon50Qr = obj.optString("coupon50Qr", "")
                val coupon100Qr = obj.optString("coupon100Qr", "")
                val isComingSoon = obj.optBoolean("isComingSoon", false)

                val epList = mutableListOf<CourseEpisode>()
                val epArr = obj.optJSONArray("episodes")
                if (epArr != null) {
                    for (j in 0 until epArr.length()) {
                        val epObj = epArr.getJSONObject(j)
                        epList.add(
                            CourseEpisode(
                                id = epObj.optString("id", ""),
                                episodeNumber = epObj.optInt("episodeNumber", j + 1),
                                title = epObj.optString("title", ""),
                                description = epObj.optString("description", ""),
                                videoUrl = epObj.optString("videoUrl", ""),
                                duration = epObj.optString("duration", ""),
                                notesUrl = epObj.optString("notesUrl", ""),
                                isFree = epObj.optBoolean("isFree", false)
                            )
                        )
                    }
                }

                if (title.isNotEmpty()) {
                    list.add(Course(id, title, catId, catName, desc, price, originalPrice, discountPercent, banner, video, notes, qr, upi, epList, viewsCount = 0L, coupon20 = coupon20, coupon50 = coupon50, coupon100 = coupon100, coupon20Qr = coupon20Qr, coupon50Qr = coupon50Qr, coupon100Qr = coupon100Qr, isComingSoon = isComingSoon))
                }
            }
        } catch (_: Exception) {}
        return list
    }

    fun saveCategories(categories: List<Category>) {
        val array = JSONArray()
        for (c in categories) {
            array.put(JSONObject().apply {
                put("id", c.id)
                put("name", c.name)
                put("type", c.type)
            })
        }
        prefs.edit().putString("saved_categories", array.toString()).apply()
    }

    fun loadCategories(): List<Category> {
        val raw = prefs.getString("saved_categories", null) ?: return defaultCategoriesList()
        val list = mutableListOf<Category>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val id = obj.optString("id", "")
                val name = obj.optString("name", "")
                val type = obj.optString("type", "COURSE")
                if (name.isNotEmpty()) list.add(Category(id, name, type))
            }
        } catch (_: Exception) {}
        return if (list.isEmpty()) defaultCategoriesList() else list
    }

    fun defaultCategoriesList(): List<Category> {
        return listOf(
            Category("cat_c1", "Content Creation", "COURSE"),
            Category("cat_c2", "Video Editing", "COURSE"),
            Category("cat_c3", "Monetization & Ads", "COURSE"),
            Category("cat_c4", "Digital Growth", "COURSE"),
            Category("cat_a1", "Editing Tools", "APP"),
            Category("cat_a2", "Photo & Video", "APP"),
            Category("cat_a3", "Social Media", "APP"),
            Category("cat_a4", "Productivity", "APP"),
            Category("cat_a5", "Utilities", "APP")
        )
    }

    fun savePromotions(promos: List<Promotion>) {
        val array = JSONArray()
        for (p in promos) {
            array.put(JSONObject().apply {
                put("id", p.id)
                put("img", p.img)
                put("link", p.link)
            })
        }
        prefs.edit().putString("saved_promos", array.toString()).apply()
    }

    fun loadPromotions(): List<Promotion> {
        val raw = prefs.getString("saved_promos", null) ?: return emptyList()
        val list = mutableListOf<Promotion>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(Promotion(obj.optString("id", ""), obj.optString("img", ""), obj.optString("link", "")))
            }
        } catch (_: Exception) {}
        return list
    }

    fun saveUserOwnedCourses(userId: String, courseIds: Set<String>) {
        prefs.edit().putStringSet("owned_courses_$userId", courseIds).apply()
    }

    fun loadUserOwnedCourses(userId: String): Set<String> {
        return prefs.getStringSet("owned_courses_$userId", emptySet()) ?: emptySet()
    }

    fun saveCoupon100Unlock(userId: String, itemId: String, itemVersion: String, appLatestVersion: String, buildVersion: String) {
        val key = "coupon_100_unlocks_$userId"
        val existing = loadCoupon100Unlocks(userId).toMutableMap()
        existing[itemId] = com.example.data.model.Coupon100UnlockRecord(
            userId = userId,
            itemId = itemId,
            itemVersion = itemVersion,
            appLatestVersion = appLatestVersion,
            buildVersion = buildVersion,
            timestamp = System.currentTimeMillis()
        )
        val array = JSONArray()
        for (entry in existing.values) {
            array.put(JSONObject().apply {
                put("userId", entry.userId)
                put("itemId", entry.itemId)
                put("itemVersion", entry.itemVersion)
                put("appLatestVersion", entry.appLatestVersion)
                put("buildVersion", entry.buildVersion)
                put("timestamp", entry.timestamp)
            })
        }
        prefs.edit().putString(key, array.toString()).apply()
    }

    fun removeCoupon100Unlock(userId: String, itemId: String) {
        val key = "coupon_100_unlocks_$userId"
        val existing = loadCoupon100Unlocks(userId).toMutableMap()
        if (existing.remove(itemId) != null) {
            val array = JSONArray()
            for (entry in existing.values) {
                array.put(JSONObject().apply {
                    put("userId", entry.userId)
                    put("itemId", entry.itemId)
                    put("itemVersion", entry.itemVersion)
                    put("appLatestVersion", entry.appLatestVersion)
                    put("buildVersion", entry.buildVersion)
                    put("timestamp", entry.timestamp)
                })
            }
            prefs.edit().putString(key, array.toString()).apply()
        }
    }

    fun loadCoupon100Unlocks(userId: String): Map<String, com.example.data.model.Coupon100UnlockRecord> {
        val key = "coupon_100_unlocks_$userId"
        val raw = prefs.getString(key, null) ?: return emptyMap()
        val map = mutableMapOf<String, com.example.data.model.Coupon100UnlockRecord>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val itemId = obj.optString("itemId", "")
                if (itemId.isNotEmpty()) {
                    map[itemId] = com.example.data.model.Coupon100UnlockRecord(
                        userId = obj.optString("userId", userId),
                        itemId = itemId,
                        itemVersion = obj.optString("itemVersion", ""),
                        appLatestVersion = obj.optString("appLatestVersion", ""),
                        buildVersion = obj.optString("buildVersion", ""),
                        timestamp = obj.optLong("timestamp", 0L)
                    )
                }
            }
        } catch (_: Exception) {}
        return map
    }

    fun saveAdminEmails(list: List<AdminRoleRecord>) {
        val array = JSONArray()
        for (a in list) {
            array.put(JSONObject().apply {
                put("email", a.email)
                put("addedAt", a.addedAt)
                put("isPrimary", a.isPrimary)
            })
        }
        prefs.edit().putString("saved_admin_emails", array.toString()).apply()
    }

    fun loadAdminEmails(): List<AdminRoleRecord> {
        val raw = prefs.getString("saved_admin_emails", null) ?: return emptyList()
        val list = mutableListOf<AdminRoleRecord>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    AdminRoleRecord(
                        email = obj.optString("email", ""),
                        addedAt = obj.optLong("addedAt", System.currentTimeMillis()),
                        isPrimary = obj.optBoolean("isPrimary", false)
                    )
                )
            }
        } catch (_: Exception) {}
        return list
    }

    fun savePayments(payments: List<PaymentRecord>) {
        val array = JSONArray()
        for (p in payments) {
            array.put(JSONObject().apply {
                put("id", p.id)
                put("userId", p.userId)
                put("userEmail", p.userEmail)
                put("courseId", p.courseId)
                put("courseTitle", p.courseTitle)
                put("amount", p.amount)
                put("screenshot", p.screenshot)
                put("transactionId", p.transactionId)
                put("status", p.status)
                put("timestamp", p.timestamp)
            })
        }
        prefs.edit().putString("saved_payments", array.toString()).apply()
    }

    fun loadPayments(): List<PaymentRecord> {
        val raw = prefs.getString("saved_payments", null) ?: return emptyList()
        val list = mutableListOf<PaymentRecord>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val id = obj.optString("id", "")
                val uid = obj.optString("userId", "")
                val uemail = obj.optString("userEmail", "")
                val cid = obj.optString("courseId", "")
                val ctitle = obj.optString("courseTitle", "")
                val amount = obj.optDouble("amount", 0.0)
                val screenshot = obj.optString("screenshot", "")
                val transactionId = obj.optString("transactionId", screenshot)
                val status = obj.optString("status", "PENDING")
                val timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                if (id.isNotEmpty()) {
                    list.add(PaymentRecord(id, uid, uemail, cid, ctitle, amount, screenshot, transactionId, status, timestamp))
                }
            }
        } catch (_: Exception) {}
        return list
    }

    fun saveAdminSettings(settings: AdminSettings) {
        val obj = JSONObject().apply {
            put("upi", settings.upi)
            put("qr", settings.qr)
        }
        prefs.edit().putString("saved_admin_settings", obj.toString()).apply()
    }

    fun loadAdminSettings(): AdminSettings? {
        val raw = prefs.getString("saved_admin_settings", null) ?: return null
        return try {
            val obj = JSONObject(raw)
            AdminSettings(
                upi = obj.optString("upi", "aarifadmin@okaxis"),
                qr = obj.optString("qr", "https://images.unsplash.com/photo-1595079672139-545c064f2105?w=400")
            )
        } catch (_: Exception) {
            null
        }
    }

    fun saveAppSettings(settings: AppSettings) {
        val obj = JSONObject().apply {
            put("appName", settings.appName)
            put("appLogo", settings.appLogo)
            put("supportLink", settings.supportLink)
            put("policyText", settings.policyText)
            put("featuredVideoUrl", settings.featuredVideoUrl)
            put("featuredVideoTitle", settings.featuredVideoTitle)
            put("featuredVideoThumbnail", settings.featuredVideoThumbnail)
            put("featuredVideoDesc", settings.featuredVideoDesc)
            put("homepageHeadline", settings.homepageHeadline)
            put("homepageSubtitle", settings.homepageSubtitle)
            put("showHomepageHeadline", settings.showHomepageHeadline)
            put("showFeaturedVideo", settings.showFeaturedVideo)
            put("latestVersionName", settings.latestVersionName)
            put("latestVersionCode", settings.latestVersionCode)
            put("updateDownloadUrl", settings.updateDownloadUrl)
            put("updateReleaseNotes", settings.updateReleaseNotes)
            put("isUpdateForce", settings.isUpdateForce)
            put("quizTitle", settings.quizTitle)
            put("quizSubtitle", settings.quizSubtitle)
            put("quizDescription", settings.quizDescription)
            put("quizBadge", settings.quizBadge)
            put("homepageFootline", settings.homepageFootline)
            put("homepageFootSubtitle", settings.homepageFootSubtitle)
            put("showHomepageFootline", settings.showHomepageFootline)
            put("promptPostsUrl", settings.promptPostsUrl)
            val cArr = JSONArray()
            settings.featuredCourseIds.forEach { cArr.put(it) }
            put("featuredCourseIds", cArr)

            val linksArr = JSONArray()
            settings.supportLinks.forEach { link ->
                linksArr.put(JSONObject().apply {
                    put("id", link.id)
                    put("title", link.title)
                    put("url", link.url)
                })
            }
            put("supportLinks", linksArr)
        }
        prefs.edit().putString("saved_app_settings", obj.toString()).apply()
    }

    fun loadAppSettings(): AppSettings? {
        val raw = prefs.getString("saved_app_settings", null) ?: return null
        return try {
            val obj = JSONObject(raw)
            val fCourses = mutableListOf<String>()
            val cArr = obj.optJSONArray("featuredCourseIds")
            if (cArr != null) {
                for (i in 0 until cArr.length()) {
                    fCourses.add(cArr.getString(i))
                }
            }

            val supLinks = mutableListOf<com.example.data.model.SupportLink>()
            val sArr = obj.optJSONArray("supportLinks")
            if (sArr != null) {
                for (i in 0 until sArr.length()) {
                    val lObj = sArr.getJSONObject(i)
                    supLinks.add(
                        com.example.data.model.SupportLink(
                            id = lObj.optString("id", ""),
                            title = lObj.optString("title", ""),
                            url = lObj.optString("url", "")
                        )
                    )
                }
            }

            AppSettings(
                appName = obj.optString("appName", "Admin Master"),
                appLogo = obj.optString("appLogo", ""),
                supportLink = obj.optString("supportLink", "https://t.me/support"),
                policyText = obj.optString("policyText", "Welcome to our learning platform."),
                featuredVideoUrl = obj.optString("featuredVideoUrl", ""),
                featuredVideoTitle = obj.optString("featuredVideoTitle", "Creator Masterclass: Viral Content & Editing"),
                featuredVideoThumbnail = obj.optString("featuredVideoThumbnail", ""),
                featuredVideoDesc = obj.optString("featuredVideoDesc", "Official featured masterclass selected by admin."),
                homepageHeadline = obj.optString("homepageHeadline", "Become a Creator"),
                homepageSubtitle = obj.optString("homepageSubtitle", "YouTube & Facebook Mastery"),
                showHomepageHeadline = obj.optBoolean("showHomepageHeadline", true),
                showFeaturedVideo = obj.optBoolean("showFeaturedVideo", true),
                latestVersionName = obj.optString("latestVersionName", "2.1"),
                latestVersionCode = obj.optInt("latestVersionCode", 2),
                updateDownloadUrl = obj.optString("updateDownloadUrl", ""),
                updateReleaseNotes = obj.optString("updateReleaseNotes", "Bug fixes, direct APK download, performance boosts, and updated creator catalog."),
                isUpdateForce = obj.optBoolean("isUpdateForce", false),
                quizTitle = obj.optString("quizTitle", "Become a Creator"),
                quizSubtitle = obj.optString("quizSubtitle", "YouTube & Facebook Mastery"),
                quizDescription = obj.optString("quizDescription", "Play interactive bilingual creator quizzes, master viral algorithms, and earn points on your profile!"),
                quizBadge = obj.optString("quizBadge", "Daily Quiz"),
                featuredCourseIds = fCourses,
                supportLinks = supLinks,
                homepageFootline = obj.optString("homepageFootline", "Empowering Creators Worldwide"),
                homepageFootSubtitle = obj.optString("homepageFootSubtitle", "Start your digital journey with proven courses and premium tools"),
                showHomepageFootline = obj.optBoolean("showHomepageFootline", true),
                promptPostsUrl = obj.optString("promptPostsUrl", obj.optString("promptPostUrl", "https://mraarifxv.github.io/mraarif-prompts/")).ifBlank { "https://mraarifxv.github.io/mraarif-prompts/" }
            )
        } catch (_: Exception) {
            null
        }
    }

    fun saveLiveSession(live: LiveSession) {
        val obj = JSONObject().apply {
            put("description", live.description)
            put("link", live.link)
            put("price", live.price)
            put("status", live.status)
        }
        prefs.edit().putString("saved_live_session", obj.toString()).apply()
    }

    fun loadLiveSession(): LiveSession? {
        val raw = prefs.getString("saved_live_session", null) ?: return null
        return try {
            val obj = JSONObject(raw)
            LiveSession(
                description = obj.optString("description", "Full-Stack Masterclass Live Q&A"),
                link = obj.optString("link", "https://meet.google.com"),
                price = obj.optDouble("price", 0.0),
                status = obj.optString("status", "OFF")
            )
        } catch (_: Exception) {
            null
        }
    }

    fun saveNotifications(notifs: List<AppNotification>) {
        val array = JSONArray()
        for (n in notifs) {
            array.put(JSONObject().apply {
                put("id", n.id)
                put("targetType", n.targetType)
                put("targetEmail", n.targetEmail)
                put("targetUserId", n.targetUserId)
                put("message", n.message)
                put("link", n.link)
                put("timestamp", n.timestamp)
                put("icon", n.icon)
            })
        }
        prefs.edit().putString("saved_notifications", array.toString()).apply()
    }

    fun loadNotifications(): List<AppNotification> {
        val raw = prefs.getString("saved_notifications", null) ?: return emptyList()
        val list = mutableListOf<AppNotification>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    AppNotification(
                        id = obj.optString("id", ""),
                        targetType = obj.optString("targetType", "ALL"),
                        targetEmail = obj.optString("targetEmail", ""),
                        targetUserId = obj.optString("targetUserId", ""),
                        message = obj.optString("message", ""),
                        link = obj.optString("link", ""),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        icon = obj.optString("icon", "fa-bell")
                    )
                )
            }
        } catch (_: Exception) {}
        return list
    }

    fun clearSavedNotifications() {
        prefs.edit().remove("saved_notifications").apply()
    }

    // Tracking user account join / registration time so new users never see old broadcast notifications
    fun getUserJoinedTimestamp(userId: String): Long {
        if (userId.isBlank() || userId == "guest") return 0L
        return prefs.getLong("user_joined_at_${userId.trim()}", 0L)
    }

    fun setUserJoinedTimestamp(userId: String, timestamp: Long) {
        if (userId.isBlank() || userId == "guest") return
        val key = "user_joined_at_${userId.trim()}"
        val current = prefs.getLong(key, 0L)
        if (current == 0L) {
            prefs.edit().putLong(key, timestamp).apply()
        }
    }

    // First app install / first run timestamp (used as baseline for guests or fresh installs)
    fun getAppFirstInstallTime(): Long {
        val existing = prefs.getLong("app_first_install_time", 0L)
        if (existing > 0L) return existing
        val now = System.currentTimeMillis()
        prefs.edit().putLong("app_first_install_time", now).apply()
        return now
    }

    // Notification clearing functionality (user clears notifications from the UI)
    fun getNotificationsClearedTimestamp(userId: String): Long {
        val key = "notifs_cleared_time_${userId.ifBlank { "guest" }.trim()}"
        return prefs.getLong(key, 0L)
    }

    fun setNotificationsClearedTimestamp(userId: String, timestamp: Long) {
        val key = "notifs_cleared_time_${userId.ifBlank { "guest" }.trim()}"
        prefs.edit().putLong(key, timestamp).apply()
    }

    fun getClearedNotificationIds(userId: String): Set<String> {
        val key = "cleared_notif_ids_${userId.ifBlank { "guest" }.trim()}"
        return prefs.getStringSet(key, emptySet()) ?: emptySet()
    }

    fun addClearedNotificationId(userId: String, notifId: String) {
        val key = "cleared_notif_ids_${userId.ifBlank { "guest" }.trim()}"
        val current = (prefs.getStringSet(key, emptySet()) ?: emptySet()).toMutableSet()
        current.add(notifId)
        prefs.edit().putStringSet(key, current).apply()
    }

    // Watched episodes tracking per user and course
    fun getWatchedEpisodes(userId: String, courseId: String): Set<String> {
        if (userId.isEmpty() || courseId.isEmpty()) return emptySet()
        val key = "watched_${userId}_$courseId"
        return prefs.getStringSet(key, emptySet()) ?: emptySet()
    }

    fun setEpisodeWatched(userId: String, courseId: String, episodeId: String, watched: Boolean) {
        if (userId.isEmpty() || courseId.isEmpty() || episodeId.isEmpty()) return
        val key = "watched_${userId}_$courseId"
        val current = (prefs.getStringSet(key, emptySet()) ?: emptySet()).toMutableSet()
        if (watched) {
            current.add(episodeId)
        } else {
            current.remove(episodeId)
        }
        prefs.edit().putStringSet(key, current).apply()
    }

    fun getAllWatchedEpisodes(userId: String): Map<String, Set<String>> {
        if (userId.isEmpty()) return emptyMap()
        val map = mutableMapOf<String, Set<String>>()
        val all = prefs.all
        val prefix = "watched_${userId}_"
        for ((k, v) in all) {
            if (k.startsWith(prefix) && v is Set<*>) {
                val courseId = k.removePrefix(prefix)
                @Suppress("UNCHECKED_CAST")
                map[courseId] = (v as? Set<String>) ?: emptySet()
            }
        }
        return map
    }

    // Notification rate limits
    fun getLastBuyerReminderTime(userId: String): Long {
        return prefs.getLong("buyer_reminder_time_$userId", 0L)
    }

    fun setLastBuyerReminderTime(userId: String, time: Long) {
        prefs.edit().putLong("buyer_reminder_time_$userId", time).apply()
    }

    fun getDailyNonBuyerNotificationCount(userId: String): Int {
        val todayStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
        val savedDate = prefs.getString("nonbuyer_notif_date_$userId", "")
        if (savedDate != todayStr) {
            prefs.edit().putString("nonbuyer_notif_date_$userId", todayStr).putInt("nonbuyer_notif_count_$userId", 0).apply()
            return 0
        }
        return prefs.getInt("nonbuyer_notif_count_$userId", 0)
    }

    fun incrementDailyNonBuyerNotificationCount(userId: String) {
        val count = getDailyNonBuyerNotificationCount(userId)
        prefs.edit().putInt("nonbuyer_notif_count_$userId", count + 1).apply()
    }

    fun getLastNonBuyerNotificationTime(userId: String): Long {
        return prefs.getLong("nonbuyer_last_time_$userId", 0L)
    }

    fun setLastNonBuyerNotificationTime(userId: String, time: Long) {
        prefs.edit().putLong("nonbuyer_last_time_$userId", time).apply()
    }

    fun getProfileAvatar(userId: String): String {
        val perUser = if (userId.isNotEmpty()) prefs.getString("user_avatar_$userId", "") ?: "" else ""
        if (perUser.isNotEmpty()) return perUser
        return prefs.getString("global_user_avatar", "") ?: ""
    }

    fun setProfileAvatar(userId: String, avatarUrl: String) {
        if (userId.isNotEmpty()) {
            prefs.edit().putString("user_avatar_$userId", avatarUrl).apply()
        }
        prefs.edit().putString("global_user_avatar", avatarUrl).apply()
    }

    // Episode playback resume position (in seconds)
    fun getEpisodePlaybackPosition(userId: String, episodeKey: String): Long {
        if (episodeKey.isEmpty()) return 0L
        val uid = userId.ifEmpty { "guest" }
        return prefs.getLong("playback_pos_${uid}_$episodeKey", 0L)
    }

    fun saveEpisodePlaybackPosition(userId: String, episodeKey: String, positionSec: Long) {
        if (episodeKey.isEmpty()) return
        val uid = userId.ifEmpty { "guest" }
        prefs.edit().putLong("playback_pos_${uid}_$episodeKey", positionSec).apply()
    }

    // Store Apps persistence
    fun saveApps(list: List<StoreApp>) {
        val arr = JSONArray()
        for (item in list) {
            val obj = JSONObject().apply {
                put("id", item.id)
                put("title", item.title)
                put("category", item.category)
                put("logo", item.logo)
                put("screenshots", JSONArray(item.screenshots))
                put("description", item.description)
                put("isFree", item.isFree)
                put("price", item.price)
                put("originalPrice", item.originalPrice)
                put("discountPercent", item.discountPercent)
                put("qrCodeUrl", item.qrCodeUrl)
                put("downloadUrl", item.downloadUrl)
                put("rating", item.rating)
                put("downloadsCount", item.downloadsCount)
                put("timestamp", item.timestamp)
                put("upiId", item.upiId)
                put("size", item.size)
                put("opensCount", item.opensCount)
                put("coupon20", item.coupon20)
                put("coupon50", item.coupon50)
                put("coupon100", item.coupon100)
                put("coupon20Qr", item.coupon20Qr)
                put("coupon50Qr", item.coupon50Qr)
                put("coupon100Qr", item.coupon100Qr)
                put("version", item.version)
                put("isSoftware", item.isSoftware)
            }
            arr.put(obj)
        }
        prefs.edit().putString("cached_store_apps", arr.toString()).apply()
    }

    fun getApps(): List<StoreApp> {
        val raw = prefs.getString("cached_store_apps", null) ?: return emptyList()
        val list = mutableListOf<StoreApp>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val id = obj.optString("id")
                val title = obj.optString("title")
                // Filter out legacy dummy apps
                if (id.startsWith("app_") && id.length <= 6 && (title.contains("Lightroom") || title.contains("SuperVPN") || title.contains("Grok") || title.contains("Remini"))) {
                    continue
                }
                val ssList = mutableListOf<String>()
                val ssArr = obj.optJSONArray("screenshots")
                if (ssArr != null) {
                    for (j in 0 until ssArr.length()) {
                        ssList.add(ssArr.getString(j))
                    }
                }
                if (title.isNotEmpty()) {
                    list.add(
                        StoreApp(
                            id = id,
                            title = title,
                            category = obj.optString("category", "Tools"),
                            logo = obj.optString("logo"),
                            screenshots = ssList,
                            description = obj.optString("description"),
                            isFree = obj.optBoolean("isFree", true),
                            price = obj.optDouble("price", 0.0),
                            originalPrice = obj.optDouble("originalPrice", 0.0),
                            discountPercent = obj.optInt("discountPercent", 0),
                            qrCodeUrl = obj.optString("qrCodeUrl"),
                            downloadUrl = obj.optString("downloadUrl"),
                            rating = obj.optString("rating", "4.9"),
                            downloadsCount = obj.optString("downloadsCount", "1.2K+"),
                            timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                            upiId = obj.optString("upiId", ""),
                            size = obj.optString("size", "25 MB"),
                            opensCount = obj.optLong("opensCount", 0L),
                            coupon20 = obj.optString("coupon20", ""),
                            coupon50 = obj.optString("coupon50", ""),
                            coupon100 = obj.optString("coupon100", ""),
                            coupon20Qr = obj.optString("coupon20Qr", ""),
                            coupon50Qr = obj.optString("coupon50Qr", ""),
                            coupon100Qr = obj.optString("coupon100Qr", ""),
                            version = obj.optString("version", "1.0.0"),
                            isSoftware = obj.optBoolean("isSoftware", false)
                        )
                    )
                }
            }
        } catch (_: Exception) {}
        return list
    }

    fun getThemeMode(): String {
        return prefs.getString("app_theme_mode", "SYSTEM") ?: "SYSTEM"
    }

    fun saveThemeMode(mode: String) {
        prefs.edit().putString("app_theme_mode", mode).apply()
    }

    fun defaultAppsList(): List<StoreApp> {
        return emptyList()
    }

    // ==========================================
    // CREATOR QUIZ: POINTS, LIMITS & REPETITION
    // ==========================================

    fun getQuizPoints(userId: String): Int {
        if (userId.isEmpty()) return 0
        return prefs.getInt("quiz_points_$userId", 0)
    }

    fun addQuizPoints(userId: String, pointsToAdd: Int): Int {
        if (userId.isEmpty()) return 0
        val current = getQuizPoints(userId)
        val updated = current + pointsToAdd
        prefs.edit().putInt("quiz_points_$userId", updated).apply()
        return updated
    }

    fun getAnsweredQuestionIds(userId: String): Set<String> {
        if (userId.isEmpty()) return emptySet()
        return prefs.getStringSet("answered_quiz_ids_$userId", emptySet()) ?: emptySet()
    }

    fun markQuestionAnswered(userId: String, questionId: String) {
        if (userId.isEmpty() || questionId.isEmpty()) return
        val current = getAnsweredQuestionIds(userId).toMutableSet()
        current.add(questionId)
        prefs.edit().putStringSet("answered_quiz_ids_$userId", current).apply()
    }

    fun getQuizDailyCount(userId: String, dateStr: String): Int {
        if (userId.isEmpty() || dateStr.isEmpty()) return 0
        val savedDate = prefs.getString("quiz_daily_date_$userId", "")
        if (savedDate != dateStr) {
            prefs.edit().putString("quiz_daily_date_$userId", dateStr).putInt("quiz_daily_count_$userId", 0).apply()
            return 0
        }
        return prefs.getInt("quiz_daily_count_$userId", 0)
    }

    fun incrementQuizDailyCount(userId: String, dateStr: String): Int {
        if (userId.isEmpty() || dateStr.isEmpty()) return 0
        val count = getQuizDailyCount(userId, dateStr) + 1
        prefs.edit().putString("quiz_daily_date_$userId", dateStr).putInt("quiz_daily_count_$userId", count).apply()
        return count
    }

    fun getQuizHourlyCount(userId: String): Pair<Int, Long> {
        if (userId.isEmpty()) return Pair(0, System.currentTimeMillis())
        val windowStart = prefs.getLong("quiz_hour_start_$userId", 0L)
        val now = System.currentTimeMillis()
        val oneHourMs = 3600 * 1000L
        if (windowStart == 0L || (now - windowStart) >= oneHourMs) {
            prefs.edit().putLong("quiz_hour_start_$userId", now).putInt("quiz_hour_count_$userId", 0).apply()
            return Pair(0, now)
        }
        val count = prefs.getInt("quiz_hour_count_$userId", 0)
        return Pair(count, windowStart)
    }

    fun incrementQuizHourlyCount(userId: String): Pair<Int, Long> {
        if (userId.isEmpty()) return Pair(1, System.currentTimeMillis())
        val (currentCount, windowStart) = getQuizHourlyCount(userId)
        val newCount = currentCount + 1
        prefs.edit().putInt("quiz_hour_count_$userId", newCount).apply()
        return Pair(newCount, windowStart)
    }

    // ==========================================
    // SUPPORT CHAT & 30-SEC RATE LIMITING
    // ==========================================

    fun getOrCreateStudentId(): String {
        val existing = prefs.getString("local_student_device_id", null)
        if (!existing.isNullOrBlank()) return existing
        val newId = "student_" + java.util.UUID.randomUUID().toString().take(8)
        prefs.edit().putString("local_student_device_id", newId).apply()
        return newId
    }

    fun getLastUserChatTimestamp(userId: String): Long {
        if (userId.isEmpty()) return 0L
        return prefs.getLong("last_user_chat_ts_$userId", 0L)
    }

    fun setLastUserChatTimestamp(userId: String, timestamp: Long) {
        if (userId.isEmpty()) return
        prefs.edit().putLong("last_user_chat_ts_$userId", timestamp).apply()
    }

    fun saveSupportChats(userId: String, messages: List<com.example.data.model.SupportChatMessage>) {
        if (userId.isEmpty()) return
        val array = org.json.JSONArray()
        for (m in messages) {
            array.put(org.json.JSONObject().apply {
                put("id", m.id)
                put("senderUid", m.senderUid)
                put("senderName", m.senderName)
                put("senderEmail", m.senderEmail)
                put("recipientUid", m.recipientUid)
                put("message", m.message)
                put("isFromAdmin", m.isFromAdmin)
                put("isUserPremium", m.isUserPremium)
                put("timestamp", m.timestamp)
            })
        }
        val currentIds = prefs.getStringSet("chat_user_ids", emptySet()) ?: emptySet()
        prefs.edit()
            .putString("saved_chats_$userId", array.toString())
            .putStringSet("chat_user_ids", currentIds + userId)
            .apply()
    }

    fun loadSupportChats(userId: String): List<com.example.data.model.SupportChatMessage> {
        if (userId.isEmpty()) return emptyList()
        val raw = prefs.getString("saved_chats_$userId", null) ?: return emptyList()
        val list = mutableListOf<com.example.data.model.SupportChatMessage>()
        try {
            val array = org.json.JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    com.example.data.model.SupportChatMessage(
                        id = obj.optString("id", ""),
                        senderUid = obj.optString("senderUid", ""),
                        senderName = obj.optString("senderName", ""),
                        senderEmail = obj.optString("senderEmail", ""),
                        recipientUid = obj.optString("recipientUid", ""),
                        message = obj.optString("message", ""),
                        isFromAdmin = obj.optBoolean("isFromAdmin", false),
                        isUserPremium = obj.optBoolean("isUserPremium", false),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
        } catch (_: Exception) {}
        return list
    }

    fun loadAllSupportChats(): Map<String, List<com.example.data.model.SupportChatMessage>> {
        val userIds = prefs.getStringSet("chat_user_ids", emptySet()) ?: emptySet()
        val map = mutableMapOf<String, List<com.example.data.model.SupportChatMessage>>()
        for (uId in userIds) {
            val list = loadSupportChats(uId)
            if (list.isNotEmpty()) {
                map[uId] = list
            }
        }
        return map
    }

    fun saveAllSupportChats(map: Map<String, List<com.example.data.model.SupportChatMessage>>) {
        map.forEach { (uId, msgs) ->
            saveSupportChats(uId, msgs)
        }
    }

    // ==========================================
    // WATCH HISTORY (YouTube style compact horizontal row + view all)
    // ==========================================

    fun saveWatchHistory(userId: String, list: List<com.example.data.model.WatchHistoryItem>) {
        val uid = userId.ifEmpty { "guest" }
        val array = JSONArray()
        for (item in list.take(100)) {
            array.put(JSONObject().apply {
                put("id", item.id)
                put("courseId", item.courseId)
                put("courseTitle", item.courseTitle)
                put("episodeId", item.episodeId)
                put("episodeTitle", item.episodeTitle)
                put("thumbnailUrl", item.thumbnailUrl)
                put("videoUrl", item.videoUrl)
                put("durationText", item.durationText)
                put("watchedTimestamp", item.watchedTimestamp)
            })
        }
        prefs.edit().putString("watch_history_$uid", array.toString()).apply()
    }

    fun loadWatchHistory(userId: String): List<com.example.data.model.WatchHistoryItem> {
        val uid = userId.ifEmpty { "guest" }
        // One-time cleanup of legacy default items so history only records actual watched episodes
        if (!prefs.getBoolean("cleaned_legacy_watch_history_v4", false)) {
            prefs.edit().remove("watch_history_$uid").putBoolean("cleaned_legacy_watch_history_v4", true).apply()
            return emptyList()
        }
        val raw = prefs.getString("watch_history_$uid", null) ?: return emptyList()
        val list = mutableListOf<com.example.data.model.WatchHistoryItem>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    com.example.data.model.WatchHistoryItem(
                        id = obj.optString("id", ""),
                        courseId = obj.optString("courseId", ""),
                        courseTitle = obj.optString("courseTitle", ""),
                        episodeId = obj.optString("episodeId", ""),
                        episodeTitle = obj.optString("episodeTitle", ""),
                        thumbnailUrl = obj.optString("thumbnailUrl", ""),
                        videoUrl = obj.optString("videoUrl", ""),
                        durationText = obj.optString("durationText", ""),
                        watchedTimestamp = obj.optLong("watchedTimestamp", System.currentTimeMillis())
                    )
                )
            }
        } catch (_: Exception) {}
        return list
    }

    fun addWatchHistoryItem(userId: String, item: com.example.data.model.WatchHistoryItem) {
        val uid = userId.ifEmpty { "guest" }
        val current = loadWatchHistory(uid).filter { it.episodeId != item.episodeId }.toMutableList()
        current.add(0, item)
        saveWatchHistory(uid, current)
    }

    fun clearWatchHistory(userId: String) {
        val uid = userId.ifEmpty { "guest" }
        prefs.edit().remove("watch_history_$uid").apply()
    }

    fun defaultWatchHistoryList(): List<com.example.data.model.WatchHistoryItem> {
        return emptyList()
    }

    fun getSeenChatNotificationIds(): Set<String> {
        return prefs.getStringSet("seen_chat_notif_ids", emptySet()) ?: emptySet()
    }

    fun markChatNotificationSeen(id: String) {
        val current = getSeenChatNotificationIds().toMutableSet()
        current.add(id)
        prefs.edit().putStringSet("seen_chat_notif_ids", current).apply()
    }

    fun getSeenNotificationIds(): Set<String> {
        return prefs.getStringSet("seen_notif_ids", emptySet()) ?: emptySet()
    }

    fun markNotificationSeen(id: String) {
        val current = getSeenNotificationIds().toMutableSet()
        current.add(id)
        prefs.edit().putStringSet("seen_notif_ids", current).apply()
    }

    fun getSeenPaymentNotificationIds(): Set<String> {
        return prefs.getStringSet("seen_payment_notif_ids", emptySet()) ?: emptySet()
    }

    fun markPaymentNotificationSeen(id: String) {
        val current = getSeenPaymentNotificationIds().toMutableSet()
        current.add(id)
        prefs.edit().putStringSet("seen_payment_notif_ids", current).apply()
    }

    fun isInitialSyncCompleted(): Boolean {
        return prefs.getBoolean("initial_sync_completed", false)
    }

    fun setInitialSyncCompleted(completed: Boolean) {
        prefs.edit().putBoolean("initial_sync_completed", completed).apply()
    }

    fun saveFcmToken(token: String) {
        prefs.edit().putString("fcm_token", token).apply()
    }

    fun getFcmToken(): String {
        return prefs.getString("fcm_token", "") ?: ""
    }


    // In-memory caches to guarantee 60fps-120fps smooth scrolling without SharedPreferences main-thread disk I/O
    private val courseViewsCache = java.util.concurrent.ConcurrentHashMap<String, Long>()
    private val appOpensCache = java.util.concurrent.ConcurrentHashMap<String, Long>()

    // Course views tracking (YouTube-like views)
    fun getCourseViews(courseId: String): Long {
        return courseViewsCache.getOrPut(courseId) {
            // Shared count Supabase courses.views_count se aata hai;
            // local fake hash number bilkul nahi.
            prefs.getLong("course_views_$courseId", 0L)
        }
    }

    fun incrementCourseViews(courseId: String): Long {
        val current = prefs.getLong("course_views_$courseId", 0L) + 1
        prefs.edit().putLong("course_views_$courseId", current).apply()
        val total = current
        courseViewsCache[courseId] = total
        return total
    }

    // App opens count
    fun getAppOpens(appId: String): Long {
        return appOpensCache.getOrPut(appId) {
            prefs.getLong("app_opens_$appId", 0L)
        }
    }

    fun incrementAppOpens(appId: String): Long {
        val current = prefs.getLong("app_opens_$appId", 0L) + 1
        prefs.edit().putLong("app_opens_$appId", current).apply()
        appOpensCache[appId] = current
        return current
    }

    // App downloads tracking
    private val appDownloadsCache = java.util.concurrent.ConcurrentHashMap<String, Long>()

    fun getAppDownloads(appId: String, downloadsCountStr: String): Long {
        return appDownloadsCache.getOrPut(appId) {
            val recorded = prefs.getLong("app_downloads_$appId", 0L)
            val base = parseDownloadsCount(downloadsCountStr, appId)
            base + recorded
        }
    }

    fun incrementAppDownloads(appId: String): Long {
        val current = prefs.getLong("app_downloads_$appId", 0L) + 1
        prefs.edit().putLong("app_downloads_$appId", current).apply()
        appDownloadsCache.remove(appId)
        return current
    }

    private fun parseDownloadsCount(str: String, seed: String): Long {
        val clean = str.trim().uppercase()
        return when {
            clean.endsWith("K+") -> ((clean.removeSuffix("K+").toDoubleOrNull() ?: 10.0) * 1000).toLong()
            clean.endsWith("M+") -> ((clean.removeSuffix("M+").toDoubleOrNull() ?: 1.0) * 1000000).toLong()
            clean.endsWith("+") -> clean.removeSuffix("+").toLongOrNull() ?: 500L
            else -> clean.toLongOrNull() ?: ((kotlin.math.abs(seed.hashCode()) % 1200) + 350L)
        }
    }

    // Prompt post views tracking
    private val promptPostViewsCache = java.util.concurrent.ConcurrentHashMap<String, Long>()

    fun getPromptPostViews(postId: String): Long {
        return promptPostViewsCache.getOrPut(postId) {
            val recorded = prefs.getLong("prompt_views_$postId", 0L)
            val base = ((kotlin.math.abs(postId.hashCode()) % 580) + 120).toLong()
            base + recorded
        }
    }

    fun incrementPromptPostViews(postId: String): Long {
        val current = prefs.getLong("prompt_views_$postId", 0L) + 1
        prefs.edit().putLong("prompt_views_$postId", current).apply()
        val base = ((kotlin.math.abs(postId.hashCode()) % 580) + 120).toLong()
        val total = base + current
        promptPostViewsCache[postId] = total
        return total
    }

    // ==========================================
    // IN-APP DOWNLOADED FILES STORAGE (Persisted device-wide & per user)
    // ==========================================
    fun saveDownloadedFile(record: com.example.data.model.DownloadedFileRecord, userId: String = "") {
        val effectiveUid = userId.ifBlank { record.userId }.ifBlank { "guest" }
        val recordWithUser = if (record.userId.isBlank()) record.copy(userId = effectiveUid) else record

        // Save to user scope
        saveRecordToKey("saved_downloaded_files_list_$effectiveUid", recordWithUser)
        // Also save to shared device-wide scope so downloads are NEVER lost on logout / reopen / switch
        saveRecordToKey("saved_downloaded_files_list_shared", recordWithUser)
    }

    private fun saveRecordToKey(prefKey: String, record: com.example.data.model.DownloadedFileRecord) {
        val list = parseDownloadedFilesFromPref(prefKey).toMutableList()
        list.removeAll { 
            it.id == record.id || 
            (record.appId.isNotBlank() && it.appId == record.appId) ||
            (it.name.isNotBlank() && it.name.equals(record.name, ignoreCase = true)) 
        }
        list.add(0, record)
        val arr = JSONArray()
        for (item in list.take(100)) {
            val obj = JSONObject().apply {
                put("id", item.id)
                put("downloadId", item.downloadId)
                put("userId", item.userId)
                put("appId", item.appId)
                put("name", item.name)
                put("title", item.title)
                put("url", item.url)
                put("uri", item.uri)
                put("filePath", item.filePath)
                put("sizeBytes", item.sizeBytes)
                put("sizeFormatted", item.sizeFormatted)
                put("timestamp", item.timestamp)
                put("isApk", item.isApk)
                put("status", item.status)
            }
            arr.put(obj)
        }
        prefs.edit().putString(prefKey, arr.toString()).commit()
    }

    fun loadDownloadedFiles(userId: String = ""): List<com.example.data.model.DownloadedFileRecord> {
        val effectiveUid = userId.ifBlank { "guest" }
        val userFiles = parseDownloadedFilesFromPref("saved_downloaded_files_list_$effectiveUid")
        val sharedFiles = parseDownloadedFilesFromPref("saved_downloaded_files_list_shared")
        val guestFiles = if (effectiveUid != "guest") parseDownloadedFilesFromPref("saved_downloaded_files_list_guest") else emptyList()
        val legacyFiles = parseDownloadedFilesFromPref("saved_downloaded_files_list")

        // Merge all sources without duplicates
        val mergedMap = LinkedHashMap<String, com.example.data.model.DownloadedFileRecord>()
        for (item in (userFiles + sharedFiles + guestFiles + legacyFiles)) {
            val key = when {
                item.appId.isNotBlank() -> "app_${item.appId}"
                item.filePath.isNotBlank() -> "path_${item.filePath}"
                item.name.isNotBlank() -> "name_${item.name.lowercase()}"
                else -> item.id
            }
            if (!mergedMap.containsKey(key)) {
                // Verify file existence on disk to ensure accurate status
                var effectiveRecord = item
                if (item.filePath.isNotBlank()) {
                    val f = java.io.File(item.filePath)
                    if (f.exists() && f.length() > 0 && !f.name.contains(".part_")) {
                        val isApkFile = item.isApk || item.filePath.endsWith(".apk", ignoreCase = true)
                        val isValidApk = if (isApkFile) {
                            try {
                                appContext.packageManager.getPackageArchiveInfo(f.absolutePath, 0) != null
                            } catch (e: Exception) { false }
                        } else true

                        if (isValidApk) {
                            effectiveRecord = item.copy(status = "COMPLETED", sizeBytes = f.length())
                        } else {
                            effectiveRecord = item.copy(status = "FAILED", sizeBytes = f.length())
                        }
                    } else {
                        effectiveRecord = item.copy(status = "FAILED")
                    }
                }
                mergedMap[key] = effectiveRecord
            }
        }

        // Auto-discover files already completed on disk in external downloads and filesDir
        try {
            val candidateDirs = listOfNotNull(
                appContext.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS),
                java.io.File(appContext.filesDir, "downloads")
            )
            for (dir in candidateDirs) {
                if (dir.exists()) {
                    dir.listFiles()?.forEach { file ->
                        if (file.isFile && file.length() > 0 && !file.name.contains(".part_")) {
                            val isApk = file.name.endsWith(".apk", ignoreCase = true)
                            val isValid = if (isApk) {
                                try {
                                    appContext.packageManager.getPackageArchiveInfo(file.absolutePath, 0) != null
                                } catch (e: Exception) { false }
                            } else true
                            if (isValid) {
                                val key = "file_${file.name.lowercase()}"
                                val alreadyKnown = mergedMap.values.any { 
                                    it.filePath.equals(file.absolutePath, ignoreCase = true) ||
                                    it.name.equals(file.name, ignoreCase = true)
                                }
                                if (!alreadyKnown) {
                                    val cleanTitle = file.nameWithoutExtension.replace("[^a-zA-Z0-9_.-]".toRegex(), " ").trim()
                                    val isApkExt = file.extension.equals("apk", ignoreCase = true)
                                    val sizeFormatted = if (file.length() < 1048576) {
                                        String.format(java.util.Locale.US, "%.1f KB", file.length() / 1024.0)
                                    } else {
                                        String.format(java.util.Locale.US, "%.1f MB", file.length() / 1048576.0)
                                    }
                                    mergedMap[key] = com.example.data.model.DownloadedFileRecord(
                                        id = "disk_${file.name.hashCode()}",
                                        downloadId = file.lastModified(),
                                        userId = effectiveUid,
                                        appId = "",
                                        name = file.name,
                                        title = cleanTitle.ifBlank { file.name },
                                        url = "",
                                        uri = android.net.Uri.fromFile(file).toString(),
                                        filePath = file.absolutePath,
                                        sizeBytes = file.length(),
                                        sizeFormatted = sizeFormatted,
                                        timestamp = file.lastModified(),
                                        isApk = isApkExt,
                                        status = "COMPLETED"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {}

        return mergedMap.values.sortedByDescending { it.timestamp }
    }

    private fun parseDownloadedFilesFromPref(key: String): List<com.example.data.model.DownloadedFileRecord> {
        val raw = prefs.getString(key, null) ?: return emptyList()
        val list = mutableListOf<com.example.data.model.DownloadedFileRecord>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    com.example.data.model.DownloadedFileRecord(
                        id = obj.optString("id", ""),
                        downloadId = obj.optLong("downloadId", 0L),
                        userId = obj.optString("userId", ""),
                        appId = obj.optString("appId", ""),
                        name = obj.optString("name", ""),
                        title = obj.optString("title", ""),
                        url = obj.optString("url", ""),
                        uri = obj.optString("uri", ""),
                        filePath = obj.optString("filePath", ""),
                        sizeBytes = obj.optLong("sizeBytes", 0L),
                        sizeFormatted = obj.optString("sizeFormatted", ""),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        isApk = obj.optBoolean("isApk", false),
                        status = obj.optString("status", "COMPLETED")
                    )
                )
            }
        } catch (e: Exception) {}
        return list
    }

    fun removeDownloadedFile(id: String, userId: String = "") {
        val effectiveUid = userId.ifBlank { "guest" }
        removeRecordFromKey("saved_downloaded_files_list_$effectiveUid", id)
        removeRecordFromKey("saved_downloaded_files_list_shared", id)
        removeRecordFromKey("saved_downloaded_files_list_guest", id)
        removeRecordFromKey("saved_downloaded_files_list", id)
    }

    fun deleteDownloadedFile(id: String, userId: String = "") {
        removeDownloadedFile(id, userId)
    }

    private fun removeRecordFromKey(prefKey: String, id: String) {
        val list = parseDownloadedFilesFromPref(prefKey).filterNot { it.id == id }
        val arr = JSONArray()
        for (item in list) {
            val obj = JSONObject().apply {
                put("id", item.id)
                put("downloadId", item.downloadId)
                put("userId", item.userId)
                put("appId", item.appId)
                put("name", item.name)
                put("title", item.title)
                put("url", item.url)
                put("uri", item.uri)
                put("filePath", item.filePath)
                put("sizeBytes", item.sizeBytes)
                put("sizeFormatted", item.sizeFormatted)
                put("timestamp", item.timestamp)
                put("isApk", item.isApk)
                put("status", item.status)
            }
            arr.put(obj)
        }
        prefs.edit().putString(prefKey, arr.toString()).apply()
    }

    fun saveHighlights(highlights: List<com.example.data.model.HighlightItem>) {
        val array = JSONArray()
        for (h in highlights) {
            array.put(JSONObject().apply {
                put("id", h.id)
                put("title", h.title)
                put("mediaUrl", h.mediaUrl)
                put("thumbnailUrl", h.thumbnailUrl)
                put("isVideo", h.isVideo)
                put("viewsCount", h.viewsCount)
                put("likesCount", h.likesCount)
                put("timestamp", h.timestamp)
            })
        }
        prefs.edit().putString("saved_highlights_list", array.toString()).apply()
    }

    fun loadHighlights(): List<com.example.data.model.HighlightItem> {
        val raw = prefs.getString("saved_highlights_list", null) ?: return emptyList()
        val list = mutableListOf<com.example.data.model.HighlightItem>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val id = obj.optString("id", "")
                val title = obj.optString("title", "")
                if (id.startsWith("hl_") && id.length <= 5 && (title.contains("Viral Hooks") || title.contains("Editing Secret") || title.contains("Algorithm") || title.contains("Audio"))) {
                    continue
                }
                val mediaUrl = obj.optString("mediaUrl", "")
                val thumbnailUrl = obj.optString("thumbnailUrl", "")
                val isVideo = obj.optBoolean("isVideo", false)
                val viewsCount = obj.optLong("viewsCount", 0L)
                val likesCount = obj.optLong("likesCount", 0L)
                val timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                if (id.isNotEmpty() || title.isNotEmpty()) {
                    list.add(com.example.data.model.HighlightItem(id, title, mediaUrl, thumbnailUrl, isVideo, viewsCount, likesCount, timestamp))
                }
            }
        } catch (_: Exception) {}
        return list
    }

    fun saveLikedHighlights(ids: Set<String>) {
        prefs.edit().putStringSet("saved_liked_highlights", ids).apply()
    }

    fun loadLikedHighlights(): Set<String> {
        return prefs.getStringSet("saved_liked_highlights", emptySet()) ?: emptySet()
    }

    fun getInitialSeedPromptPosts(): List<PromptPost> {
        return listOf(
            PromptPost(
                id = "post-seed-1",
                title = "KYA HAAL CHA BHAI",
                createdAt = System.currentTimeMillis() - 3600000L,
                updatedAt = System.currentTimeMillis() - 3600000L,
                blocks = listOf(
                    PromptPostBlock(id = "b1", type = "text", content = "fdhbdfbhabdsn fdbb hr jj gserhhdhtai asdh g"),
                    PromptPostBlock(id = "b2", type = "cctext", content = "low-angle shot on floor level: The heavy wooden front door slowly creaks inward, casting a warm streak of indoor light across the threshold (Action only, no speaking)."),
                    PromptPostBlock(id = "b3", type = "text", content = "Layout ab perfectly spaced aur balanced hai.\nSoftware ke andar 2 Headers aane ka issue Fix"),
                    PromptPostBlock(id = "b4", type = "cctext", content = "wooden entrance door creaks open, and a man places his right foot across the threshold into the house.\n* **Camera Setup:** Extreme low-angle static macro shot placed on the floor, pointing directly at the woode"),
                    PromptPostBlock(id = "b5", type = "header", content = "LOW-ANGLE SHOT ON FLOOR LEVEL"),
                    PromptPostBlock(id = "b6", type = "cctext", content = "wooden entrance door creaks open, and a man places his right foot across the threshold into the house.\n* **Camera Setup:** Extreme low-angle static macro shot placed on the floor, pointing directly at the wooden"),
                    PromptPostBlock(id = "b7", type = "text", content = "header ko hide kar diya gaya hai, jisse duplicate headers ka issue completely resolve ho gaya hai.\nDetail page ke header ko ek single unified bar me acche se align kiya gaya hai:\nLeft me Back Navigation Arrow aur sath me Software Title (1-line truncated)")
                )
            ),
            PromptPost(
                id = "post-seed-2",
                title = "CINEMATIC CYBERPUNK CHASE",
                createdAt = System.currentTimeMillis() - 1800000L,
                updatedAt = System.currentTimeMillis() - 1800000L,
                blocks = listOf(
                    PromptPostBlock(id = "b8", type = "header", content = "NEON ALLEYWAY RUN GEN-3"),
                    PromptPostBlock(id = "b9", type = "text", content = "FPV drone camera following a futuristic rider through rainy neon alleys."),
                    PromptPostBlock(id = "b10", type = "image", content = "https://images.unsplash.com/photo-1508739773434-c26b3d09e071?w=800&auto=format&fit=crop&q=80"),
                    PromptPostBlock(id = "b11", type = "cctext", content = "8k ultra-detailed cyberpunk motorcycle pursuit, neon light reflections on puddle asphalt, rain droplets hitting the camera lens, anamorphic flare, octane render.")
                )
            )
        )
    }

    fun promptPostsToJson(posts: List<PromptPost>): String {
        val array = JSONArray()
        for (post in posts) {
            val obj = JSONObject()
            obj.put("id", post.id)
            obj.put("title", post.title)
            obj.put("createdAt", post.createdAt)
            obj.put("updatedAt", post.updatedAt)
            val blocksArr = JSONArray()
            for (b in post.blocks) {
                val bObj = JSONObject()
                bObj.put("id", b.id)
                bObj.put("type", b.type)
                bObj.put("content", b.content)
                blocksArr.put(bObj)
            }
            obj.put("blocks", blocksArr)
            array.put(obj)
        }
        return array.toString()
    }

    fun jsonToPromptPosts(jsonStr: String): List<PromptPost> {
        if (jsonStr.isBlank() || jsonStr == "[]") return emptyList()
        val list = mutableListOf<PromptPost>()
        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val blocks = mutableListOf<PromptPostBlock>()
                val blocksArr = obj.optJSONArray("blocks")
                if (blocksArr != null) {
                    for (j in 0 until blocksArr.length()) {
                        val bObj = blocksArr.getJSONObject(j)
                        blocks.add(
                            PromptPostBlock(
                                id = bObj.optString("id", ""),
                                type = bObj.optString("type", "text"),
                                content = bObj.optString("content", "")
                            )
                        )
                    }
                }
                list.add(
                    PromptPost(
                        id = obj.optString("id", ""),
                        title = obj.optString("title", ""),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()),
                        blocks = blocks
                    )
                )
            }
        } catch (_: Exception) {}
        return list
    }

    fun savePromptPosts(posts: List<PromptPost>) {
        val json = promptPostsToJson(posts)
        prefs.edit().putString("saved_prompt_posts_json", json).apply()
    }

    fun savePromptPostsJson(jsonStr: String) {
        prefs.edit().putString("saved_prompt_posts_json", jsonStr).apply()
    }

    fun loadPromptPosts(): List<PromptPost> {
        val raw = prefs.getString("saved_prompt_posts_json", null)
        if (raw == null) {
            val seeds = getInitialSeedPromptPosts()
            savePromptPosts(seeds)
            return seeds
        }
        return jsonToPromptPosts(raw)
    }

    fun loadPromptPostsJson(): String {
        val raw = prefs.getString("saved_prompt_posts_json", null)
        if (raw == null) {
            val seeds = getInitialSeedPromptPosts()
            val json = promptPostsToJson(seeds)
            savePromptPostsJson(json)
            return json
        }
        return raw
    }
}
