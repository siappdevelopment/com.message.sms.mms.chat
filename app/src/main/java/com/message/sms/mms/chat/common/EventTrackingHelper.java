package com.message.sms.mms.chat.common;

import android.Manifest;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Map;

public final class EventTrackingHelper {
    private static Context appContext;

    private static final String EVENT_SPLASH_VIEW = "splash_view";
    private static final String EVENT_POST_NOTIFICATION_GRANTED = "post_notification_granted";
    private static final String EVENT_POST_NOTIFICATIONS_CANCELLED = "post_notifications_cancelled";
    private static final String EVENT_DEFAULT_HOME_VIEW = "default_home_view";
    private static final String EVENT_DEFAULT_BUTTON_CLICK = "default_button_click";
    private static final String EVENT_DEFAULT_HOME_GRANTED = "default_home_granted";
    private static final String EVENT_DEFAULT_HOME_CANCELLED = "default_home_cancelled";
    private static final String EVENT_INTRO_VIEW_PREFIX = "intro_";
    private static final String EVENT_INTRO_COMPLETE = "intro_complete";
    private static final String EVENT_READ_PHONE_STATE_GRANTED = "read_phone_state_granted";
    private static final String EVENT_READ_PHONE_STATE_CANCELLED = "read_phone_state_cancelled";
    private static final String EVENT_READ_SMS_GRANTED = "read_sms_granted";
    private static final String EVENT_READ_SMS_CANCELLED = "read_sms_cancelled";
    private static final String EVENT_RECEIVE_SMS_GRANTED = "receive_sms_granted";
    private static final String EVENT_RECEIVE_SMS_CANCELLED = "receive_sms_cancelled";
    private static final String EVENT_READ_CONTACTS_GRANTED = "read_contacts_granted";
    private static final String EVENT_READ_CONTACTS_CANCELLED = "read_contacts_cancelled";
    private static final String EVENT_CALL_PHONE_GRANTED = "call_phone_granted";
    private static final String EVENT_CALL_PHONE_CANCELLED = "call_phone_cancelled";
    private static final String EVENT_DEFAULT_SMS_VIEW = "default_sms_view";
    private static final String EVENT_DEFAULT_SMS_BUTTON_CLICK = "default_sms_button_click";
    private static final String EVENT_NEWS_VIEW = "news_view";
    private static final String EVENT_DEFAULT_SMS_GRANTED = "default_sms_granted";
    private static final String EVENT_DEFAULT_SMS_CANCELLED = "default_sms_cancelled";

    public static final String AD_INTER_LOAD = "inter_load";
    public static final String AD_INTER_FAIL = "inter_fail";
    public static final String AD_INTER_IMPRESSION = "inter_impression";
    public static final String AD_INTER_CLICK = "inter_click";
    public static final String AD_APP_OPEN_LOAD = "app_open_load";
    public static final String AD_APP_OPEN_FAIL = "app_open_fail";
    public static final String AD_APP_OPEN_IMPRESSION = "app_open_impression";
    public static final String AD_APP_OPEN_CLICK = "app_open_click";
    public static final String AD_BANNER_LOAD = "banner_load";
    public static final String AD_BANNER_FAIL = "banner_fail";
    public static final String AD_BANNER_IMPRESSION = "banner_impression";
    public static final String AD_BANNER_CLICK = "banner_click";
    public static final String AD_NATIVE_LOAD = "native_load";
    public static final String AD_NATIVE_FAIL = "native_fail";
    public static final String AD_NATIVE_IMPRESSION = "native_impression";
    public static final String AD_NATIVE_CLICK = "native_click";

