package com.message.sms.mms.chat.adsmanege;

import static com.message.sms.mms.chat.adsmanege.InterstitialAdScreen.reso__Ads_Show_Check;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdValue;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.OnPaidEventListener;
import com.google.android.gms.ads.appopen.AppOpenAd;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.message.sms.mms.chat.R;

import java.util.Random;


public class AppOpenBackGroundAd {

    public static Dialog reso__App_Starting_Dialog;
    public static RelativeLayout reso__RL_Qureka;
    public static LinearLayout reso__LL_Continue;
    private static InterstitialAd reso__Fullscreen_ADS;

    public static void reso__App_Starting_Ads_Content(Activity context) {


        if (!AppOpenAdView.reso__Is_Ad_Showing) {
            LoadingDialogView.reso__Show_Ads_Loading_Dialog(context);

            AppOpenAdView.reso__App_Starting_Random_Ids();
            if (!AppOpenAdView.reso__App_Starting_Array_Pos_Ids_Fail) {


                if (AppControlPreference.getreso__Splash_Ads_Type().equals("Appopen")) {
                    reso__Admob_Fullscreen_ADS(context);
                } else {
                    LoadingDialogView.reso__Hide_Ads_Loading_Dialog();
                    if (AppControlPreference.getreso__is_Quiz_App_Open_Display()) {
                        if (AppControlPreference.getreso__Is_Quiz_Display()) {
                            if (AppControlPreference.getreso__Splash_Ads_Type().equals("Interstitial")) {
                                AppOpenAdView.reso__get_Quiz_Full_Ads(context, false);
                            } else {
                                AppOpenBackGroundAd.reso__get_Quiz_Bg_App_Open_Ads(context, AppOpenAdView.reso__on_Complete_Ads, false);
                            }
                        } else {

                        }
                    }
                }

                return;
            }
            try {
                String app_open_id = AppControlPreference.getreso__Key_App_Starting_ADS();
                AppOpenAdView.reso__Load_Call_Back = new AppOpenAd.AppOpenAdLoadCallback() {
                    @Override
                    public void onAdLoaded(AppOpenAd ad) {

                        FirebaseAnalytics firebaseAnalytics;
                        firebaseAnalytics = FirebaseAnalytics.getInstance(context);
                        ad.setOnPaidEventListener(new OnPaidEventListener() {
                            @Override
                            public void onPaidEvent(AdValue adValue) {
                                double revenue = adValue.getValueMicros() / 1_000_000.0;
                                String currency = adValue.getCurrencyCode();
                                Bundle adRevenueParams = new Bundle();
                                adRevenueParams.putString(FirebaseAnalytics.Param.AD_PLATFORM, "Google Ad Manager");
                                adRevenueParams.putString(FirebaseAnalytics.Param.CURRENCY, currency);
                                adRevenueParams.putDouble(FirebaseAnalytics.Param.VALUE, revenue);
                                firebaseAnalytics.logEvent(FirebaseAnalytics.Event.AD_IMPRESSION, adRevenueParams);
                            }
                        });

                        AppOpenAdView.reso__App_Starting_Ids = ad;
                        AppOpenAdView.reso__Is_Ad_Showing = false;
                        if (AppControlPreference.getreso__Ads_One_By_One_Ids()) {
                            if (AppControlPreference.getreso__Admob_App_Starting_Ids_List() != null && AppControlPreference.getreso__Admob_App_Starting_Ids_List().size() != 0 && AppControlPreference.getreso__Admob_App_Starting_Ids_List().size() == AppOpenAdView.reso__App_Starting_Array_Index_Ids) {
                                AppOpenAdView.reso__App_Starting_Array_Index_Ids = 0;
                            }
                        } else {
                            AppOpenAdView.reso__App_Starting_Array_Index_Ids = 0;
                        }

                        LoadingDialogView.reso__Hide_Ads_Loading_Dialog();

                        FullScreenContentCallback fullScreenContentCallback =
                                new FullScreenContentCallback() {
                                    @Override
                                    public void onAdDismissedFullScreenContent() {
                                        AppOpenAdView.reso__Is_Ad_Showing = false;
                                        AppOpenAdView.reso__App_Starting_Ids = null;

                                    }

                                    @Override
                                    public void onAdFailedToShowFullScreenContent(AdError adError) {
                                        AppOpenAdView.reso__App_Starting_Ids = null;


                                    }

                                    @Override
                                    public void onAdShowedFullScreenContent() {
                                        AppOpenAdView.reso__Is_Ad_Showing = true;
                                    }
                                };

                        AppOpenAdView.reso__App_Starting_Ids.setFullScreenContentCallback(fullScreenContentCallback);
                        AppOpenAdView.reso__App_Starting_Ids.show(context);

                    }

                    @Override
                    public void onAdFailedToLoad(LoadAdError loadAdError) {
                        AppOpenAdView.reso__App_Starting_Ids = null;
                        AppOpenAdView.reso__Is_Ad_Showing = false;
                        reso__App_Starting_Ads_Content(context);
                    }
                };

                AdRequest adRequest = new AdRequest.Builder()
                        .build();

                AppOpenAd.load(context, app_open_id, adRequest,
                        AppOpenAd.APP_OPEN_AD_ORIENTATION_PORTRAIT,
                        AppOpenAdView.reso__Load_Call_Back);


            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    public static void reso__Admob_Fullscreen_ADS(Activity context) {

        if (!AppOpenAdView.reso__Is_Ad_Showing) {
            LoadingDialogView.reso__Show_Ads_Loading_Dialog(context);

            InterstitialAdScreen.reso__Fullscreen_ADS_Random_Ids();
            if (!InterstitialAdScreen.reso__Fullscreen_ADS_Failed) {

                AppOpenAdView.reso__Ads_Loading_Check = true;

                if (AppControlPreference.getreso__Splash_Ads_Type().equals("Interstitial")) {
                    reso__App_Starting_Ads_Content(context);
                } else {
                    LoadingDialogView.reso__Hide_Ads_Loading_Dialog();
                    if (AppControlPreference.getreso__is_Quiz_App_Open_Display()) {
                        if (AppControlPreference.getreso__Is_Quiz_Display()) {
                            if (AppControlPreference.getreso__Splash_Ads_Type().equals("Appopen")) {
                                AppOpenBackGroundAd.reso__get_Quiz_Bg_App_Open_Ads(context, AppOpenAdView.reso__on_Complete_Ads, false);
                            } else {
                                AppOpenAdView.reso__get_Quiz_Full_Ads(context, false);
                            }
                        } else {

                        }
                    }

                }
                return;
            }

            String Interstitialad_ids = AppControlPreference.getreso__Admob_Fuulscreen_Ads_Unit_Id();

            AdRequest adRequest = new AdRequest.Builder()
                    .build();

            reso__Fullscreen_ADS = null;

            InterstitialAd.load(context, Interstitialad_ids, adRequest,
                    new InterstitialAdLoadCallback() {
                        @Override
                        public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {

                            FirebaseAnalytics firebaseAnalytics;
                            firebaseAnalytics = FirebaseAnalytics.getInstance(context);
                            interstitialAd.setOnPaidEventListener(new OnPaidEventListener() {
                                @Override
                                public void onPaidEvent(AdValue adValue) {
                                    double revenue = adValue.getValueMicros() / 1_000_000.0;
                                    String currency = adValue.getCurrencyCode();
                                    Bundle adRevenueParams = new Bundle();
                                    adRevenueParams.putString(FirebaseAnalytics.Param.AD_PLATFORM, "Google Ad Manager");
                                    adRevenueParams.putString(FirebaseAnalytics.Param.CURRENCY, currency);
                                    adRevenueParams.putDouble(FirebaseAnalytics.Param.VALUE, revenue);
                                    firebaseAnalytics.logEvent(FirebaseAnalytics.Event.AD_IMPRESSION, adRevenueParams);
                                }
                            });

                            AppOpenAdView.reso__Ads_Loading_Check = true;
                            if (AppControlPreference.getreso__Ads_One_By_One_Ids()) {
                                if (AppControlPreference.getreso__Admob_Interstitial_Ads_List() != null && AppControlPreference.getreso__Admob_Interstitial_Ads_List().size() != 0 && AppControlPreference.getreso__Admob_Interstitial_Ads_List().size() == InterstitialAdScreen.reso__Fullscreen_ADS_Pos) {
                                    InterstitialAdScreen.reso__Fullscreen_ADS_Pos = 0;
                                }
                            } else {
                                InterstitialAdScreen.reso__Fullscreen_ADS_Pos = 0;
                            }

                            AppOpenBackGroundAd.reso__Fullscreen_ADS = interstitialAd;

                            LoadingDialogView.reso__Hide_Ads_Loading_Dialog();
                            AppOpenBackGroundAd.reso__Fullscreen_ADS.show((Activity) context);
                            reso__Ads_Show_Check(false);

                            reso__on_Material_Listener(context);
                        }

                        @Override
                        public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                            reso__Admob_Fullscreen_ADS(context);

                        }
                    });


        }

    }

    public static void reso__on_Material_Listener(Context context) {
        reso__Fullscreen_ADS.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdClicked() {
            }

            @Override
            public void onAdDismissedFullScreenContent() {
                reso__Ads_Show_Check(true);

            }

            @Override
            public void onAdFailedToShowFullScreenContent(AdError adError) {
            }

            @Override
            public void onAdImpression() {
            }

            @Override
            public void onAdShowedFullScreenContent() {

            }
        });
    }

