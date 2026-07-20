package com.example.data.admin

import androidx.room.Entity
import androidx.room.PrimaryKey
import retrofit2.http.*

// ==========================================
// 1. ROLE-BASED ACCESS CONTROL (RBAC) MODEL
// ==========================================
enum class AdminRole {
    SUPER_ADMIN,  // Full access including user management, system settings, and destructive actions
    ADMIN,        // Manage funds, NAVs, AMCs, Categories, News, Advertisements, and Educational Content
    EDITOR        // View all, suggest updates, write news, edit Educational Content, draft notifications
}

data class AdminUser(
    val id: String,
    val username: String,
    val email: String,
    val role: AdminRole,
    val isMultiFactorEnabled: Boolean = true,
    val authorizedIpRange: String = "0.0.0.0/0"
)

// ==========================================
// 2. COMPLETE AUDIT LOG ENTITY
// ==========================================
@Entity(tableName = "admin_audit_logs")
data class AdminAuditLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val adminId: String,
    val adminUsername: String,
    val adminRole: String,
    val actionType: String, // CREATE, UPDATE, DELETE, SECURITY_ALERT, AUTHORIZE
    val targetEntity: String, // MUTUAL_FUNDS, NAV, AMC, ADVERTISEMENT, USER_SETTING, EDUCATION
    val targetEntityId: String,
    val beforeState: String, // JSON payload representing state before modification
    val afterState: String,  // JSON payload representing state after modification
    val ipAddress: String = "192.168.1.100 (Secure Session)",
    val clientUserAgent: String = "Admin Console v1.2.0 (Android Native App)"
)

// ==========================================
// 3. INTERNAL MANAGEMENT SCHEMA SCHEDULERS
// ==========================================

// Educational Material for investor awareness
@Entity(tableName = "admin_educational_content")
data class EducationalContent(
    @PrimaryKey val id: String,
    val title: String,
    val category: String, // Shariah Compliance, Mutual Fund Basics, Tax Savings, Compound Interest
    val content: String,
    val readTimeMinutes: Int,
    val author: String,
    val lastUpdated: Long = System.currentTimeMillis()
)

// In-app interactive banners/advertisements (Future monetization / partner cross-promotions)
@Entity(tableName = "admin_advertisements")
data class AdvertisementCampaign(
    @PrimaryKey val id: String,
    val title: String,
    val bannerImageUrl: String,
    val clickRedirectUrl: String,
    val targetCategory: String, // Equity, Islamic, Balanced
    val startDate: Long,
    val endDate: Long,
    val isActive: Boolean = true,
    val impressionsCount: Int = 0,
    val clicksCount: Int = 0
)

// App Configurations & Security Settings
data class AppSystemSettings(
    val maintenanceMode: Boolean = false,
    val minRequiredVersion: String = "1.0.0",
    val playStoreListingUrl: String = "https://play.google.com/store/apps/details?id=com.smartcompare.pakistanmutualfundpro",
    val geminiModelVersion: String = "gemini-3.5-flash",
    val forceShariahDefault: Boolean = true,
    val secureApiBackupEndpoint: String = "https://api.pakistanmutualfundpro.com/v1/secure/backup",
    val backupFrequencyHours: Int = 24
)

// Future-ready Notification payload model
data class SystemNotificationPayload(
    val title: String,
    val message: String,
    val topic: String = "all_users", // "all_users", "islamic_investors", "equity_traders"
    val scheduledTime: Long = System.currentTimeMillis(),
    val senderId: String
)

// ==========================================
// 4. REST API CONTRACT FOR CLOUD INTEGRATION
// ==========================================
/**
 * Fully fleshed out Retrofit interface representing the secure Cloud API.
 * This is ready for instant activation upon deploying the companion secure node.js or Java Spring boot backend.
 */
interface FutureAdminApiService {

    @POST("v1/auth/login")
    suspend fun authenticateAdmin(
        @Body credentials: Map<String, String>
    ): Map<String, Any> // Returns JWT token and User Roles

    // Mutual Fund Administration
    @GET("v1/funds")
    suspend fun getAllFunds(
        @Header("Authorization") token: String
    ): List<Map<String, Any>>

    @POST("v1/funds")
    suspend fun createFund(
        @Header("Authorization") token: String,
        @Body fundData: Map<String, Any>
    ): Map<String, Any>

    @PUT("v1/funds/{id}")
    suspend fun updateFund(
        @Header("Authorization") token: String,
        @Path("id") id: String,
        @Body fundData: Map<String, Any>
    ): Map<String, Any>

    @POST("v1/funds/{id}/nav")
    suspend fun updateNAV(
        @Header("Authorization") token: String,
        @Path("id") id: String,
        @Body navUpdatePayload: Map<String, Any> // Includes previous NAV, new NAV, and timestamp
    ): Map<String, Any>

    // Audit and Operations
    @GET("v1/audit-logs")
    suspend fun fetchAuditLogs(
        @Header("Authorization") token: String,
        @Query("limit") limit: Int = 100,
        @Query("roleFilter") roleFilter: String? = null
    ): List<Map<String, Any>>

    // Educational & Ads Administration
    @POST("v1/educational-content")
    suspend fun publishEducationalContent(
        @Header("Authorization") token: String,
        @Body content: Map<String, Any>
    ): Map<String, Any>

    @POST("v1/advertisements")
    suspend fun setupAdCampaign(
        @Header("Authorization") token: String,
        @Body adConfig: Map<String, Any>
    ): Map<String, Any>

    // System Settings Control
    @PUT("v1/settings")
    suspend fun updateAppSystemSettings(
        @Header("Authorization") token: String,
        @Body settings: Map<String, Any>
    ): Map<String, Any>
}

// ==========================================
// 5. SECURE FIREBASE CLOUD FIRESTORE WRAPPER
// ==========================================
/**
 * Fully documented reference structure for secure Firebase Realtime Database
 * and Cloud Firestore integration for real-time synchronization.
 */
class FirebaseSyncManager {
    companion object {
        const val COLLECTION_MUTUAL_FUNDS = "mutual_funds"
        const val COLLECTION_AMCS = "amcs"
        const val COLLECTION_AUDIT_LOGS = "audit_logs"
        const val COLLECTION_SYSTEM_SETTINGS = "system_settings"
        const val COLLECTION_NOTIFICATIONS = "notifications"
        const val COLLECTION_ADVERTISEMENTS = "advertisements"
        const val COLLECTION_EDUCATIONAL_CONTENT = "educational_content"
        const val COLLECTION_USERS = "users"

        fun getFirestoreStructureDescription(): String {
            return """
                Firestore Root:
                ├── /users/ (User profiles, portfolios, and notifications tokens)
                ├── /system_settings/ (Configuration variables and dynamic feature flags)
                ├── /mutual_funds/ (Mutual Fund entities with real-time NAV)
                │    └── {fund_id}/historical_nav_collection/ (Nested historical values)
                ├── /amcs/ (AMC contact, ratings, and active funds count)
                ├── /advertisements/ (Partner visual ad assets, redirect links, and tracking impressions)
                ├── /educational_content/ (Dynamic financial guides, tax tips, shariah compliance facts)
                ├── /audit_logs/ (Chronological immutable record of administrator actions)
                └── /notifications/ (FCM trigger payloads for market announcements)
            """.trimIndent()
        }
    }
}