    public static final String AD_CL_END_INTER_LOAD = "cl_end_inter_load";
    public static final String AD_CL_END_INTER_FAIL = "cl_end_inter_fail";
    public static final String AD_CL_END_INTER_IMPRESSION = "cl_end_inter_impression";
    public static final String AD_CL_END_INTER_CLICK = "cl_end_inter_click";
    public static final String AD_CL_END_APP_OPEN_LOAD = "cl_end_app_open_load";
    public static final String AD_CL_END_APP_OPEN_FAIL = "cl_end_app_open_fail";
    public static final String AD_CL_END_APP_OPEN_IMPRESSION = "cl_end_app_open_impression";
    public static final String AD_CL_END_APP_OPEN_CLICK = "cl_end_app_open_click";
    public static final String AD_CL_END_NATIVE_LOAD = "cl_end_native_load";
    public static final String AD_CL_END_NATIVE_FAIL = "cl_end_native_fail";
    public static final String AD_CL_END_NATIVE_IMPRESSION = "cl_end_native_impression";
    public static final String AD_CL_END_NATIVE_CLICK = "cl_end_native_click";

    public static final String AD_APP_BACK_INTER_LOAD = "app_back_inter_load";
    public static final String AD_APP_BACK_INTER_FAIL = "app_back_inter_fail";
    public static final String AD_APP_BACK_INTER_IMPRESSION = "app_back_inter_impression";
    public static final String AD_APP_BACK_INTER_CLICK = "app_back_inter_click";
    public static final String AD_APP_BACK_APP_OPEN_LOAD = "app_back_app_open_load";
    public static final String AD_APP_BACK_APP_OPEN_FAIL = "app_back_app_open_fail";
    public static final String AD_APP_BACK_APP_OPEN_IMPRESSION = "app_back_app_open_impression";
    public static final String AD_APP_BACK_APP_OPEN_CLICK = "app_back_app_open_click";
    public static final String AD_APP_BACK_NATIVE_LOAD = "app_back_native_load";
    public static final String AD_APP_BACK_NATIVE_FAIL = "app_back_native_fail";
    public static final String AD_APP_BACK_NATIVE_IMPRESSION = "app_back_native_impression";
    public static final String AD_APP_BACK_NATIVE_CLICK = "app_back_native_click";

    public static final String AD_RECENT_INTER_LOAD = "recent_inter_load";
    public static final String AD_RECENT_INTER_FAIL = "recent_inter_fail";
    public static final String AD_RECENT_INTER_IMPRESSION = "recent_inter_impression";
    public static final String AD_RECENT_INTER_CLICK = "recent_inter_click";
    public static final String AD_RECENT_APP_OPEN_LOAD = "recent_app_open_load";
    public static final String AD_RECENT_APP_OPEN_FAIL = "recent_app_open_fail";
    public static final String AD_RECENT_APP_OPEN_IMPRESSION = "recent_app_open_impression";
    public static final String AD_RECENT_APP_OPEN_CLICK = "recent_app_open_click";
    public static final String AD_RECENT_NATIVE_LOAD = "recent_native_load";
    public static final String AD_RECENT_NATIVE_FAIL = "recent_native_fail";
    public static final String AD_RECENT_NATIVE_IMPRESSION = "recent_native_impression";
    public static final String AD_RECENT_NATIVE_CLICK = "recent_native_click";

    public static final String AD_UNLOCK_INTER_LOAD = "unlock_inter_load";
    public static final String AD_UNLOCK_INTER_FAIL = "unlock_inter_fail";
    public static final String AD_UNLOCK_INTER_IMPRESSION = "unlock_inter_impression";
    public static final String AD_UNLOCK_INTER_CLICK = "unlock_inter_click";
    public static final String AD_UNLOCK_APP_OPEN_LOAD = "unlock_app_open_load";
    public static final String AD_UNLOCK_APP_OPEN_FAIL = "unlock_app_open_fail";
    public static final String AD_UNLOCK_APP_OPEN_IMPRESSION = "unlock_app_open_impression";
    public static final String AD_UNLOCK_APP_OPEN_CLICK = "unlock_app_open_click";
    public static final String AD_UNLOCK_NATIVE_LOAD = "unlock_native_load";
    public static final String AD_UNLOCK_NATIVE_FAIL = "unlock_native_fail";
    public static final String AD_UNLOCK_NATIVE_IMPRESSION = "unlock_native_impression";
    public static final String AD_UNLOCK_NATIVE_CLICK = "unlock_native_click";