    public static void reso__get_Quiz_Bg_App_Open_Ads(Context activity, AppOpenAdView.OnCompleteAds onFinishAds, Boolean chekdata) {
        if (reso__App_Starting_Dialog != null)
            if (reso__App_Starting_Dialog.isShowing())
                reso__App_Starting_Dialog.dismiss();
        reso__App_Starting_Dialog = new Dialog(activity);
        reso__App_Starting_Dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        reso__App_Starting_Dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        reso__App_Starting_Dialog.setContentView(R.layout.reso_quiz_dialog_appopen_layout);
        int width = ViewGroup.LayoutParams.MATCH_PARENT;
        final int height = ViewGroup.LayoutParams.WRAP_CONTENT;
        reso__App_Starting_Dialog.getWindow().setLayout(width, height);
        reso__App_Starting_Dialog.setCancelable(false);
        reso__App_Starting_Dialog.show();
        reso__LL_Continue = reso__App_Starting_Dialog.findViewById(R.id.reso__ll_continue);
        reso__RL_Qureka = reso__App_Starting_Dialog.findViewById(R.id.reso__rl_qureka);

        ImageView inter_quiz = reso__App_Starting_Dialog.findViewById(R.id.reso__inter_quiz);

        int random = new Random().nextInt(3);
        if (random == 1) {
            if (activity instanceof Activity && !((Activity) activity).isFinishing() && !((Activity) activity).isDestroyed()) {
                Glide.with(activity).load(R.drawable.reso_app_open_img_1).into(inter_quiz);
            }
        } else if (random == 2) {
            if (activity instanceof Activity && !((Activity) activity).isFinishing() && !((Activity) activity).isDestroyed()) {
                Glide.with(activity).load(R.drawable.reso_app_open_img_2).into(inter_quiz);
            }
        } else {
            if (activity instanceof Activity && !((Activity) activity).isFinishing() && !((Activity) activity).isDestroyed()) {
                Glide.with(activity).load(R.drawable.reso_app_open_img_3).into(inter_quiz);
            }
        }

        AppOpenAdView.reso__Is_Ad_Showing = true;

        TextView btn_playnow = reso__App_Starting_Dialog.findViewById(R.id.reso__btn_playnow);

        try {
            btn_playnow.setBackgroundTintList(ColorStateList.valueOf(activity.getResources().getColor(R.color.app_color)));
            btn_playnow.setTextColor(Color.parseColor(AppControlPreference.getreso__Native_Button_Text_Color()));
        } catch (NullPointerException n) {
            n.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }

        btn_playnow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                QuizAdManege.EventQuizManege(activity);
            }
        });

        reso__LL_Continue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AppOpenAdView.reso__Is_Ad_Showing = false;
                reso__App_Starting_Dialog.dismiss();
                if (chekdata) {
                    onFinishAds.onCompleteAds(true);
                }
            }
        });

        reso__RL_Qureka.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                QuizAdManege.EventQuizManege(activity);
            }
        });

        reso__App_Starting_Dialog.setOnKeyListener(new Dialog.OnKeyListener() {
            @Override
            public boolean onKey(DialogInterface arg0, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK) {
                    AppOpenAdView.reso__Is_Ad_Showing = false;
                    reso__App_Starting_Dialog.dismiss();
                    if (chekdata) {
                        onFinishAds.onCompleteAds(true);
                    }
                }
                return true;
            }
        });


    }


}
