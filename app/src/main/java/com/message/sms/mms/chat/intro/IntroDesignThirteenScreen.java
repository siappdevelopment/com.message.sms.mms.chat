package com.message.sms.mms.chat.intro;

import static android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK;
import static android.content.Intent.FLAG_ACTIVITY_NEW_TASK;

import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.OnBackPressedCallback;

import com.bumptech.glide.Glide;

import com.message.sms.mms.chat.Activity.BaseActivity;
import com.message.sms.mms.chat.Activity.HomeLaunchScreen;

import com.message.sms.mms.chat.activities.MainActivity;
import com.message.sms.mms.chat.R;
import com.message.sms.mms.chat.adsmanege.AppControlPreference;
import com.message.sms.mms.chat.adsmanege.AppControllerManege;
import com.message.sms.mms.chat.adsmanege.InterstitialAdScreen;

import java.util.List;
import java.util.Random;

public class IntroDesignThirteenScreen extends BaseActivity {

    ImageView img_intro_thirteen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intro_design_thirteen_screen);

        img_intro_thirteen = findViewById(R.id.img_intro_thirteen);

        if (AppControlPreference.getInsideHomeCounter() == 1) {
            startActivity(new Intent(IntroDesignThirteenScreen.this, HomeLaunchScreen.class)
                    .addFlags(FLAG_ACTIVITY_CLEAR_TASK | FLAG_ACTIVITY_NEW_TASK));
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                backClick();
            }
        });

        findViewById(R.id.btnNext).setOnClickListener(v -> {
            InterstitialAdScreen.reso__Fullscreen_ADS_Display(IntroDesignThirteenScreen.this, new InterstitialAdScreen.OnCompeteAds() {
                @Override
                public void onCompeteAds(boolean b) {

                    if (AppControlPreference.getDefaultPermission()) {
                        if (AppControlPreference.getDefaultPermissionCancel()) {
                            startActivity(new Intent(IntroDesignThirteenScreen.this, MainActivity.class));
                        } else {
                            if (AppControlPreference.getInsideHomeCount()) {

                                AppControlPreference.setIntroLauncher(false);
                                AppControlPreference.setIntroCounts(true);
                                Intent intent = new Intent(IntroDesignThirteenScreen.this, HomeLaunchScreen.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                            } else {
                                AppControlPreference.setIntroLauncher(false);
                                startActivity(new Intent(IntroDesignThirteenScreen.this, HomeLaunchScreen.class));
                            }
                        }
                    } else {

                            startActivity(new Intent(IntroDesignThirteenScreen.this, MainActivity.class));

                    }
                }
            }, false);
        });

        List<String> bannerList = AppControlPreference.getQuizBannerShow();

        if (AppControlPreference.getis_intro_adults_image()) {
            if (bannerList != null && !bannerList.isEmpty()) {
                Random random = new Random();
                String randomBannerUrl = bannerList.get(random.nextInt(bannerList.size()));

                Glide.with(this)
                        .load(randomBannerUrl)
                        .into(img_intro_thirteen);
            }
        } else {
            img_intro_thirteen.setImageResource(R.drawable.img_intro_3);
        }
        img_intro_thirteen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                InterstitialAdScreen.reso__Fullscreen_ADS_Display(IntroDesignThirteenScreen.this, new InterstitialAdScreen.OnCompeteAds() {
                    @Override
                    public void onCompeteAds(boolean b) {


                    }
                },true);

            }
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        overridePendingTransition(0, 0);
    }

    private void backClick() {
        InterstitialAdScreen.reso__Back_Fullscreen_ADS_Display(this, new InterstitialAdScreen.OnCompeteAds() {
                    @Override
                    public void onCompeteAds(boolean b) {
                        finish();
                    }
                }
        );
    }
}
