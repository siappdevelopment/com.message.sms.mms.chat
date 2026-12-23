package com.message.sms.mms.chat;

import android.app.Activity;
import com.message.sms.mms.chat.adsmanege.AppControllerManege;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.message.sms.mms.chat.common.AppConfig;
import com.message.sms.mms.chat.common.EventTrackingHelper;
import com.message.sms.mms.chat.common.Utils;
import com.message.sms.mms.chat.Activity.AppInstallReceiver;

public class MyApplication extends AppControllerManege implements android.app.Application.ActivityLifecycleCallbacks {
    @Override
    public void onCreate() {
        super.onCreate();
        EventTrackingHelper.init(this);
        Utils.installDeadSystemExceptionGuard();
        AppConfig.load(this);
        AppInstallReceiver.register(this);

        this.registerActivityLifecycleCallbacks(this);
    }

    @Override
    public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
    }

    @Override
    public void onActivityStarted(@NonNull Activity activity) {
    }

    @Override
    public void onActivityResumed(@NonNull Activity activity) {
    }

    @Override
    public void onActivityPaused(@NonNull Activity activity) {
        Utils.clearWindowFocusSafely(activity);
    }

    @Override
    public void onActivityStopped(@NonNull Activity activity) {
        Utils.clearWindowFocusSafely(activity);
    }

    @Override
    public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {
        try {
            Utils.trimOversizedSavedState(outState);
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onActivityDestroyed(@NonNull Activity activity) {
    }
}
