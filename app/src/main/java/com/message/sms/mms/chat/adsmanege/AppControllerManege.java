package com.message.sms.mms.chat.adsmanege;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;
import com.message.sms.mms.chat.R;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

public class AppControllerManege extends Application {

    public static boolean reso__is_Fast_Start = false;
    public static boolean reso__Is_Splash_Initiated = false;
    public static boolean reso__Is_Screen_Check_Enabled = false;
    private static AppControllerManege instanceManage = new AppControllerManege();
    private int reso__Initialization_Count = 0;
    public static AppControllerManege resoGetInstance() {
        if (instanceManage == null) {
            instanceManage = new AppControllerManege();
        }
        return instanceManage;
    }

    /** The activity on screen; null once it is stopped. */
    private Activity reso__Front_Activity;
    /**
     * True from the moment an app was opened over the launcher (panel / Recents ad started) until the user is back on
     * the launcher. While true, the Recents key shows the Quiz ad even though another app (Settings, the quiz page)
     * is on screen: Android sends the app no event when a Recents card is tapped, so the ad comes with Recents.
     */
    private boolean reso__Outside_Session;

    /** Every screen of the app was stopped with the display on: the user is in another app. */
    private boolean reso__Left_For_Other_App;
    /** A quiz was opened since then: coming back to the launcher is closing the quiz, not leaving an app. */
    private boolean reso__Quiz_Opened;
    private static final long HOME_RETURN_DELAY_MS = 600;

    /** A quiz link or the quiz ad screen is being opened. */
    public static void reso__noteQuiz() {
        AppControllerManege app = resoGetInstance();
        app.reso__Quiz_Handler.removeCallbacks(app.reso__Forget_Quiz); // an older quiz's close must not undo this one
        app.reso__Quiz_Opened = true;
    }

    private final Handler reso__Quiz_Handler = new Handler(Looper.getMainLooper());
    private final Runnable reso__Forget_Quiz = () -> {
        if (reso__Initialization_Count == 0) reso__Quiz_Opened = false;
    };

    /** The quiz ad screen closed: if the user is then in another app (not the launcher), the next return counts again. */
    public static void reso__noteQuizAdClosed() {
        AppControllerManege app = resoGetInstance();
        app.reso__Quiz_Handler.removeCallbacks(app.reso__Forget_Quiz);
        app.reso__Quiz_Handler.postDelayed(app.reso__Forget_Quiz, 1500);
    }

