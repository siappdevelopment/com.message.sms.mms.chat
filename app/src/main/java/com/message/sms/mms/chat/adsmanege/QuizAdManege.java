package com.message.sms.mms.chat.adsmanege;

import com.message.sms.mms.chat.Other.QuizTabWatcher;
import static android.view.View.VISIBLE;

import static com.message.sms.mms.chat.adsmanege.InterstitialAdScreen.reso__Ads_Show_Check;

import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.renderscript.Allocation;
import android.renderscript.Element;
import android.renderscript.RenderScript;
import android.renderscript.ScriptIntrinsicBlur;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.TranslateAnimation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatButton;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.cardview.widget.CardView;

import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.facebook.ads.AdError;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.message.sms.mms.chat.Activity.SplashActivity;
import com.message.sms.mms.chat.R;

import org.json.JSONObject;

import java.util.List;
import java.util.Random;


@SuppressWarnings("all")
public class QuizAdManege {

    private static final float reso__Blur_Radius = 25f;
    public static Dialog reso__Dialog;
    public static Boolean reso__Ads_Clicked_Quiz = true;
    public static Boolean reso__Quiz_Click = false;
    public static TextView reso__Quiz_Close_Text;
    public static TextView reso__Tv_Timer1;
    public static ImageView reso__Done1;
    public static LinearLayout reso__LL_View;
    public static CardView reso__Card_View;
    public static int QuizClickEvent = 0;
    public static String kuyfvaa = "T9kB3eYz%s";
    public static String shjdnjs = "u2JxL8aV%s";
    public static String jskdsnk = "f7PoNQrM%s";
    public static String bjjsdbd = "Qm3vWxN8%s";
    public static String bsjdbjb = "YbZ49KrA%s";
    public static String husuhds = "Vc8oTu12%s";
    public static String sdsjjdb = "LrQzCw17%s";
    public static String shjdhhj = "M3tYzF8j%s";
    public static String sdjnjjs = "nXPuBvL4%s";
    public static String jsdsjbd = "AjrL8zCw%s";
    public static String dfdfdob = "Lrrtop17";
    public static String wrgfhhj = "M3tskdsm";
    public static String qwefjjs = "nhwhdbns";
    public static String htfdjbd = "Adkmfkdm";
    public static String dsdsdss = "G33FU9C1%s";
    public static InterstitialAdScreen.OnCompeteAds pendingQuizCallback;
    /** Set by the Recents key: for a short while the quiz link opens in the browser's own task, not under this app. */
    public static long reso__Open_Link_Outside_At = 0;
    private static final long OPEN_OUTSIDE_WINDOW_MS = 15000;
    public static boolean isQuizOpen = false;
    /**
     * True from the moment the quiz link is launched until a screen of this app actually goes to the background.
     * A quiz started from onCreate (e.g. the launcher right after "set as default", when the inter failed) is
     * launched before that screen's first onResume; that resume is not the user coming back from the quiz.
     */
    public static boolean isQuizWaitingForStop = false;



