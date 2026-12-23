package com.message.sms.mms.chat.adsmanege;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Window;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleEventObserver;
import androidx.lifecycle.LifecycleOwner;

import com.message.sms.mms.chat.Activity.BaseActivity;
import com.message.sms.mms.chat.R;


public class LoadingDialogView {

    private static Dialog reso__Loading_Dialog;

    private static final Handler handler =
            new Handler(Looper.getMainLooper());

    private static final Runnable autoDismissRunnable =
            new Runnable() {
                @Override
                public void run() {
                    reso__Hide_Ads_Loading_Dialog();
                }
            };

    /**
     * Runs what follows a finished ad load. If the user opened another app meanwhile (Settings from the panel), it waits
     * until the screen is back: an ad shown now would come over the panel's quiz ad. Dropped if the screen is destroyed.
     */
    public static void reso__When_On_Screen(Activity activity, Runnable action) {
        if (!(activity instanceof BaseActivity)) {
            action.run();
            return;
        }
        Lifecycle lifecycle = ((BaseActivity) activity).getLifecycle();
        Lifecycle.State state = lifecycle.getCurrentState();
        if (state == Lifecycle.State.RESUMED || state == Lifecycle.State.DESTROYED) {
            action.run();
            return;
        }
        lifecycle.addObserver(new LifecycleEventObserver() {
            @Override
            public void onStateChanged(@NonNull LifecycleOwner owner, @NonNull Lifecycle.Event event) {
                if (event == Lifecycle.Event.ON_RESUME) {
                    lifecycle.removeObserver(this);
                    action.run();
                } else if (event == Lifecycle.Event.ON_DESTROY) {
                    lifecycle.removeObserver(this);
                    reso__Hide_Ads_Loading_Dialog();
                }
            }
        });
    }

    public static void reso__Show_Ads_Loading_Dialog(Activity activity) {

        try {

            // Activity valid check
            if (activity == null ||
                    activity.isFinishing() ||
                    activity.isDestroyed()) {
                return;
            }

            // Already showing
            if (reso__Loading_Dialog != null &&
                    reso__Loading_Dialog.isShowing()) {
                return;
            }

            reso__Loading_Dialog = new Dialog(activity);

            reso__Loading_Dialog.requestWindowFeature(
                    Window.FEATURE_NO_TITLE
            );

            if (reso__Loading_Dialog.getWindow() != null) {

                reso__Loading_Dialog.getWindow()
                        .setBackgroundDrawable(
                                new ColorDrawable(Color.TRANSPARENT)
                        );

                reso__Loading_Dialog.getWindow().setLayout(
                        RelativeLayout.LayoutParams.MATCH_PARENT,
                        RelativeLayout.LayoutParams.MATCH_PARENT
                );
            }

            reso__Loading_Dialog.setContentView(
                    R.layout.reso_loading_dialog
            );

            reso__Loading_Dialog.setCancelable(false);

            if (!activity.isFinishing() &&
                    !activity.isDestroyed()) {

                reso__Loading_Dialog.show();
            }

            handler.removeCallbacks(autoDismissRunnable);

            handler.postDelayed(autoDismissRunnable, 15000);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void reso__Hide_Ads_Loading_Dialog() {

        try {

            handler.removeCallbacks(autoDismissRunnable);

            if (reso__Loading_Dialog != null) {

                if (reso__Loading_Dialog.isShowing()) {
                    reso__Loading_Dialog.dismiss();
                }

                reso__Loading_Dialog = null;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}