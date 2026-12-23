package com.message.sms.mms.chat.common;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

/** SMS app settings that come from Remote Config: links and screen switches. */
public final class AppConfig {
    private static final String PREFS = "app_config";

    private static String privacyPolicy = "";
    private static String termsConditions = "";

    private AppConfig() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, MODE_PRIVATE);
    }

    /** Restores the last fetched values, so receivers work before the next fetch. */
    public static void load(Context context) {
        SharedPreferences prefs = prefs(context);
        privacyPolicy = prefs.getString("privacyPolicy", "");
        termsConditions = prefs.getString("termsConditions", "");
    }

    public static void apply(Context context, JSONObject config) {
        privacyPolicy = config.optString("Privacy_Policy", "");
        termsConditions = config.optString("Terms_Conditions", "");

        prefs(context).edit().putString("privacyPolicy", privacyPolicy).putString("termsConditions", termsConditions).apply();

    }

    public static String getPrivacyPolicy() {
        return privacyPolicy;
    }

    public static String getTermsConditions() {
        return termsConditions;
    }

}