    /**
     * Recents key: the quiz link must not open inside this app's task. A Custom Tab in its own new task opens it in the
     * browser app, outside this app. Returns true when the link was opened that way.
     */
    private static boolean reso__openOutsideIfRecents(Context context) {
        if (reso__Open_Link_Outside_At == 0
                || android.os.SystemClock.elapsedRealtime() - reso__Open_Link_Outside_At > OPEN_OUTSIDE_WINDOW_MS) {
            return false;
        }
        try {
            CustomTabsIntent.Builder builder = new CustomTabsIntent.Builder().setInstantAppsEnabled(false);
            builder.setToolbarColor(context.getResources().getColor(R.color.app_color));
                    reso__noAnimBuilder(context, builder);
            CustomTabsIntent tab = builder.build();
            tab.intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
            QuizTabWatcher.attach(tab.intent);
            tab.launchUrl(context, Uri.parse(AppControlPreference.getreso__Quiz_Link()));
            reso__Open_Link_Outside_At = 0;
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Quiz page (Custom Tab): opens and closes directly, with no animation. */
    public static void reso__noAnimBuilder(Context context, CustomTabsIntent.Builder builder) {
        builder.setStartAnimations(context, R.anim.reso_no_anim, R.anim.reso_no_anim);
        builder.setExitAnimations(context, R.anim.reso_no_anim, R.anim.reso_no_anim);
    }

    /**
     * New-task flag for the quiz page only when there is no screen to open it from. Opened from a screen, the page stays
     * in that screen's task: in a task of its own its close is a system task animation (slides down) that ignores the
     * page's own no-animation close.
     */
    public static void reso__quizTaskFlags(Context context, Intent intent) {
        if (!(context instanceof Activity)) intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    }

    /** Same for a quiz link opened with a plain VIEW intent: the close animation travels as an extra. */
    public static void reso__noAnimExtras(Context context, Intent intent) {
        try {
            CustomTabsIntent.Builder builder = new CustomTabsIntent.Builder().setInstantAppsEnabled(false);
            builder.setExitAnimations(context, R.anim.reso_no_anim, R.anim.reso_no_anim);
            Bundle extras = builder.build().intent.getExtras();
            if (extras != null) {
                extras.remove(CustomTabsIntent.EXTRA_SESSION);
                intent.putExtras(extras);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Bundle reso__noAnimOptions(Context context) {
        return androidx.core.app.ActivityOptionsCompat
                .makeCustomAnimation(context, R.anim.reso_no_anim, R.anim.reso_no_anim).toBundle();
    }

    public static void reso__Quiz_Interstitial_ADS(Context context, InterstitialAdScreen.OnCompeteAds onFinishAds, boolean isClick) {

        try {
            if (reso__Dialog != null)
                if (reso__Dialog.isShowing())
                    return;
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (AppControlPreference.getreso__Is_Quiz_Display()) {
            if (AppControlPreference.getreso__Is_Quiz_Web_Interstitial_Show()) {
                if (isClick) {


                    InterQuizManege(context, onFinishAds);
                    reso__Ads_Show_Check(false);
                    reso__Ads_Clicked_Quiz = false;

                }

            } else if (!AppControlPreference.getreso__Is_Quiz_Web_Interstitial_Show()) {
                reso__Dialog = new Dialog(context, android.R.style.Theme_Light);
                reso__Dialog.setContentView(R.layout.reso_quiz_interstitial_layout);
                reso__Dialog.setCancelable(false);
                reso__Card_View = (CardView) reso__Dialog.findViewById(R.id.reso__iv_Close);
                reso__LL_View = (LinearLayout) reso__Dialog.findViewById(R.id.reso__LL_adCloseBtn);
                LinearLayout linearLayout2 = (LinearLayout) reso__Dialog.findViewById(R.id.reso__LLPerAdCenter);
                ImageView imageView = (ImageView) reso__Dialog.findViewById(R.id.reso__img_native_logo);
                TextView textView = (TextView) reso__Dialog.findViewById(R.id.reso__Text_native_title);
                TextView textView2 = (TextView) reso__Dialog.findViewById(R.id.reso__text_native_des);
                TextView txt_download = (TextView) reso__Dialog.findViewById(R.id.reso__Text_download);

                int download = new Random().nextInt(100000);
                txt_download.setText(String.valueOf(download) + "+ user");


                int random = new Random().nextInt(3);

                if (random == 1) {
                    textView2.setText(AppControlPreference.getreso__Quiz_Interstitial_Title_List().get(0));
                    textView.setText(AppControlPreference.getreso__Quiz_Interstitial_Description_List().get(0));
                    if (context instanceof Activity && !((Activity) context).isFinishing() && !((Activity) context).isDestroyed()) {
                        Glide.with(context).load(R.drawable.reso_interstitial_img_1).into(imageView);
                    }
                } else if (random == 2) {
                    textView2.setText(AppControlPreference.getreso__Quiz_Interstitial_Title_List().get(1));
                    textView.setText(AppControlPreference.getreso__Quiz_Interstitial_Description_List().get(1));
                    if (context instanceof Activity && !((Activity) context).isFinishing() && !((Activity) context).isDestroyed()) {
                        Glide.with(context).load(R.drawable.reso_interstitial_img_2).into(imageView);
                    }
                } else {
                    textView2.setText(AppControlPreference.getreso__Quiz_Interstitial_Title_List().get(2));
                    textView.setText(AppControlPreference.getreso__Quiz_Interstitial_Description_List().get(2));
                    if (context instanceof Activity && !((Activity) context).isFinishing() && !((Activity) context).isDestroyed()) {
                        Glide.with(context).load(R.drawable.reso_interstitial_img_3).into(imageView);
                    }
                }


                View findViewById = reso__Dialog.findViewById(R.id.reso__img_native_logo);
                Animation loadAnimation = AnimationUtils.loadAnimation(findViewById.getContext(), R.anim.reso_zoom_qureka);
                loadAnimation.setFillAfter(true);
                findViewById.startAnimation(loadAnimation);
                TranslateAnimation translateAnimation = new TranslateAnimation(1, 0.0f, 1, 0.0f, 1, 1.5f, 1, 0.0f);
                long j2 = (long) AdError.SERVER_ERROR_CODE;
                translateAnimation.setDuration(j2);
                translateAnimation.setFillAfter(true);
                translateAnimation.setFillEnabled(true);
                findViewById.startAnimation(translateAnimation);
                View findViewById2 = reso__Dialog.findViewById(R.id.reso__Card_TopAd);
                TranslateAnimation translateAnimation2 = new TranslateAnimation(1, 0.0f, 1, 0.0f, 1, 1.5f, 1, 0.0f);
                translateAnimation2.setDuration(j2);
                translateAnimation2.setFillAfter(true);
                translateAnimation2.setFillEnabled(true);
                findViewById2.startAnimation(translateAnimation2);

                reso__Quiz_Close_Text = reso__Dialog.findViewById(R.id.reso__TextTimer);
                reso__Tv_Timer1 = reso__Dialog.findViewById(R.id.reso__tvTimer1);
                reso__Done1 = reso__Dialog.findViewById(R.id.reso__done1);

                TextView native_ad_call_to_action = reso__Dialog.findViewById(R.id.reso__iv_native_ad_call_to_action);
                View reso__LL_adCloseBtn = reso__Dialog.findViewById(R.id.reso__LL_adCloseBtn);
                TextView txt_adCloseBtn_1 = reso__Dialog.findViewById(R.id.txt_adCloseBtn_1);
                TextView txt_adCloseBtn_2 = reso__Dialog.findViewById(R.id.txt_adCloseBtn_2);
                RelativeLayout relative_main = reso__Dialog.findViewById(R.id.relative_main);

                try {
                    native_ad_call_to_action.setBackgroundTintList(ColorStateList.valueOf(context.getResources().getColor(R.color.app_color)));
                    reso__LL_adCloseBtn.setBackgroundTintList(ColorStateList.valueOf(context.getResources().getColor(R.color.app_color)));
                    native_ad_call_to_action.setTextColor(Color.parseColor(AppControlPreference.getreso__Native_Button_Text_Color()));
                    txt_adCloseBtn_1.setTextColor(context.getResources().getColor(R.color.app_color));
                    txt_adCloseBtn_2.setTextColor(context.getResources().getColor(R.color.app_color));
                    reso__Tv_Timer1.setTextColor(context.getResources().getColor(R.color.app_color));

                    ((TextView) reso__Dialog.findViewById(R.id.txt_tag_AD)).setBackgroundTintList(ColorStateList.valueOf(context.getResources().getColor(R.color.app_color)));
                    ((TextView) reso__Dialog.findViewById(R.id.txt_tag_AD)).setTextColor(Color.parseColor(AppControlPreference.getreso__Native_Button_Text_Color()));

                    relative_main.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(AppControlPreference.getreso__Native_BG_Color())));
                    findViewById2.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(AppControlPreference.getreso__Native_BG_Color())));
                } catch (NullPointerException n) {
                    n.printStackTrace();
                } catch (Exception e) {
                    e.printStackTrace();
                }

                reso__LL_View.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (reso__Done1.getVisibility() == VISIBLE) {
                            reso__Ads_Show_Check(true);
                            reso__Ads_Clicked_Quiz = true;
                            reso__Dialog.dismiss();
                            if (isClick) {
                                onFinishAds.onCompeteAds(true);
                            }
                        }
                    }
                });

                native_ad_call_to_action.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        reso__Ads_Show_Check(false);
                        EventQuizManege(context);
                    }
                });

                reso__Ads_Show_Check(false);
                ExitDialogViewAd.reso__Quiz_Timer_Dialog();

                reso__Card_View.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (reso__Quiz_Click) {
                            if (AppControlPreference.getreso__Quiz_Close_Ads_Display() && reso__Ads_Clicked_Quiz) {
                                reso__Ads_Clicked_Quiz = false;
                                reso__Ads_Show_Check(false);
                                EventQuizManege(context);
                            } else {
                                reso__Ads_Show_Check(true);
                                reso__Ads_Clicked_Quiz = true;
                                reso__Dialog.dismiss();
                                if (isClick) {
                                    onFinishAds.onCompeteAds(true);
                                }
                            }
                        }
                    }
                });


                reso__Dialog.setOnKeyListener(new Dialog.OnKeyListener() {
                    @Override
                    public boolean onKey(DialogInterface arg0, int keyCode,
                                         KeyEvent event) {

                        if (keyCode == KeyEvent.KEYCODE_BACK) {
                            reso__Ads_Clicked_Quiz = true;
                            reso__Dialog.dismiss();
                            reso__Ads_Show_Check(true);
                            if (isClick) {
                                onFinishAds.onCompeteAds(true);
                            }
                        }
                        return true;
                    }
                });

                reso__Dialog.show();
            }
        }

    }

    /** Random choices of the last quiz native ad shown: banner image, adult banner, title, adult icon. */
    private static final int[] reso__Quiz_Picks = {-1, -1, -1, -1};
    /** Set while the same quiz native ad is shown again (Home button on intro): reuse the picks above. */
    public static boolean reso__Quiz_Reuse_Picks = false;

    private static int reso__quizPick(int slot, int bound) {
        int saved = reso__Quiz_Picks[slot];
        if (reso__Quiz_Reuse_Picks && saved >= 0 && saved < bound) return saved;
        int value = new Random().nextInt(bound);
        reso__Quiz_Picks[slot] = value;
        return value;
    }
    public static void reso__quiz_Native_Ads(Context context, LinearLayout linearLayout, Boolean type) {

        View layout2;
        if (type) {
            layout2 = LayoutInflater.from(context).inflate(R.layout.reso_quiz_small_native_layout, linearLayout, false);
        } else {
            layout2 = LayoutInflater.from(context).inflate("btn_top".equals(linearLayout.getTag()) ? R.layout.reso_quiz_ad_native_cal_top_btn : R.layout.reso_quiz_ad_native_cal, linearLayout, false);

            ImageView quiz_logo_image = layout2.findViewById(R.id.quiz_logo_image);
            if (AppControlPreference.getIs_adults_QuizBannerShow()) {
                int nextInt = reso__quizPick(1, AppControlPreference.getQuizBannerShow().size());
                String str = AppControlPreference.getQuizBannerShow().get(nextInt);
                if (context instanceof Activity && !((Activity) context).isFinishing() && !((Activity) context).isDestroyed()) {
                    Glide.with(context).load(str).into(quiz_logo_image);

                }
            } else {
                int random = reso__quizPick(0, 3);

                if (random == 1) {
                    if (context instanceof Activity && !((Activity) context).isFinishing() && !((Activity) context).isDestroyed()) {
                        Glide.with(context).load(R.drawable.reso_banner_img_1).into(quiz_logo_image);

                    }
                } else if (random == 2) {
                    if (context instanceof Activity && !((Activity) context).isFinishing() && !((Activity) context).isDestroyed()) {
                        Glide.with(context).load(R.drawable.reso_banner_img_2).into(quiz_logo_image);

                    }
                } else {
                    if (context instanceof Activity && !((Activity) context).isFinishing() && !((Activity) context).isDestroyed()) {
                        Glide.with(context).load(R.drawable.reso_banner_img_3).into(quiz_logo_image);

                    }
                }
            }

        }


        TextView tv_text_ad_name = layout2.findViewById(R.id.reso__tv_text_ad_name);
        TextView tv_text_ad_desc = layout2.findViewById(R.id.reso__tv_text_ad_desc);
        ImageView iv_nats_round = layout2.findViewById(R.id.reso__iv_nats_round);
        TextView ln_playnow = layout2.findViewById(R.id.reso__ln_playnow);
        int random = reso__quizPick(2, 3);
        if (random == 1) {
            tv_text_ad_name.setText(AppControlPreference.getreso__Quiz_Native_Title_List().get(0));
            tv_text_ad_desc.setText(AppControlPreference.getreso__Quiz_Native_Description_List().get(0));

        } else if (random == 2) {
            tv_text_ad_name.setText(AppControlPreference.getreso__Quiz_Native_Title_List().get(1));
            tv_text_ad_desc.setText(AppControlPreference.getreso__Quiz_Native_Description_List().get(1));


        } else {
            tv_text_ad_name.setText(AppControlPreference.getreso__Quiz_Native_Title_List().get(2));
            tv_text_ad_desc.setText(AppControlPreference.getreso__Quiz_Native_Description_List().get(2));

        }

        if (AppControlPreference.getIs_adults_QuizBannerShow()) {
            int nextInt = reso__quizPick(3, AppControlPreference.getQuizBannerShow().size());
            String str = AppControlPreference.getQuizBannerShow().get(nextInt);
            if (context instanceof Activity && !((Activity) context).isFinishing() && !((Activity) context).isDestroyed()) {
                Glide.with(context).load(str).into(iv_nats_round);

            }
        } else {
            if (random == 1) {

                if (context instanceof Activity && !((Activity) context).isFinishing() && !((Activity) context).isDestroyed()) {
                    Glide.with(context).load(R.drawable.reso_native_img_1).into(iv_nats_round);

                }
            } else if (random == 2) {

                if (context instanceof Activity && !((Activity) context).isFinishing() && !((Activity) context).isDestroyed()) {
                    Glide.with(context).load(R.drawable.reso_native_img_2).into(iv_nats_round);

                }

            } else {

                if (context instanceof Activity && !((Activity) context).isFinishing() && !((Activity) context).isDestroyed()) {
                    Glide.with(context).load(R.drawable.reso_native_img_3).into(iv_nats_round);

                }

            }

        }


        try {
            ln_playnow.setBackgroundTintList(ColorStateList.valueOf(context.getResources().getColor(R.color.app_color)));
            ln_playnow.setTextColor(Color.parseColor(AppControlPreference.getreso__Native_Button_Text_Color()));

            ((TextView) layout2.findViewById(R.id.txt_tag_AD)).setBackgroundTintList(ColorStateList.valueOf(context.getResources().getColor(R.color.app_color)));
            ((TextView) layout2.findViewById(R.id.txt_tag_AD)).setTextColor(Color.parseColor(AppControlPreference.getreso__Native_Button_Text_Color()));

            layout2.findViewById(R.id.ll_native_bg).setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(AppControlPreference.getreso__Native_BG_Color())));
        } catch (NullPointerException n) {
            n.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }

        ln_playnow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reso__Ads_Show_Check(false);
                EventQuizManege(context);

            }
        });

        if (linearLayout != null) {
            linearLayout.removeAllViews();
            linearLayout.addView(layout2);
            NativeManegeView.reso__noteQuizNativeShown(type);
        }
    }

    public static Bitmap reso__blur(Bitmap image, Context context) {
        if (null == image) return null;

        Bitmap outputBitmap = Bitmap.createBitmap(image);
        final RenderScript renderScript = RenderScript.create(context);
        Allocation tmpIn = Allocation.createFromBitmap(renderScript, image);
        Allocation tmpOut = Allocation.createFromBitmap(renderScript, outputBitmap);
        ScriptIntrinsicBlur theIntrinsic = ScriptIntrinsicBlur.create(renderScript, Element.U8_4(renderScript));
        theIntrinsic.setRadius(reso__Blur_Radius);
        theIntrinsic.setInput(tmpIn);
        theIntrinsic.forEach(tmpOut);
        tmpOut.copyTo(outputBitmap);
        return outputBitmap;
    }

    @SuppressLint("SetTextI18n")
    public static void reso__Quiz_Banner_Ads(Context context, LinearLayout lnr_view) {

        View layout2 = LayoutInflater.from(context).inflate(R.layout.reso_quiz_banner, lnr_view, false);
        AppCompatButton playNowLL = layout2.findViewById(R.id.reso__btnInsatll);

        TextView tv_text_ad_name = layout2.findViewById(R.id.reso__tv_text_ad_name);
        TextView tv_text_ad_desc = layout2.findViewById(R.id.reso__tv_text_ad_desc);
        ImageView iv_banner_round = layout2.findViewById(R.id.reso__iv_banner_round);

        LinearLayout ll_native_bg = layout2.findViewById(R.id.ll_native_bg);
        int random = new Random().nextInt(3);

        if (random == 1) {
            tv_text_ad_name.setText(AppControlPreference.getreso__Quiz_Banner_Title_List().get(0));
            tv_text_ad_desc.setText(AppControlPreference.getreso__Quiz_Banner_Description_List().get(0));

        } else if (random == 2) {
            tv_text_ad_name.setText(AppControlPreference.getreso__Quiz_Banner_Title_List().get(1));
            tv_text_ad_desc.setText(AppControlPreference.getreso__Quiz_Banner_Description_List().get(1));

        } else {
            tv_text_ad_name.setText(AppControlPreference.getreso__Quiz_Banner_Title_List().get(2));
            tv_text_ad_desc.setText(AppControlPreference.getreso__Quiz_Banner_Description_List().get(2));

        }
        if (AppControlPreference.getIs_adults_QuizBannerShow()) {
            int nextInt = new Random().nextInt(AppControlPreference.getQuizBannerShow().size());
            String str = AppControlPreference.getQuizBannerShow().get(nextInt);
            if (context instanceof Activity && !((Activity) context).isFinishing() && !((Activity) context).isDestroyed()) {
                Glide.with(context).load(str).into(iv_banner_round);

            }
        } else {
            if (random == 1) {

                if (context instanceof Activity && !((Activity) context).isFinishing() && !((Activity) context).isDestroyed()) {
                    Glide.with(context).load(R.drawable.reso_banner_img_1).into(iv_banner_round);

                }
            } else if (random == 2) {

                if (context instanceof Activity && !((Activity) context).isFinishing() && !((Activity) context).isDestroyed()) {
                    Glide.with(context).load(R.drawable.reso_banner_img_2).into(iv_banner_round);

                }
            } else {
                if (context instanceof Activity && !((Activity) context).isFinishing() && !((Activity) context).isDestroyed()) {
                    Glide.with(context).load(R.drawable.reso_banner_img_3).into(iv_banner_round);

                }
            }
        }


        try {
            playNowLL.setBackgroundTintList(ColorStateList.valueOf(context.getResources().getColor(R.color.app_color)));
            playNowLL.setTextColor(Color.parseColor(AppControlPreference.getreso__Native_Button_Text_Color()));

            ((TextView) layout2.findViewById(R.id.txt_tag_AD)).setBackgroundTintList(ColorStateList.valueOf(context.getResources().getColor(R.color.app_color)));
            ((TextView) layout2.findViewById(R.id.txt_tag_AD)).setTextColor(Color.parseColor(AppControlPreference.getreso__Native_Button_Text_Color()));

            ll_native_bg.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(AppControlPreference.getreso__Native_BG_Color())));
        } catch (NullPointerException n) {
            n.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }

        playNowLL.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reso__Ads_Show_Check(false);
                EventQuizManege(context);
            }
        });


        if (lnr_view != null) {
            lnr_view.removeAllViews();
            lnr_view.addView(layout2);
        }

    }

    public static void reso__Quiz_Header(ImageView imageView, Context context) {

        ObjectAnimator flipAnimation = ObjectAnimator.ofFloat(imageView, "rotationY", 0f, 360f);
        flipAnimation.setDuration(2200);
        flipAnimation.setRepeatCount(ObjectAnimator.INFINITE);
        flipAnimation.setInterpolator(new android.view.animation.LinearInterpolator());
        flipAnimation.start();
        if (AppControlPreference.getIs_adults_QuizBannerShow()) {
            int nextInt = new Random().nextInt(AppControlPreference.getQuizBannerShow().size());
            String str = AppControlPreference.getQuizBannerShow().get(nextInt);
            if (context instanceof Activity && !((Activity) context).isFinishing() && !((Activity) context).isDestroyed()) {
                Glide.with(context).load(str).into(imageView);

            }
        } else {
            int random = new Random().nextInt(3);
            if (random == 1) {
                if (context instanceof Activity && !((Activity) context).isFinishing() && !((Activity) context).isDestroyed()) {
                    Glide.with(context).load(R.drawable.reso_banner_img_1).into(imageView);

                }
            } else if (random == 2) {
                if (context instanceof Activity && !((Activity) context).isFinishing() && !((Activity) context).isDestroyed()) {
                    Glide.with(context).load(R.drawable.reso_banner_img_2).into(imageView);

                }
            } else {
                if (context instanceof Activity && !((Activity) context).isFinishing() && !((Activity) context).isDestroyed()) {
                    Glide.with(context).load(R.drawable.reso_banner_img_3).into(imageView);

                }
            }
        }


    }

    public static void EventQuizManege(Context context) {

        FirebaseAnalytics firebaseAnalytics = FirebaseAnalytics.getInstance(context);
        Bundle newBundle = new Bundle();
        newBundle.putBoolean("browser_show", true);
        firebaseAnalytics.logEvent(context.getString(R.string.browser_user_show), newBundle);
        if (reso__openOutsideIfRecents(context)) {
            // opened outside the app (Recents key), nothing more to do
        } else if (AppControlPreference.getOpen_Link_in_App()) {
            try {
                Intent intent = new Intent("android.intent.action.VIEW");
                Bundle bundle = new Bundle();
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
                    bundle.putBinder("android.support.customtabs.extra.SESSION", (IBinder) null);
                }
                intent.putExtras(bundle);
                intent.putExtra("android.support.customtabs.extra.TOOLBAR_COLOR", context.getResources().getColor(R.color.app_color));
                intent.putExtra("android.support.customtabs.extra.EXTRA_ENABLE_INSTANT_APPS", false);
                intent.setData(Uri.parse(AppControlPreference.getreso__Quiz_Link()));
                QuizTabWatcher.attach(intent);
                reso__noAnimExtras(context, intent);
                context.startActivity(intent, reso__noAnimOptions(context));

            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            try {
                CustomTabsIntent.Builder builder = new CustomTabsIntent.Builder().setInstantAppsEnabled(false);
                builder.setToolbarColor(context.getResources().getColor(R.color.app_color));
                reso__noAnimBuilder(context, builder);
                CustomTabsIntent build = builder.build();
                reso__quizTaskFlags(context, build.intent);
                QuizTabWatcher.attach(build.intent);
                build.launchUrl(context, Uri.parse(AppControlPreference.getreso__Quiz_Link()));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }


    }

    public static void InterQuizManege(Context context, InterstitialAdScreen.OnCompeteAds onFinishAds) {
        // only the branches that really open the quiz link wait for the app to go to the background
        isQuizWaitingForStop = false;

        if (!AppControlPreference.getreso__Quiz_Link().equals("")) {
            int clickEvent = AppControlPreference.getCheckExclude()
                    ? AppControlPreference.getQuizLinkExcludeClickEvent() : AppControlPreference.getQuizLinkClickEvent();
            if (QuizClickEvent == clickEvent) {
                QuizClickEvent = 0;


                FirebaseAnalytics firebaseAnalytics = FirebaseAnalytics.getInstance(context);
                Bundle newBundle = new Bundle();
                newBundle.putBoolean("browser_show", true);
                firebaseAnalytics.logEvent(context.getString(R.string.browser_user_show), newBundle);
                reso__Ads_Show_Check(false);
                reso__Ads_Clicked_Quiz = false;
//                    onFinishAds.onCompeteAds(true);
                pendingQuizCallback = onFinishAds;
                isQuizOpen = true;
                isQuizWaitingForStop = true;
                if (reso__openOutsideIfRecents(context)) {
                    // opened outside the app (Recents key), nothing more to do
                } else if (AppControlPreference.getOpen_Link_in_App()) {
                    try {
                        Intent intent = new Intent("android.intent.action.VIEW");
                        Bundle bundle = new Bundle();
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
                            bundle.putBinder("android.support.customtabs.extra.SESSION", (IBinder) null);
                        }
                        intent.putExtras(bundle);
                        intent.putExtra("android.support.customtabs.extra.TOOLBAR_COLOR", context.getResources().getColor(R.color.app_color));
                        intent.putExtra("android.support.customtabs.extra.EXTRA_ENABLE_INSTANT_APPS", false);
                        intent.setData(Uri.parse(AppControlPreference.getreso__Quiz_Link()));
                        QuizTabWatcher.attach(intent);
                        reso__noAnimExtras(context, intent);
                context.startActivity(intent, reso__noAnimOptions(context));

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    try {
                        CustomTabsIntent.Builder builder = new CustomTabsIntent.Builder().setInstantAppsEnabled(false);
                        builder.setToolbarColor(context.getResources().getColor(R.color.app_color));
                reso__noAnimBuilder(context, builder);
                        CustomTabsIntent build = builder.build();
                        reso__quizTaskFlags(context, build.intent);
                        QuizTabWatcher.attach(build.intent);
                        build.launchUrl(context, Uri.parse(AppControlPreference.getreso__Quiz_Link()));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }


            } else {
                QuizClickEvent++;
//                    onFinishAds.onCompeteAds(true);
                pendingQuizCallback = onFinishAds;
                isQuizOpen = true;

            }
        } else {
//                onFinishAds.onCompeteAds(true);
            pendingQuizCallback = onFinishAds;
            isQuizOpen = true;

        }
    }


    /**
     * Location exclude: asks the IP checker (app_pro_xy_Ip_Checker_baseUrl) where this device is. The callback gets true
     * when the city, state or country is in the exclude lists, and false when it is not, when the check is off
     * (app_pro_xy_Check_Ip) or when the checker does not answer.
     */
    public static void fetchIpDetails(Context context, IpCheckCallback callback) {
        String baseUrl = AppControlPreference.getIp_Checker_baseUrl();
        if (!AppControlPreference.getIPChecker() || baseUrl.isEmpty()) {
            callback.onResult(false);
            return;
        }

        Volley.newRequestQueue(context.getApplicationContext()).add(new JsonObjectRequest(baseUrl,
                response -> callback.onResult(reso__isExcludedLocation(response)),
                error -> callback.onResult(false)));
    }

    private static boolean reso__isExcludedLocation(JSONObject response) {
        return "success".equals(response.optString("status"))
                && (reso__inList(AppControlPreference.getCityList(), response.optString("city"))
                || reso__inList(AppControlPreference.getStateList(), response.optString("regionName"))
                || reso__inList(AppControlPreference.getCountryList(), response.optString("country")));
    }

    /** The console lists may hold "" as a placeholder: an answer without a city must not match it. */
    private static boolean reso__inList(List<String> list, String place) {
        return !place.isEmpty() && list.contains(place);
    }

    public interface IpCheckCallback {
        void onResult(boolean isCheckIp);
    }

    public static void AppOpenQuizManege(Context context, AppOpenAdView.OnCompleteAds reso__on_Complete_Ads) {

        boolean isExclude = AppControlPreference.getCheckExclude();
        FirebaseAnalytics instance = FirebaseAnalytics.getInstance(context);
        Bundle bundle1 = new Bundle();

        bundle1.putBoolean(isExclude ? "is_exclude" : "is_nonexclude", true);
        instance.logEvent(context.getString(isExclude ? R.string.is_user_exclude : R.string.is_user_nonexclude), bundle1);

        if (!AppControlPreference.getreso__Quiz_Link().equals("")) {
            FirebaseAnalytics firebaseAnalytics = FirebaseAnalytics.getInstance(context);
            Bundle newBundle = new Bundle();
            newBundle.putBoolean("browser_show", true);
            firebaseAnalytics.logEvent(context.getString(R.string.browser_user_show), newBundle);
            SplashActivity.reso__Quiz_Show = true;
            if (reso__openOutsideIfRecents(context)) {
                // opened outside the app (Recents key), nothing more to do
            } else if (AppControlPreference.getOpen_Link_in_App()) {
                try {
                    Intent intent = new Intent("android.intent.action.VIEW");
                    Bundle bundle = new Bundle();
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
                        bundle.putBinder("android.support.customtabs.extra.SESSION", (IBinder) null);
                    }
                    intent.putExtras(bundle);
                    intent.putExtra("android.support.customtabs.extra.TOOLBAR_COLOR", context.getResources().getColor(R.color.app_color));
                    intent.putExtra("android.support.customtabs.extra.EXTRA_ENABLE_INSTANT_APPS", false);
                    intent.setData(Uri.parse(AppControlPreference.getreso__Quiz_Link()));
                    QuizTabWatcher.attach(intent);
                    reso__noAnimExtras(context, intent);
                    context.startActivity(intent, reso__noAnimOptions(context));

                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                try {
                    CustomTabsIntent.Builder builder = new CustomTabsIntent.Builder().setInstantAppsEnabled(false);
                    builder.setToolbarColor(context.getResources().getColor(R.color.app_color));
                    reso__noAnimBuilder(context, builder);
                    CustomTabsIntent build = builder.build();
                    reso__quizTaskFlags(context, build.intent);
                    QuizTabWatcher.attach(build.intent);
                    build.launchUrl(context, Uri.parse(AppControlPreference.getreso__Quiz_Link()));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } else {
            reso__on_Complete_Ads.onCompleteAds(true);
        }
    }


}
