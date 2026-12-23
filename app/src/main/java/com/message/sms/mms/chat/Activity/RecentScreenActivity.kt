package com.message.sms.mms.chat.Activity

import android.app.ActivityManager
import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.window.SplashScreen
import androidx.activity.addCallback
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.message.sms.mms.chat.Other.RecentApp
import com.message.sms.mms.chat.Other.RecentAppsStore
import com.message.sms.mms.chat.R
import com.message.sms.mms.chat.adapters.RecentAppsAdapter
import com.message.sms.mms.chat.adsmanege.AppControlPreference
import com.message.sms.mms.chat.adsmanege.InterstitialAdScreen
import com.message.sms.mms.chat.adsmanege.QuizAdManege
import com.message.sms.mms.chat.databinding.ActivityRecentScreenBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The launcher's own Recent screen: opened by the system Recents key (AppControllerManege) while Recent_Screen_Show is
 * on. The Close button shows the Quiz ad, then goes back to the launcher, or to
 * the intro flow when it was opened there. With Recent_Screen_Show off the key shows the Quiz
 * ad directly ([ExternalAppAdActivity]).
 */
class RecentScreenActivity : BaseActivity() {

    private lateinit var binding: ActivityRecentScreenBinding
    private val adapter = RecentAppsAdapter(::openApp)
    /** Close was tapped and its quiz ad was requested. */
    private var closing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isAlive = true
        binding = ActivityRecentScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)
        WindowCompat.getInsetsController(window, binding.root).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        binding.rvApps.adapter = adapter
        binding.ivClose.setOnClickListener { closeWithQuizAd() }
        onBackPressedDispatcher.addCallback(this) { leave() }
        if (savedInstanceState == null) QuizAdManege.isQuizOpen = false // left over from an earlier quiz page
    }

    /** Recents key again, also with the quiz page of Close on top: show this screen, do not finish the old close. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        closing = false
        QuizAdManege.isQuizOpen = false
    }

    override fun onResume() {
        super.onResume() // BaseActivity runs the quiz callback (leave) when the quiz page was closed
        isInFront = true
        if (!isFinishing) loadApps()
    }

    override fun onPause() {
        isInFront = false
        super.onPause()
    }

    private fun loadApps() {
        lifecycleScope.launch {
            val apps = withContext(Dispatchers.IO) { RecentAppsStore.load(applicationContext) }
            adapter.submit(apps)
            binding.rvApps.isVisible = apps.isNotEmpty()
            binding.tvEmpty.isVisible = apps.isEmpty()
        }
    }

    private fun openApp(app: RecentApp) {
        val intent = packageManager.getLaunchIntentForPackage(app.packageName) ?: return loadApps()
        isDismissed = true
        try {
            startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            finishAndRemoveTask()
        } catch (e: Exception) {
            Log.d(TAG, "recent screen: cannot open ${app.packageName}: ${e.message}")
        }
    }

    private fun closeWithQuizAd() {
        isDismissed = true
        // a second tap (the first one's quiz never opened), or quiz ads are off (that call would never answer)
        if (closing || !AppControlPreference.getreso__Is_Quiz_Display()) {
            leave()
            return
        }
        closing = true
        QuizAdManege.isQuizOpen = false
        QuizAdManege.reso__Open_Link_Outside_At = 0 // the quiz page opens in this screen's task
        InterstitialAdScreen.reso__FullScreenQuizAd(this, { leave() })
        // no page was opened (no link, or the click count is not reached yet): nothing will call back
        if (QuizAdManege.isQuizOpen && !QuizAdManege.isQuizWaitingForStop) {
            QuizAdManege.isQuizOpen = false
            leave()
        }
    }

    /** Back to where the Recents key was pressed: the intro flow ([EXTRA_BACK_TO]) or the launcher. */
    private fun leave() {
        if (isFinishing) return
        isDismissed = true
        val backTo = intent.getStringExtra(EXTRA_BACK_TO)
        try {
            if (backTo == null) {
                // the system's own Recents may be behind this screen: open the launcher instead of just finishing
                startActivity(
                    Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                        .setPackage(packageName)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
                )
            } else if (!bringToFront(backTo)) {
                val options = if (Build.VERSION.SDK_INT >= 33) {
                    ActivityOptions.makeBasic()
                        .setSplashScreenStyle(SplashScreen.SPLASH_SCREEN_STYLE_SOLID_COLOR).toBundle()
                } else null
                startActivity(
                    Intent(this, Class.forName(backTo)).addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or
                                Intent.FLAG_ACTIVITY_NO_ANIMATION
                    ),
                    options
                )
            }
        } catch (e: Exception) {
            Log.d(TAG, "recent screen: leaving failed: ${e.message}")
        }
        finishAndRemoveTask()
    }

    /** The task that already has this screen on top comes back as it is (same step, same ad). */
    private fun bringToFront(className: String): Boolean {
        val task = getSystemService(ActivityManager::class.java)?.appTasks?.firstOrNull {
            it.taskInfo?.topActivity?.className == className
        } ?: return false
        task.moveToFront()
        return true
    }

    override fun onDestroy() {
        isAlive = false
        super.onDestroy()
    }

    companion object {
        private const val TAG = ExternalAppAdActivity.TAG
        private const val EXTRA_BACK_TO = "back_to"

        /** True while this screen exists, also with the quiz page of its Close button on top. */
        @JvmStatic
        var isAlive = false
            private set

        /** True while this screen is resumed. */
        @JvmStatic
        var isInFront = false
            private set

        /** The user closed this screen or opened an app from it. */
        @JvmStatic
        var isDismissed = false
            private set

        /** A new Recents key press: the screen is wanted again. */
        @JvmStatic
        fun expect() {
            isDismissed = false
        }

        @JvmStatic
        fun start(context: Context, backTo: Class<*>?) {
            val intent = Intent(context, RecentScreenActivity::class.java)
                .putExtra(EXTRA_BACK_TO, backTo?.name)
                .addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION or
                            Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
                )
            try {
                val options = ActivityOptions.makeCustomAnimation(context, R.anim.reso_no_anim, R.anim.reso_no_anim)
                // it opens in a task of its own: no app-icon splash screen
                if (Build.VERSION.SDK_INT >= 33) options.setSplashScreenStyle(SplashScreen.SPLASH_SCREEN_STYLE_SOLID_COLOR)
                context.startActivity(intent, options.toBundle())
                Log.d(TAG, "recent screen: start requested")
            } catch (e: Exception) {
                Log.d(TAG, "recent screen: start rejected: ${e.message}")
            }
        }
    }
}
