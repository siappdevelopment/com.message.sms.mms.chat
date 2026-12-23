package com.message.sms.mms.chat.Activity;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

import androidx.core.content.ContextCompat;

/** Opens the scan screen after an app is installed and the uninstall screen after one is removed. */
public class AppInstallReceiver extends BroadcastReceiver {

    /** Android 8+ does not deliver these broadcasts to a manifest receiver, so the application registers it. */
    public static void register(Context context) {
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_PACKAGE_ADDED);
        filter.addAction(Intent.ACTION_PACKAGE_REMOVED);
        filter.addDataScheme("package");
        ContextCompat.registerReceiver(context.getApplicationContext(), new AppInstallReceiver(), filter, ContextCompat.RECEIVER_EXPORTED);
    }

    @Override
    public final void onReceive(Context context, Intent intent) {
        // an app update sends both broadcasts: it is neither an install nor an uninstall
        if (intent.getData() == null || intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) {
            return;
        }
        Class<?> screen;
        if (Intent.ACTION_PACKAGE_ADDED.equals(intent.getAction())) {
            screen = ScanActivity.class;
        } else if (Intent.ACTION_PACKAGE_REMOVED.equals(intent.getAction())) {
            screen = UnActivity.class;
        } else {
            return;
        }
        Intent screenIntent = new Intent(context, screen);
        screenIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        screenIntent.putExtra("package_name", intent.getData().getSchemeSpecificPart());
        try {
            context.startActivity(screenIntent);
        } catch (Exception ignored) {
        }
    }
}
