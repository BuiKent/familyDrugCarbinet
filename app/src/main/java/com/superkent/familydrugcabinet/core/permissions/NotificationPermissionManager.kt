package com.superkent.familydrugcabinet.core.permissions

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationManagerCompat

/**
 * Manages notification permission state using system as single source of truth.
 * 
 * Pattern from SmartRecorderNotes:
 * - Use NotificationManagerCompat.areNotificationsEnabled() for state
 * - Permission dialog can only GRANT permission
 * - System settings required to REVOKE permission
 */
class NotificationPermissionManager private constructor() {
    
    companion object {
        private const val TAG = "NotificationPermission"
        
        @Volatile
        private var INSTANCE: NotificationPermissionManager? = null
        
        fun getInstance(): NotificationPermissionManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: NotificationPermissionManager().also { INSTANCE = it }
            }
        }
    }
    
    /**
     * Check if notifications are enabled in system settings.
     * This is the single source of truth for notification permission state.
     * 
     * @return true if notifications are enabled, false otherwise
     */
    fun areNotificationsEnabled(context: Context): Boolean {
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
    
    /**
     * Open system notification settings for this app.
     * Used when user wants to disable notifications (permission dialog cannot disable).
     * 
     * Android 8.0+: Opens app notification settings directly
     * Android < 8.0: Opens app details page
     */
    fun openSystemSettings(context: Context) {
        Log.d(TAG, "Opening system notification settings")
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}
