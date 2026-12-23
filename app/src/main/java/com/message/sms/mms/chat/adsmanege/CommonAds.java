package com.message.sms.mms.chat.adsmanege;

import static com.message.sms.mms.chat.adsmanege.AppControlPreference.getintro_option_ad_show;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;

public class CommonAds {

    /**
     * True from an option tap until its selection has been applied. The intro screens clear their selection in
     * onResume; while this is true they must not, because an ad (interstitial / app open / quiz page) closing makes
     * the screen resume around the moment the option is selected.
     */
    private static boolean optionAdRunning = false;

    public static boolean isOptionAdRunning() {
        return optionAdRunning;
    }

    /** Interstitial before another screen opens; {@code open} runs when the ad closes, or at once if none is due. */
    public static void showInterThen(Activity activity, Runnable open) {
        InterstitialAdScreen.reso__Fullscreen_ADS_Display(
                activity,
                new InterstitialAdScreen.OnCompeteAds() {
                    @Override
                    public void onCompeteAds(boolean b) {
                        if (!activity.isFinishing() && !activity.isDestroyed()) {
                            open.run();
                        }
                    }
                },
                false
        );
    }

    public static void showIntroOptionAd(Activity activity, Runnable onComplete) {

        if (!getintro_option_ad_show()) {
            onComplete.run();
            return;
        }

        optionAdRunning = true;

        InterstitialAdScreen.option_inter_ad_show(
                activity,
                new InterstitialAdScreen.OnCompeteAds() {
                    @Override
                    public void onCompeteAds(boolean b) {
                        // posted: runs after the screen's onResume, so the selection is not cleared again
                        new Handler(Looper.getMainLooper()).post(() -> {
                            optionAdRunning = false;
                            if (onComplete != null && !activity.isFinishing() && !activity.isDestroyed()) {
                                onComplete.run();
                            }
                        });
                    }
                },
                false
        );
    }
}
