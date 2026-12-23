package com.message.sms.mms.chat.Other

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable

/** One entry of the launcher's own Recent screen. */
class RecentApp(val packageName: String, val label: String, val icon: Drawable)

/**
 * Apps opened from this launcher, newest first. Android gives a Home app no list of other apps' tasks without the
 * usage access permission, so the launcher records the apps it starts itself ([record], called from BaseActivity).
 */
object RecentAppsStore {

    private const val PREFS = "launcher_recent_apps"
    private const val KEY = "packages"
    private const val MAX_APPS = 20

    /** Called for every start from a screen of this app: only launches of other apps are kept. */
    @JvmStatic
    fun record(context: Context, intent: Intent?) {
        if (intent == null || intent.action != Intent.ACTION_MAIN) return
        // what PackageManager.getLaunchIntentForPackage returns
        if (!intent.hasCategory(Intent.CATEGORY_LAUNCHER) && !intent.hasCategory(Intent.CATEGORY_INFO)) return
        val pkg = intent.component?.packageName ?: intent.`package` ?: return
        if (pkg == context.packageName) return
        write(context, (listOf(pkg) + (read(context) - pkg)).take(MAX_APPS))
    }

    /** Loads names and icons: call off the main thread. Uninstalled apps are left out. */
    fun load(context: Context): List<RecentApp> {
        val pm = context.packageManager
        return read(context).mapNotNull { pkg ->
            try {
                if (pm.getLaunchIntentForPackage(pkg) == null) return@mapNotNull null
                val info = pm.getApplicationInfo(pkg, 0)
                RecentApp(pkg, pm.getApplicationLabel(info).toString(), pm.getApplicationIcon(info))
            } catch (_: Exception) {
                null
            }
        }
    }

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun read(context: Context): List<String> =
        prefs(context).getString(KEY, null).orEmpty().split(",").filter { it.isNotEmpty() }

    private fun write(context: Context, packages: List<String>) {
        prefs(context).edit().putString(KEY, packages.joinToString(",")).apply()
    }
}
