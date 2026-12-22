package com.glassdeck.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    suspend fun loadInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = pm.queryIntentActivities(intent, 0)
        val selfPkg = context.packageName

        resolveInfos
            .filter { it.activityInfo.packageName != selfPkg }
            .distinctBy { "${it.activityInfo.packageName}/${it.activityInfo.name}" }
            .map { info ->
                val appInfo = info.activityInfo.applicationInfo
                val label = info.loadLabel(pm).toString().ifBlank { info.activityInfo.packageName }
                AppInfo(
                    packageName = info.activityInfo.packageName,
                    activityName = info.activityInfo.name,
                    label = label,
                    defaultCategory = inferCategory(appInfo, label, info.activityInfo.packageName),
                    icon = info.loadIcon(pm)
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    fun launchApp(app: AppInfo): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(app.packageName, app.activityName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            try {
                val fallback = context.packageManager.getLaunchIntentForPackage(app.packageName)
                if (fallback != null) {
                    fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(fallback)
                    true
                } else {
                    false
                }
            } catch (_: Exception) {
                false
            }
        }
    }

    fun openAppInfo(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { context.startActivity(intent) }
    }

    fun uninstallApp(packageName: String) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { context.startActivity(intent) }
    }

    private fun inferCategory(appInfo: ApplicationInfo, label: String, pkg: String): String {
        val key = "$label $pkg".lowercase()
        when (appInfo.category) {
            ApplicationInfo.CATEGORY_SOCIAL -> return "Social"
            ApplicationInfo.CATEGORY_AUDIO,
            ApplicationInfo.CATEGORY_VIDEO,
            ApplicationInfo.CATEGORY_IMAGE,
            ApplicationInfo.CATEGORY_GAME -> return "Media"
            ApplicationInfo.CATEGORY_PRODUCTIVITY,
            ApplicationInfo.CATEGORY_NEWS -> return "Work"
            ApplicationInfo.CATEGORY_MAPS -> return "Tools"
        }

        return when {
            listOf("whatsapp", "telegram", "instagram", "message", "phone", "dialer", "contact", "discord", "signal", "snapchat", "social", "x.", "reddit").any { it in key } -> "Social"
            listOf("mail", "gmail", "calendar", "doc", "sheet", "slide", "note", "keep", "slack", "teams", "zoom", "drive", "notion", "task", "todo", "office", "outlook").any { it in key } -> "Work"
            listOf("music", "spotify", "youtube", "netflix", "video", "photo", "camera", "gallery", "podcast", "media", "vlc", "prime", "disney").any { it in key } -> "Media"
            listOf("bank", "pay", "wallet", "upi", "finance", "money", "invest", "gpay", "phonepe", "paytm").any { it in key } -> "Finance"
            else -> "Tools"
        }
    }
}