    /**
     * Launcher resumed. Coming from any other app (Back, Home, gesture, app closed): Quiz ad. Waits a moment so that a
     * Home / Recents key ad that already started is not shown twice.
     */
    private void reso__showHomeReturnAd(Activity activity) {
        boolean left = reso__Left_For_Other_App;
        boolean fromOtherApp = left && !reso__Quiz_Opened;
        reso__Left_For_Other_App = false;
        // only a real return uses up the quiz note: a launcher resume right after it opened a quiz (from onCreate, before
        // the quiz page is up) must keep it, else closing that quiz counts as "back from another app" and opens another
        // quiz over the next ad (e.g. the full native after "set as default")
        if (left) reso__Quiz_Opened = false;
        if (!fromOtherApp) return;
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (reso__Front_Activity != activity || activity.isFinishing()
                    || !com.message.sms.mms.chat.Activity.BaseActivity.reso__isExternalAdScreen(activity)) return;
            if (AppControlPreference.getreso__Ads_Free() || !AppControlPreference.getRecent_Quiz_Show()) return;
            Intent home = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
            android.content.pm.ResolveInfo info = getPackageManager()
                    .resolveActivity(home, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY);
            if (info == null || info.activityInfo == null
                    || !getPackageName().equals(info.activityInfo.packageName)) return;
            if (android.os.SystemClock.elapsedRealtime()
                    - com.message.sms.mms.chat.Activity.ExternalAppAdActivity.Companion.getLastStartAt()
                    < 2000) return;
            android.util.Log.d("ExternalAppAd", "back to home from another app: showing quiz ad");
            com.message.sms.mms.chat.Activity.ExternalAppAdActivity.Companion.start(activity, false);
        }, HOME_RETURN_DELAY_MS);
    }

    /**
     * Notification-panel ad for screens that are not BaseActivity: the ad libraries' full-screen ads (Google AdActivity,
     * Facebook AudienceNetworkActivity, ...). ExternalAppAdActivity is left out: the quiz page over it has QuizTabWatcher.
     */
    private final java.util.Map<Activity, com.message.sms.mms.chat.Other.ExternalAppOpenWatcher> reso__Lib_Watchers =
            new java.util.HashMap<>();
    /** The last BaseActivity screen allows the panel ad (not the splash / first-run screens): so does an ad over it. */
    private boolean reso__Lib_Ad_Screen;

    /**
     * System Recents key / gesture while the launcher is on screen: shows the Quiz ad (ExternalAppAdActivity) over it.
     * Same conditions as the notification-panel ad: Quiz ads on, not ads free, this app is the default Home.
     */
    private void registerRecentButtonAds() {
        android.content.BroadcastReceiver receiver = new android.content.BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String reason = intent.getStringExtra("reason");
                boolean recents = "recentapps".equals(reason);
                boolean homeKey = "homekey".equals(reason);
                if (!recents && !homeKey) return;
                // the quiz page hidden by this key gets no panel ad
                com.message.sms.mms.chat.Other.QuizTabWatcher.onSystemKey();
                reso__Recent_Screen_Handler.removeCallbacksAndMessages(null); // a newer key press replaces the last one
                Activity activity = reso__Front_Activity;
                long now = android.os.SystemClock.elapsedRealtime();
                // Home / Recents key: intro screens go back to intro one, the launcher shows the left page
                // the system Home can resume the launcher before this broadcast arrives: an intro screen paused just now counts
                boolean introFront = (activity instanceof com.message.sms.mms.chat.Activity.BaseActivity
                        && !activity.isFinishing()
                        && com.message.sms.mms.chat.Activity.BaseActivity.reso__isIntroScreen(activity))
                        || now - reso__Intro_Left_At < 2000 || reso__In_Intro;
                reso__Key_Back = introFront ? com.message.sms.mms.chat.intro.IntroOneScreen.class : null;
                // Recents key while the ad between "set as default" and intro one is up (also with Settings opened
                // over it from the panel): after the quiz the user goes on to intro one, not to the launcher
                if (recents && !introFront
                        && com.message.sms.mms.chat.Activity.HomeLaunchScreen.Companion.getAdBeforeIntroOne()) {
                    reso__Key_Back = com.message.sms.mms.chat.intro.IntroOneScreen.class;
                }
                // Recent_Screen_Show on: the Recents key opens the Recent screen, on intro 1-13 too, and never the quiz ad
                // directly (the quiz comes with the screen's Close button). Off: the quiz ad below, as before.
                if (recents && AppControlPreference.getRecent_Screen_Show()
                        && reso__canShowRecentScreen(activity, introFront)) {
                    reso__showRecentScreen(now, reso__recentScreenBackTo(activity, introFront));
                    return;
                }
                if (!introFront && activity instanceof com.message.sms.mms.chat.Activity.HomeLaunchScreen
                        && !activity.isFinishing()) {
                    ((com.message.sms.mms.chat.Activity.HomeLaunchScreen) activity).openLeftPage();
                }
                // launcher on screen, or the Recents ad is still open (quiz page in the browser on top of it)
                // any screen of the app counts, except the splash and ad screens
                boolean onLauncher = activity instanceof com.message.sms.mms.chat.Activity.BaseActivity
                        && !(activity instanceof com.message.sms.mms.chat.Activity.SplashActivity)
                        && !activity.isFinishing();
                // Home / Recents on the quiz page show the ad again (also a quiz opened from the launcher itself)
                boolean outside = reso__Outside_Session || reso__Quiz_Opened;
                if (!onLauncher && !outside) { reso__introFallback(introFront, activity, recents); return; }
                // Recents / Home key ads: only while Recent_Quiz_Show is on
                if (AppControlPreference.getreso__Ads_Free() || !AppControlPreference.getRecent_Quiz_Show()) {
                    reso__introFallback(introFront, activity, recents);
                    return;
                }
                Intent home = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
                android.content.pm.ResolveInfo info = getPackageManager()
                        .resolveActivity(home, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY);
                if (info == null || info.activityInfo == null
                        || !getPackageName().equals(info.activityInfo.packageName)) {
                    reso__introFallback(introFront, activity, recents);
                    return;
                }
                // the Home intent came first and has already started the intro quiz
                if (introFront && homeKey && now - reso__Home_Quiz_At < 2000) return;
                QuizAdManege.reso__Open_Link_Outside_At = now; // the quiz link opens outside the app
                android.util.Log.d("ExternalAppAd", (recents ? "recents key" : "home key") + ": showing quiz ad");
                if (introFront) {
                    reso__startIntroKeyAd(now, homeKey); // after the system's Home action, else intro one lands on top of the quiz
                    return;
                }
                com.message.sms.mms.chat.Activity.ExternalAppAdActivity.Companion.start(
                        onLauncher ? activity : AppControllerManege.this, // a visible activity may always start it
                        true, // land on the launcher after the ad: Recents behind it is blank once the ad closes
                        reso__Key_Back, false, now); // same key press as the retry: shown once
                reso__retryKeyAd(now);
            }
        };
        androidx.core.content.ContextCompat.registerReceiver(this, receiver,
                new android.content.IntentFilter(Intent.ACTION_CLOSE_SYSTEM_DIALOGS),
                androidx.core.content.ContextCompat.RECEIVER_EXPORTED);
    }

    private final Handler reso__Recent_Screen_Handler = new Handler(Looper.getMainLooper());
    /** Lets the system's own Recents open first, so the Recent screen comes up above it. */
    private static final long RECENT_SCREEN_DELAY_MS = 350;
    private static final long RECENT_SCREEN_WATCH_MS = 2500;
    /** Time a start gets to show the screen before it is started again. */
    private static final long RECENT_SCREEN_RESTART_GAP_MS = 400;

    /** Default Home only. Covers every case in which the Recents key would show the quiz ad. */
    private boolean reso__canShowRecentScreen(Activity front, boolean introFront) {
        Intent home = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
        android.content.pm.ResolveInfo info = getPackageManager()
                .resolveActivity(home, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY);
        if (info == null || info.activityInfo == null
                || !getPackageName().equals(info.activityInfo.packageName)) return false;
        return introFront || reso__Key_Back != null || reso__Outside_Session || reso__Quiz_Opened
                || (front instanceof com.message.sms.mms.chat.Activity.BaseActivity && !front.isFinishing());
    }

    /** Where the open Recent screen returns to when it is closed; null = the launcher. */
    private Class<?> reso__Recent_Back;

    /** The screen to return to after the Recent screen: same rule as after the Recents key quiz ad. */
    private Class<?> reso__recentScreenBackTo(Activity front, boolean introFront) {
        // pressed again on the Recent screen, or on the quiz page of its Close button: it still returns to the same place
        if (front instanceof com.message.sms.mms.chat.Activity.RecentScreenActivity
                || (front == null && reso__Quiz_Opened
                && com.message.sms.mms.chat.Activity.RecentScreenActivity.isAlive())) {
            return reso__Recent_Back;
        }
        if (introFront) {
            // Recent_Quiz_Show on: intro one; off: the user stays on the intro screen they were on
            Activity intro = reso__Last_Intro == null ? null : reso__Last_Intro.get();
            return AppControlPreference.getRecent_Quiz_Show() || intro == null
                    ? com.message.sms.mms.chat.intro.IntroOneScreen.class : intro.getClass();
        }
        if (reso__Key_Back != null) return reso__Key_Back; // the ad before intro one
        // permission screen, launcher first-run (language) screen: the flow goes on where it was
        if (front instanceof com.message.sms.mms.chat.Activity.PermissionActivity
                || (front instanceof com.message.sms.mms.chat.Activity.HomeLaunchScreen
                && !com.message.sms.mms.chat.Activity.BaseActivity.reso__isExternalAdScreen(front))) {
            return front.getClass();
        }
        return null;
    }

    private void reso__showRecentScreen(long requestedAt, Class<?> backTo) {
        reso__Recent_Back = backTo;
        reso__Key_Ad_Handler.removeCallbacksAndMessages(null); // no late ad of an earlier key press over it
        com.message.sms.mms.chat.Activity.RecentScreenActivity.expect();
        // The system's Recents can still be animating when the screen opens: when it finishes it puts the previous app
        // (Settings, ...) back over the screen. So for a few seconds the screen is brought back if it is not in front.
        Runnable keep = new Runnable() {
            private long startedAt;

            @Override
            public void run() {
                // the user closed it or opened an app from it, or a quiz ad came after this key press
                if (com.message.sms.mms.chat.Activity.RecentScreenActivity.isDismissed()
                        || com.message.sms.mms.chat.Activity.ExternalAppAdActivity.Companion.getLastStartAt()
                        > requestedAt) return;
                long now = android.os.SystemClock.elapsedRealtime();
                if (!com.message.sms.mms.chat.Activity.RecentScreenActivity.isInFront()
                        && now - startedAt >= RECENT_SCREEN_RESTART_GAP_MS && reso__isPhoneFree()) {
                    startedAt = now;
                    com.message.sms.mms.chat.Activity.RecentScreenActivity.start(AppControllerManege.this, backTo);
                }
                if (now - requestedAt < RECENT_SCREEN_WATCH_MS) reso__Recent_Screen_Handler.postDelayed(this, 100);
            }
        };
        reso__Recent_Screen_Handler.postDelayed(keep, RECENT_SCREEN_DELAY_MS);
    }

    /** Screen on, unlocked and no call: otherwise the Recent screen must not come over what is there. */
    private boolean reso__isPhoneFree() {
        android.os.PowerManager power = (android.os.PowerManager) getSystemService(POWER_SERVICE);
        android.app.KeyguardManager keyguard = (android.app.KeyguardManager) getSystemService(KEYGUARD_SERVICE);
        android.media.AudioManager audio = (android.media.AudioManager) getSystemService(AUDIO_SERVICE);
        return power.isInteractive() && !keyguard.isKeyguardLocked()
                && audio.getMode() == android.media.AudioManager.MODE_NORMAL;
    }

    /** Home intent: the user went home, do not bring the Recent screen back over it. */
    public static void reso__stopKeepingRecentScreen() {
        resoGetInstance().reso__Recent_Screen_Handler.removeCallbacksAndMessages(null);
    }

    private static final long KEY_AD_RETRY_MS = 1200;
    private final Handler reso__Key_Ad_Handler = new Handler(Looper.getMainLooper());

    /**
     * A Home gesture can arrive as the Recents key (OPPO): the system's Home animation then lands on top of the ad
     * screen before it is shown. If it never came up, start it once more.
     */
    private void reso__retryKeyAd(long requestedAt) {
        reso__Intro_Ad_At = 0; // not an intro press: closing the quiz must not cancel this retry
        reso__Key_Ad_Handler.removeCallbacksAndMessages(null);
        reso__Key_Ad_Handler.postDelayed(() -> {
            if (com.message.sms.mms.chat.Activity.ExternalAppAdActivity.Companion.getLastShownAt()
                    >= requestedAt) return;
            android.util.Log.d("ExternalAppAd", "key ad did not come up: starting it again");
            QuizAdManege.reso__Open_Link_Outside_At = android.os.SystemClock.elapsedRealtime();
            com.message.sms.mms.chat.Activity.ExternalAppAdActivity.Companion.start(this, true, reso__Key_Back, false, requestedAt);
        }, KEY_AD_RETRY_MS);
    }

    /** elapsedRealtime when a screen of this app was last created or resumed. */
    private long reso__Screen_Changed_At;
    private static final long INTRO_SETTLE_MS = 250;
    private static final long INTRO_WATCH_MS = 3500;
    /** When the intro watch last started the quiz (0 = not yet in this watch). */
    private long reso__Intro_Ad_At;

    /**
     * Home / Recents key on an intro screen: the system's Home action arrives after the key broadcast, sometimes twice
     * (the second one up to ~1 s later), and each opens intro one (through the launcher) on top of whatever is there.
     * So for a few seconds: start the quiz once the screens stop changing, and again if intro comes back over it.
     */
    private void reso__startIntroKeyAd(long requestedAt, boolean homeKey) {
        reso__Key_Ad_Handler.removeCallbacksAndMessages(null);
        reso__Intro_Ad_At = 0;
        reso__Key_Ad_Handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                long now = android.os.SystemClock.elapsedRealtime();
                Activity front = reso__Front_Activity;
                boolean introOnTop = com.message.sms.mms.chat.Activity.BaseActivity.reso__isIntroScreen(front);
                boolean stable = now - Math.max(reso__Screen_Changed_At, requestedAt) >= INTRO_SETTLE_MS;
                // first time: over intro or the system's Recents (not the launcher, it is about to open intro one)
                boolean first = reso__Intro_Ad_At == 0 && (introOnTop || front == null);
                boolean buried = reso__Intro_Ad_At != 0 && introOnTop && reso__Screen_Changed_At > reso__Intro_Ad_At;
                if (stable && (first || buried)) {
                    reso__Intro_Ad_At = now;
                    // Home button: the quiz stays in the quiz screen's own task, so closing it does not drop to the
                    // wallpaper first (seen on Samsung). Recents key: outside, as before.
                    QuizAdManege.reso__Open_Link_Outside_At = homeKey ? 0 : now;
                    android.util.Log.d("ExternalAppAd", "intro: opening quiz" + (buried ? " again (intro was on top)" : ""));
                    com.message.sms.mms.chat.Activity.ExternalAppAdActivity.Companion.start(
                            // see-through: intro one (behind, its intro-looking launcher under it) shows, not a blank screen
                            AppControllerManege.this, true, reso__Key_Back, false);
                }
                if (now - requestedAt < INTRO_WATCH_MS) reso__Key_Ad_Handler.postDelayed(this, 50);
            }
        }, INTRO_SETTLE_MS);
    }

    /** The quiz screen closed itself: if the watch had opened it, the user closed it - do not open it again. */
    public static void reso__introAdClosed() {
        AppControllerManege app = resoGetInstance();
        if (app.reso__Intro_Ad_At != 0) app.reso__Key_Ad_Handler.removeCallbacksAndMessages(null);
    }

    /** elapsedRealtime when the system Home intent itself started the intro quiz. */
    private long reso__Home_Quiz_At;

    /**
     * Home button while in intro 1-13, called from the Home intent: start the quiz right away, so it covers intro one
     * before that is drawn (intro one shows when the quiz is closed). Same conditions as the key ad.
     */
    public static void reso__startHomeIntroQuiz(Context context) {
        AppControllerManege app = resoGetInstance();
        Activity front = app.reso__Front_Activity;
        boolean ownScreen = front instanceof com.message.sms.mms.chat.Activity.BaseActivity
                && !(front instanceof com.message.sms.mms.chat.Activity.SplashActivity)
                && !front.isFinishing();
        if (!ownScreen && !app.reso__Outside_Session && !app.reso__Quiz_Opened) return;
        if (AppControlPreference.getreso__Ads_Free() || !AppControlPreference.getRecent_Quiz_Show()) return;
        app.reso__Key_Ad_Handler.removeCallbacksAndMessages(null); // the key broadcast came first: no second start
        app.reso__Intro_Ad_At = 0;
        app.reso__Home_Quiz_At = android.os.SystemClock.elapsedRealtime();
        QuizAdManege.reso__Open_Link_Outside_At = 0; // the quiz stays in the quiz screen's own task
        android.util.Log.d("ExternalAppAd", "intro: home intent, quiz before intro one");
        com.message.sms.mms.chat.Activity.ExternalAppAdActivity.Companion.start(
                // see-through: intro one shows behind the quiz instead of a blank (white) screen
                context, true, com.message.sms.mms.chat.intro.IntroOneScreen.class, false);
    }

    /**
     * Home button while in intro 1-13: same conditions and bookkeeping as {@link #reso__startHomeIntroQuiz}, but the quiz
     * is opened by intro one itself (same task, no task-switch slide). Returns true when intro one should open it.
     */
    public static boolean reso__prepareHomeIntroQuiz() {
        AppControllerManege app = resoGetInstance();
        // called only when the Home key was pressed on an intro screen of this app (reso__introJustLeft): no other check
        // on the screen in front, which by now may already be stopped
        if (AppControlPreference.getreso__Ads_Free() || !AppControlPreference.getRecent_Quiz_Show()) return false;
        app.reso__Key_Ad_Handler.removeCallbacksAndMessages(null); // the key broadcast came first: no second start
        app.reso__Intro_Ad_At = 0;
        app.reso__Home_Quiz_At = android.os.SystemClock.elapsedRealtime();
        QuizAdManege.reso__Open_Link_Outside_At = 0; // the quiz stays in this app's task
        android.util.Log.d("ExternalAppAd", "intro: home intent, intro one opens the quiz");
        return true;
    }

    /** Intro screen the Home / Recents key should return to (intro one), or null. */
    private Class<?> reso__Key_Back;
    /** elapsedRealtime when an intro screen was last paused (0 = never). */
    private long reso__Intro_Left_At;

    /** True when an intro screen was left a moment ago (Home / Recents key on an intro screen): no left page then. */
    public static boolean reso__introJustLeft() {
        AppControllerManege app = resoGetInstance();
        return app.reso__In_Intro || android.os.SystemClock.elapsedRealtime() - app.reso__Intro_Left_At < 3000;
    }

    /** The user is in the intro flow (intro 1-13), also while Settings or an ad is open over it. */
    private boolean reso__In_Intro;
    private final Runnable reso__Clear_In_Intro = () -> reso__In_Intro = false;

    /** No ad for this key press: still bring intro one to the front when the key was pressed on an intro screen. */
    private void reso__introFallback(boolean introFront, Activity front, boolean recents) {
        if (!introFront) {
            // Recents key on any other screen of the app (not splash / permission): show the launcher's left page
            if (recents && front instanceof com.message.sms.mms.chat.Activity.BaseActivity
                    && !front.isFinishing()
                    && !(front instanceof com.message.sms.mms.chat.Activity.SplashActivity)
                    && !(front instanceof com.message.sms.mms.chat.Activity.PermissionActivity)
                    && !(front instanceof com.message.sms.mms.chat.Activity.HomeLaunchScreen)) {
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    try {
                        startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                                .setPackage(getPackageName()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                    } catch (Exception e) {
                        android.util.Log.d("ExternalAppAd", "left page failed: " + e.getMessage());
                    }
                }, 300);
            }
            return;
        }
        // Recent_Quiz_Show off: Home / Recents leave the intro screen as it is
        if (!AppControlPreference.getRecent_Quiz_Show()) return;
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            try {
                startActivity(new Intent(this, com.message.sms.mms.chat.intro.IntroOneScreen.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP));
            } catch (Exception e) {
                android.util.Log.d("ExternalAppAd", "intro one failed: " + e.getMessage());
            }
        }, 300);
    }

    /** The intro screen resumed last. */
    private java.lang.ref.WeakReference<Activity> reso__Last_Intro;

    /** The intro screen a quiz page is open over, or null when the user is not in intro 1-13. */
    public static Class<?> reso__introUnderQuiz() {
        AppControllerManege app = resoGetInstance();
        Activity intro = app.reso__Last_Intro == null ? null : app.reso__Last_Intro.get();
        return app.reso__In_Intro && intro != null ? intro.getClass() : null;
    }

    /**
     * Home button on an intro screen with Recent_Quiz_Show off, called from the Home intent (the launcher has just come
     * over that screen): bring the same intro screen back.
     */
    public static void reso__stayOnIntro(Activity home) {
        AppControllerManege app = resoGetInstance();
        Activity intro = app.reso__Last_Intro == null ? null : app.reso__Last_Intro.get();
        if (intro == null) return;
        if (!intro.isFinishing() && !intro.isDestroyed()) {
            // under the launcher in the same task: the launcher just finishes (or was started over it)
            if (intro.getTaskId() == home.getTaskId() && !home.isTaskRoot()) return;
            android.app.ActivityManager am = (android.app.ActivityManager) app.getSystemService(ACTIVITY_SERVICE);
            if (intro.getTaskId() != home.getTaskId() && am != null) {
                for (android.app.ActivityManager.AppTask task : am.getAppTasks()) {
                    if (task.getTaskInfo().id == intro.getTaskId()) {
                        task.moveToFront();
                        return;
                    }
                }
            }
        }
        // the system cleared it for the Home action: open the same intro screen again
        home.startActivity(new Intent(home, intro.getClass()).addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION));
    }

    /** True while any screen of this app (ads included) is started. */
    public static boolean hasStartedActivity() {
        return resoGetInstance().reso__Initialization_Count > 0;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        com.message.sms.mms.chat.RecentsPolicy.register(this);
        instanceManage = this;
        setAppOpenAds();
        registerRecentButtonAds();
        com.message.sms.mms.chat.Other.QuizTimerAd.INSTANCE.start(this);
        com.message.sms.mms.chat.Other.QuizTabWatcher.start(this);
    }
    private void setAppOpenAds() {

        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {

            @Override
            public void onActivityCreated(Activity activity, Bundle bundle) {
                reso__Screen_Changed_At = android.os.SystemClock.elapsedRealtime();
            }

            @Override
            public void onActivityStarted(Activity activity) {

                reso__Is_Screen_Check_Enabled = true;
                if (activity instanceof com.message.sms.mms.chat.Activity.ExternalAppAdActivity) {
                    reso__Outside_Session = true;
                }

                // no developer / VPN dialog over the app the user just opened
                if (!(activity instanceof com.message.sms.mms.chat.Activity.ExternalAppAdActivity)
                        && !AppControlPreference.getreso__Coming_Soon()) {
                    if (reso__Is_Splash_Initiated) {
                        if (reso__Initialization_Count == 0) {
                            if (!reso__is_Fast_Start) {
                                if (DevelSystemViewAd.reso__Is_Debuggle(activity)) {

                                    if (DevelSystemViewAd.reso__Developer_Option_Dialog != null) {
                                        if (DevelSystemViewAd.reso__Developer_Option_Dialog.isShowing()) {
                                            return;
                                        }
                                    }
                                    DevelSystemViewAd.reso__Dev_Dialog(activity);
                                    DevelSystemViewAd.reso__Debug_Check(new DevelSystemViewAd.no_debug() {
                                        @Override
                                        public void no_debug() {
                                            DevelSystemViewAd.reso__Developer_Option_Dialog.dismiss();
                                        }
                                    });
                                } else if (DevelSystemViewAd.Is_VPN_Checker(activity)) {
                                    if (DevelSystemViewAd.reso__Vpn_Checker_Dialog != null) {
                                        if (DevelSystemViewAd.reso__Vpn_Checker_Dialog.isShowing()) {
                                            return;
                                        }
                                    }
                                    DevelSystemViewAd.reso__VpnConnectionDialog(activity);
                                    DevelSystemViewAd.reso__Vpn_Checker(new DevelSystemViewAd.vpn_Checker() {
                                        @Override
                                        public void vpn_Checker() {
                                            DevelSystemViewAd.reso__Vpn_Checker_Dialog.dismiss();
                                        }
                                    });


                                }
                            } else {
                                if (!InterstitialAdScreen.reso__Is_Ads_Show_Enabled) {

                                    if (InterstitialAdScreen.reso__Is_Ads_Show_Enabled) {
                                        InterstitialAdScreen.reso__Ads_Show_Check(true);

                                    } else {
                                        reso__is_Fast_Start = false;
                                    }
                                } else {

                                    InterstitialAdScreen.reso__Ads_Show_Check(true);
                                }
                            }
                        }
                    }
                }
                reso__Initialization_Count++;

            }

            @Override
            public void onActivityResumed(Activity activity) {
                reso__Screen_Changed_At = android.os.SystemClock.elapsedRealtime();
                reso__Front_Activity = activity;
                // the user is in the intro flow (also while Settings / an ad is open over it) until a launcher or other screen shows
                if (com.message.sms.mms.chat.Activity.BaseActivity.reso__isIntroScreen(activity)) {
                    reso__Quiz_Handler.removeCallbacks(reso__Clear_In_Intro);
                    reso__In_Intro = true;
                    reso__Last_Intro = new java.lang.ref.WeakReference<>(activity);
                } else if (activity instanceof com.message.sms.mms.chat.Activity.HomeLaunchScreen) {
                    // the Home key pressed in Settings / over a quiz page lands here just before its broadcast: keep the
                    // intro flag for that moment only, otherwise a later Home key on the launcher would open intro one
                    reso__Quiz_Handler.removeCallbacks(reso__Clear_In_Intro);
                    if (!reso__Left_For_Other_App && !reso__Outside_Session) reso__In_Intro = false;
                    else reso__Quiz_Handler.postDelayed(reso__Clear_In_Intro, 2500);
                } else if (activity instanceof com.message.sms.mms.chat.Activity.BaseActivity
                        && !(activity instanceof com.message.sms.mms.chat.Activity.SplashActivity)
                        // over an intro screen the user is still in the intro flow
                        && !(activity instanceof com.message.sms.mms.chat.Activity.RecentScreenActivity)) {
                    reso__In_Intro = false;
                }
                // the Recent screen is a screen of this app: closing it is not "back from another app" (no second quiz)
                if (activity instanceof com.message.sms.mms.chat.Activity.RecentScreenActivity) {
                    reso__Left_For_Other_App = false;
                    reso__Quiz_Opened = false;
                }
                // back on the launcher: the next Recents / Home press is handled by the launcher rule
                if (activity instanceof com.message.sms.mms.chat.Activity.HomeLaunchScreen) {
                    reso__Outside_Session = false;
                    reso__showHomeReturnAd(activity);
                }
                com.message.sms.mms.chat.Other.QuizTabWatcher.onOwnScreenResumed();
                if (activity instanceof com.message.sms.mms.chat.Activity.BaseActivity) {
                    reso__Lib_Ad_Screen = com.message.sms.mms.chat.Activity.BaseActivity
                            .reso__isExternalAdScreen(activity);
                } else if (!(activity instanceof com.message.sms.mms.chat.Activity.ExternalAppAdActivity)
                        && !(activity instanceof com.message.sms.mms.chat.Activity.SplashActivity)
                        && !(activity instanceof com.message.sms.mms.chat.activities.MessagesPopActivity)) {
                    // the splash is not a BaseActivity in this app: it never triggers the panel ad
                    com.message.sms.mms.chat.Other.ExternalAppOpenWatcher watcher = reso__Lib_Watchers.get(activity);
                    if (watcher == null) {
                        watcher = new com.message.sms.mms.chat.Other.ExternalAppOpenWatcher(activity);
                        reso__Lib_Watchers.put(activity, watcher);
                        activity.getWindow().getDecorView().getViewTreeObserver()
                                .addOnWindowFocusChangeListener(watcher::onWindowFocusChanged);
                    }
                    watcher.onResume();
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                if (com.message.sms.mms.chat.Activity.BaseActivity.reso__isIntroScreen(activity)) {
                    reso__Intro_Left_At = android.os.SystemClock.elapsedRealtime();
                }
                com.message.sms.mms.chat.Other.ExternalAppOpenWatcher watcher = reso__Lib_Watchers.get(activity);
                if (watcher != null) watcher.onPause();
            }

            @Override
            public void onActivityStopped(Activity activity) {
                if (reso__Front_Activity == activity) reso__Front_Activity = null;

                reso__Initialization_Count--;
                if (reso__Initialization_Count == 0 && !activity.isChangingConfigurations()) {
                    // not for screen off / lock: only when the user went to another app
                    android.os.PowerManager power = (android.os.PowerManager) getSystemService(POWER_SERVICE);
                    android.app.KeyguardManager keyguard = (android.app.KeyguardManager) getSystemService(KEYGUARD_SERVICE);
                    if (power.isInteractive() && !keyguard.isKeyguardLocked()) reso__Left_For_Other_App = true;
                }

                com.message.sms.mms.chat.Other.ExternalAppOpenWatcher watcher = reso__Lib_Watchers.get(activity);
                if (watcher != null) watcher.onStop(reso__Lib_Ad_Screen);
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle bundle) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
                com.message.sms.mms.chat.Other.ExternalAppOpenWatcher watcher = reso__Lib_Watchers.remove(activity);
                if (watcher != null) watcher.onDestroy();
            }
        });

    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);

    }

}