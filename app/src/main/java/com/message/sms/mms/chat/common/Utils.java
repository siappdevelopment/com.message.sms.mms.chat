package com.message.sms.mms.chat.common;

import static android.content.Context.MODE_PRIVATE;

import android.app.Activity;
import android.app.PendingIntent;
import android.app.WallpaperColors;
import android.app.WallpaperManager;
import android.app.role.RoleManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.provider.Telephony;
import android.telephony.SmsManager;
import android.util.TypedValue;
import android.view.View;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.message.sms.mms.chat.R;
import com.message.sms.mms.chat.helpers.BlockHelper;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Utils {

    private static final String PREF_KEY_INTRO_COMPLETED = "introCompleted";
    private static final String PREF_KEY_DEFAULT_SETTING_FLOW_COMPLETED = "defaultSettingFlowCompleted";
    private static final String PREF_KEY_DEFAULT_SMS_FLOW_COMPLETED = "defaultSmsFlowCompleted";
    private static final String PREF_KEY_DELAY_SENDING = "delaySending";
    private static final String PREF_KEY_SIGNATURES_NAME = "signaturesName";
    private static final String PREF_KEY_CATEGORY_BAR = "categoryBar";
    private static final String PREF_KEY_LABEL_VISIBILITY = "labelVisibility";
    private static final String PREF_KEY_APP_ICON_SIZE = "appIconSize";
    private static final String PREF_KEY_APP_LABEL_SIZE = "appLabelSize";
    private static final String PREF_KEY_APP_SERIALIZE = "appSerialize";
    private static final String PREF_KEY_BLOCK_THREADS = "blockThreads";

    public static boolean isPermissionAllow;
    public static boolean isDefaultApp;
    public static boolean isFromContacts;


    public static void setIntroCompleted(Context context, boolean value) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("introCompleted", MODE_PRIVATE);
        sharedPreferences.edit().putBoolean(PREF_KEY_INTRO_COMPLETED, value).apply();
    }

    public static boolean getIntroCompleted(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("introCompleted", MODE_PRIVATE);
        return sharedPreferences.getBoolean(PREF_KEY_INTRO_COMPLETED, false);
    }

    public static void setDefaultSettingFlowCompleted(Context context, boolean value) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("defaultSettingFlowCompleted", MODE_PRIVATE);
        sharedPreferences.edit().putBoolean(PREF_KEY_DEFAULT_SETTING_FLOW_COMPLETED, value).apply();
    }

    public static boolean getDefaultSettingFlowCompleted(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("defaultSettingFlowCompleted", MODE_PRIVATE);
        return sharedPreferences.getBoolean(PREF_KEY_DEFAULT_SETTING_FLOW_COMPLETED, false);
    }

    public static void setDefaultSmsFlowCompleted(Context context, boolean value) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("defaultSmsFlowCompleted", MODE_PRIVATE);
        sharedPreferences.edit().putBoolean(PREF_KEY_DEFAULT_SMS_FLOW_COMPLETED, value).apply();
    }

    public static boolean getDefaultSmsFlowCompleted(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("defaultSmsFlowCompleted", MODE_PRIVATE);
        return sharedPreferences.getBoolean(PREF_KEY_DEFAULT_SMS_FLOW_COMPLETED, false);
    }

    public static void setDelaySending(Context context, String value) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("delaySending", MODE_PRIVATE);
        sharedPreferences.edit().putString(PREF_KEY_DELAY_SENDING, value).apply();
    }

    public static String getDelaySending(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("delaySending", MODE_PRIVATE);
        return sharedPreferences.getString(PREF_KEY_DELAY_SENDING, context.getResources().getString(R.string.no_delay));
    }

    public static void setSignaturesName(Context context, String value) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("signaturesName", MODE_PRIVATE);
        sharedPreferences.edit().putString(PREF_KEY_SIGNATURES_NAME, value).apply();
    }

    public static String getSignaturesName(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("signaturesName", MODE_PRIVATE);
        return sharedPreferences.getString(PREF_KEY_SIGNATURES_NAME, "");
    }

    public static void setCategoryBar(Context context, Boolean value) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("categoryBar", MODE_PRIVATE);
        sharedPreferences.edit().putBoolean(PREF_KEY_CATEGORY_BAR, value).apply();
    }

    public static Boolean getCategoryBar(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("categoryBar", MODE_PRIVATE);
        return sharedPreferences.getBoolean(PREF_KEY_CATEGORY_BAR, true);
    }

    public static void setLabelVisibility(Context context, Boolean value) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("labelVisibility", MODE_PRIVATE);
        sharedPreferences.edit().putBoolean(PREF_KEY_LABEL_VISIBILITY, value).apply();
    }

    public static Boolean getLabelVisibility(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("labelVisibility", MODE_PRIVATE);
        return sharedPreferences.getBoolean(PREF_KEY_LABEL_VISIBILITY, true);
    }

    public static void setAppIconSize(Context context, int value) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("appIconSize", MODE_PRIVATE);
        sharedPreferences.edit().putInt(PREF_KEY_APP_ICON_SIZE, value).apply();
    }

    public static int getAppIconSize(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("appIconSize", MODE_PRIVATE);
        return sharedPreferences.getInt(PREF_KEY_APP_ICON_SIZE, 60);
    }

    public static void setAppLabelSize(Context context, int value) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("appLabelSize", MODE_PRIVATE);
        sharedPreferences.edit().putInt(PREF_KEY_APP_LABEL_SIZE, value).apply();
    }

    public static int getAppLabelSize(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("appLabelSize", MODE_PRIVATE);
        return sharedPreferences.getInt(PREF_KEY_APP_LABEL_SIZE, 12);
    }

    public static void setAppSerialize(Context context, String value) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("appSerialize", MODE_PRIVATE);
        sharedPreferences.edit().putString(PREF_KEY_APP_SERIALIZE, value).apply();
    }

    public static String getAppSerialize(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("appSerialize", MODE_PRIVATE);
        return sharedPreferences.getString(PREF_KEY_APP_SERIALIZE, "a");
    }

    public static boolean isAddressBlocked(Context context, String address) {
        return BlockHelper.isBlockedByAddress(context, address);
    }

    public static Set<String> getBlock(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("blockThreads", Context.MODE_PRIVATE);
        return new HashSet<>(sharedPreferences.getStringSet(PREF_KEY_BLOCK_THREADS, new HashSet<>()));
    }

    public static void setDraft(Context context, String address, String draft) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("drafts", Context.MODE_PRIVATE);
        if (draft == null || draft.trim().isEmpty()) {
            sharedPreferences.edit().remove(address).apply();
        } else {
            sharedPreferences.edit().putString(address, draft.trim()).apply();
        }
    }

    public static String getDraft(Context context, String address) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("drafts", Context.MODE_PRIVATE);
        return sharedPreferences.getString(address, "");
    }

    public static int getNotificationId(String number) {
        if (number == null || number.isEmpty()) {
            return 0;
        }
        String clean = number.replaceAll("[^a-zA-Z0-9]", "");
        if (clean.length() > 10 && clean.substring(clean.length() - 10).matches("\\d{10}")) {
            clean = clean.substring(clean.length() - 10);
        }
        return clean.hashCode();
    }

    public static SmsManager getSmsManager(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            SmsManager smsManager = context.getSystemService(SmsManager.class);
            if (smsManager != null) {
                return smsManager;
            }
        }
        return SmsManager.getDefault();
    }

    public static void sendSms(Context context, String phoneNumber, String message) {
        try {
            SmsManager smsManager = getSmsManager(context);
            if (smsManager == null) {
                return;
            }
            ArrayList<String> parts = smsManager.divideMessage(message);
            if (parts != null && parts.size() > 1) {
                ArrayList<PendingIntent> sentIntents = new ArrayList<>();
                ArrayList<PendingIntent> deliveryIntents = new ArrayList<>();
                for (int i = 0; i < parts.size(); i++) {
                    Intent sentIntent = new Intent("SMS_SENT");
                    sentIntents.add(PendingIntent.getBroadcast(context, (int) System.currentTimeMillis() + i, sentIntent, PendingIntent.FLAG_IMMUTABLE));
                    Intent deliveryIntent = new Intent("SMS_DELIVERED");
                    deliveryIntents.add(PendingIntent.getBroadcast(context, (int) System.currentTimeMillis() + i + 1000, deliveryIntent, PendingIntent.FLAG_IMMUTABLE));
                }
                smsManager.sendMultipartTextMessage(phoneNumber, null, parts, sentIntents, deliveryIntents);
            } else {
                smsManager.sendTextMessage(phoneNumber, null, message, null, null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            try {
                SmsManager.getDefault().sendTextMessage(phoneNumber, null, message, null, null);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    public static void clearActivityTransition(@Nullable Context context) {
        if (!(context instanceof Activity)) {
            return;
        }
        try {
            ((Activity) context).overridePendingTransition(0, 0);
        } catch (Exception ignored) {
        }
    }

    public static void openDialer(Context context, String phoneNumber) {
        if (context == null) {
            return;
        }

        String number = phoneNumber == null ? "" : phoneNumber.trim();
        Uri uri = number.isEmpty() ? Uri.parse("tel:") : Uri.parse("tel:" + Uri.encode(number));
        Intent dialIntent = new Intent(Intent.ACTION_DIAL, uri);
        if (!(context instanceof Activity)) {
            dialIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }

        try {
            ResolveInfo resolveInfo = context.getPackageManager().resolveActivity(dialIntent, PackageManager.MATCH_DEFAULT_ONLY);
            if (resolveInfo != null && resolveInfo.activityInfo != null && !resolveInfo.activityInfo.exported) {
                openDialerChooser(context, dialIntent);
                return;
            }
            context.startActivity(dialIntent);
            clearActivityTransition(context);
        } catch (SecurityException | ActivityNotFoundException exception) {
            openDialerChooser(context, dialIntent);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private static void openDialerChooser(Context context, Intent dialIntent) {
        try {
            Intent chooser = Intent.createChooser(dialIntent, null);
            if (!(context instanceof Activity)) {
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(chooser);
            clearActivityTransition(context);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public static int dpToPx(Context context, int dp) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, context.getResources().getDisplayMetrics());
    }

    public static void trackScreen(Context context, String screenName) {
        try {
            Bundle bundle = new Bundle();
            bundle.putBoolean(screenName, true);
            FirebaseAnalytics.getInstance(context).logEvent(screenName, bundle);
        } catch (Exception ignored) {
        }
    }

    public static void trackScreenOnce(Context context, String screenName) {
        if (context == null || screenName == null || screenName.isEmpty()) {
            return;
        }
        SharedPreferences sharedPreferences = context.getApplicationContext().getSharedPreferences("analytics_events", MODE_PRIVATE);
        if (sharedPreferences.getBoolean(screenName, false)) {
            return;
        }
        sharedPreferences.edit().putBoolean(screenName, true).apply();
        trackScreen(context, screenName);
    }




    private static boolean isWallpaperDarkFromBitmap(Context context) {
        try {
            Drawable drawable = WallpaperManager.getInstance(context).getDrawable();
            if (drawable == null) {
                return true;
            }

            Bitmap bitmap = drawableToBitmap(drawable);
            int sampleWidth = Math.min(bitmap.getWidth(), 64);
            int sampleHeight = Math.min(bitmap.getHeight(), 64);
            Bitmap sample = Bitmap.createScaledBitmap(bitmap, sampleWidth, sampleHeight, true);

            long totalLuminance = 0;
            int pixelCount = sampleWidth * sampleHeight;
            for (int x = 0; x < sampleWidth; x++) {
                for (int y = 0; y < sampleHeight; y++) {
                    int pixel = sample.getPixel(x, y);
                    totalLuminance += (long) (0.299 * Color.red(pixel) + 0.587 * Color.green(pixel) + 0.114 * Color.blue(pixel));
                }
            }

            if (sample != bitmap) {
                sample.recycle();
            }
            return ((double) totalLuminance / pixelCount) < 128;
        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }
    }

    private static Bitmap drawableToBitmap(Drawable drawable) {
        int targetWidth = 64;
        int targetHeight = 64;
        if (drawable instanceof BitmapDrawable) {
            Bitmap bitmap = ((BitmapDrawable) drawable).getBitmap();
            if (bitmap != null && !bitmap.isRecycled()) {
                return Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true);
            }
        }

        Bitmap bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return bitmap;
    }

    @Nullable
    public static Bitmap decodeScaledBitmap(@Nullable InputStream input, int maxDimension) {
        if (input == null) {
            return null;
        }
        try {
            return scaleToMaxDimension(BitmapFactory.decodeStream(input), maxDimension);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Nullable
    public static Bitmap scaleToMaxDimension(@Nullable Bitmap bitmap, int maxDimension) {
        if (bitmap == null || bitmap.isRecycled()) {
            return null;
        }
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        if (width <= 0 || height <= 0) {
            return bitmap;
        }

        int maxSide = Math.max(width, height);
        float scale = 1f;
        if (maxDimension > 0 && maxSide > maxDimension) {
            scale = (float) maxDimension / (float) maxSide;
        }

        long byteCount = (long) width * (long) height * 4L;
        long maxBytes = 32L * 1024L * 1024L;
        if (byteCount * scale * scale > maxBytes) {
            scale = Math.min(scale, (float) Math.sqrt(maxBytes / (double) byteCount));
        }
        if (scale >= 1f) {
            return bitmap;
        }

        int newWidth = Math.max(1, Math.round(width * scale));
        int newHeight = Math.max(1, Math.round(height * scale));
        Bitmap scaled = Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);
        if (scaled != bitmap && !bitmap.isRecycled()) {
            bitmap.recycle();
        }
        return scaled;
    }

    public static void clearWindowFocusSafely(@Nullable Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            View focused = activity.getCurrentFocus();
            if (focused != null) {
                focused.clearFocus();
            }
            clearWindowFocusSafely(activity.getWindow());
        } catch (Exception ignored) {
        }
    }

    public static void trimOversizedSavedState(@Nullable Bundle outState) {
        if (outState == null || outState.isEmpty()) {
            return;
        }
        try {
            outState.remove("android:support:fragments");
            outState.remove("android:fragments");
            outState.remove("android:viewHierarchyState");
            outState.remove("android:views");
            Bundle savedStateRegistry = outState.getBundle("androidx.lifecycle.BundlableSavedStateRegistry.key");
            if (savedStateRegistry != null) {
                savedStateRegistry.remove("android:support:fragments");
                savedStateRegistry.remove("android:support:activity-result");
                savedStateRegistry.remove("android:support:fragments:view_state");
            }
        } catch (Exception ignored) {
        }
    }

    public static boolean isDeadSystemFailure(@Nullable Throwable throwable) {
        Throwable current = throwable;
        while (current != null) {
            String name = current.getClass().getName();
            if ("android.os.DeadSystemException".equals(name) || "android.os.DeadSystemRuntimeException".equals(name)) {
                return true;
            }
            String message = current.getMessage();
            if (message != null && message.contains("DeadSystemException")) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    public static void installDeadSystemExceptionGuard() {
        Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            if (isDeadSystemFailure(throwable)) {
                try {
                    android.os.Process.killProcess(android.os.Process.myPid());
                } catch (Throwable ignored) {
                }
                try {
                    System.exit(0);
                } catch (Throwable ignored) {
                }
                return;
            }
            if (previous != null) {
                previous.uncaughtException(thread, throwable);
            }
        });
    }

    public static void disableViewSaveState(@Nullable View view) {
        if (view == null) {
            return;
        }
        try {
            view.setSaveEnabled(false);
            view.setSaveFromParentEnabled(false);
        } catch (Exception ignored) {
        }
    }

    public static void clearWindowFocusSafely(@Nullable Window window) {
        if (window == null) {
            return;
        }
        try {
            View decor = window.getDecorView();
            View focused = decor.findFocus();
            if (focused != null) {
                focused.clearFocus();
            }
            decor.clearFocus();
        } catch (Exception ignored) {
        }
    }

    private static volatile long appOpenBlockedUntil;



    public static boolean openHttpUrl(@NonNull Activity activity, @Nullable String url) {
        if (activity.isFinishing() || activity.isDestroyed() || url == null || url.trim().isEmpty()) {
            return false;
        }
        Uri uri = Uri.parse(url.trim());
        Intent viewIntent = new Intent(Intent.ACTION_VIEW, uri);
        viewIntent.addCategory(Intent.CATEGORY_BROWSABLE);
        try {
            activity.startActivity(viewIntent);
            return true;
        } catch (Exception ignored) {
        }
        try {
            activity.startActivity(Intent.createChooser(new Intent(Intent.ACTION_VIEW, uri), null));
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean isDefaultLauncher(Context context) {
        Intent intent = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
        ResolveInfo info = context.getPackageManager().resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY);
        return info != null && info.activityInfo != null && context.getPackageName().equals(info.activityInfo.packageName);
    }

    public static boolean isDefaultSmsApp(Context context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                RoleManager roleManager = context.getSystemService(RoleManager.class);
                return roleManager != null && roleManager.isRoleHeld(RoleManager.ROLE_SMS);
            }
            return context.getPackageName().equals(Telephony.Sms.getDefaultSmsPackage(context));
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void applyNavigationBarPadding(View view) {
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets navInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars());
            v.setPadding(0, 0, 0, navInsets.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(view);
    }
}