    private EventTrackingHelper() {
    }

    public static void init(@NonNull Context context) {
        appContext = context.getApplicationContext();
    }

    public static void trackSplashView() {
        trackScreen(EVENT_SPLASH_VIEW);
    }

    public static void trackPostNotificationResult(boolean granted) {
        trackScreenOnce(granted ? EVENT_POST_NOTIFICATION_GRANTED : EVENT_POST_NOTIFICATIONS_CANCELLED);
    }

    public static void trackDefaultHomeView() {
        trackScreen(EVENT_DEFAULT_HOME_VIEW);
    }

    public static void trackDefaultButtonClick() {
        trackScreen(EVENT_DEFAULT_BUTTON_CLICK);
    }

    public static void trackIntroView(int screenNumber) {
        trackScreen(EVENT_INTRO_VIEW_PREFIX + screenNumber + "_view");
    }

    public static void trackIntroComplete() {
        trackScreenOnce(EVENT_INTRO_COMPLETE);
    }

    public static void trackReadPhoneStateResult(boolean granted) {
        trackScreenOnce(granted ? EVENT_READ_PHONE_STATE_GRANTED : EVENT_READ_PHONE_STATE_CANCELLED);
    }

    public static void trackDefaultSmsView() {
        trackScreen(EVENT_DEFAULT_SMS_VIEW);
    }

    public static void trackDefaultSmsButtonClick() {
        trackScreen(EVENT_DEFAULT_SMS_BUTTON_CLICK);
    }

    public static void trackNewsView() {
        trackScreen(EVENT_NEWS_VIEW);
    }

    public static void trackDefaultSmsResult(boolean granted) {
        trackScreenOnce(granted ? EVENT_DEFAULT_SMS_GRANTED : EVENT_DEFAULT_SMS_CANCELLED);
    }

    public static void trackDefaultHomeResult(boolean granted) {
        trackScreenOnce(granted ? EVENT_DEFAULT_HOME_GRANTED : EVENT_DEFAULT_HOME_CANCELLED);
    }

    public static void trackRuntimePermissionResult(@Nullable String permission, boolean granted) {
        if (permission == null) {
            return;
        }
        switch (permission) {
            case Manifest.permission.READ_SMS:
                trackScreenOnce(granted ? EVENT_READ_SMS_GRANTED : EVENT_READ_SMS_CANCELLED);
                break;
            case Manifest.permission.RECEIVE_SMS:
                trackScreenOnce(granted ? EVENT_RECEIVE_SMS_GRANTED : EVENT_RECEIVE_SMS_CANCELLED);
                break;
            case Manifest.permission.READ_CONTACTS:
                trackScreenOnce(granted ? EVENT_READ_CONTACTS_GRANTED : EVENT_READ_CONTACTS_CANCELLED);
                break;
            case Manifest.permission.READ_PHONE_STATE:
                trackReadPhoneStateResult(granted);
                break;
            case Manifest.permission.CALL_PHONE:
                trackScreenOnce(granted ? EVENT_CALL_PHONE_GRANTED : EVENT_CALL_PHONE_CANCELLED);
                break;
            default:
                break;
        }
    }

    public static void trackRuntimePermissionResults(@Nullable Map<String, Boolean> result) {
        if (result == null) {
            return;
        }
        for (Map.Entry<String, Boolean> entry : result.entrySet()) {
            trackRuntimePermissionResult(entry.getKey(), Boolean.TRUE.equals(entry.getValue()));
        }
    }

    public static void trackScreen(@Nullable String eventName) {
        if (appContext == null || eventName == null || eventName.isEmpty()) {
            return;
        }
        Utils.trackScreen(appContext, eventName);
    }

    public static void trackScreenOnce(@Nullable String eventName) {
        if (appContext == null || eventName == null || eventName.isEmpty()) {
            return;
        }
        Utils.trackScreenOnce(appContext, eventName);
    }
}