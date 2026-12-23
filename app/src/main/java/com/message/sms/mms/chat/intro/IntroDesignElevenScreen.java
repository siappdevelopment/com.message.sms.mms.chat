package com.message.sms.mms.chat.intro;

import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;

import androidx.activity.OnBackPressedCallback;

import com.bumptech.glide.Glide;

import com.message.sms.mms.chat.Activity.BaseActivity;
import com.message.sms.mms.chat.Activity.HomeLaunchScreen;

import com.message.sms.mms.chat.activities.MainActivity;
import com.message.sms.mms.chat.R;
import com.message.sms.mms.chat.adsmanege.AppControlPreference;
import com.message.sms.mms.chat.adsmanege.AppControllerManege;
import com.message.sms.mms.chat.adsmanege.InterstitialAdScreen;
import com.message.sms.mms.chat.databinding.ActivityIntroDesignElevenScreenBinding;

import java.util.List;
import java.util.Random;

public class IntroDesignElevenScreen extends BaseActivity {

    ActivityIntroDesignElevenScreenBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityIntroDesignElevenScreenBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                backClick();
            }
        });

        findViewById(R.id.btnNext).setOnClickListener(v -> {
            InterstitialAdScreen.reso__Fullscreen_ADS_Display(IntroDesignElevenScreen.this, new InterstitialAdScreen.OnCompeteAds() {
                @Override
                public void onCompeteAds(boolean b) {
                    if (AppControlPreference.getDefaultPermission()) {
                        if (AppControlPreference.getDefaultPermissionCancel()) {
                            if (AppControlPreference.getreso__Intro_Screen_Display() == 11) {
                                startActivity(new Intent(IntroDesignElevenScreen.this, MainActivity.class));
                            } else {
                                startActivity(new Intent(IntroDesignElevenScreen.this, IntroDesignTwelveScreen.class));
                            }
                        } else {
                            if (AppControlPreference.getInsideHomeCount()) {
                                if (AppControlPreference.getreso__Intro_Screen_Display() == 11) {

                                    AppControlPreference.setIntroLauncher(false);
                                    AppControlPreference.setIntroCounts(true);

                                    Intent intent = new Intent(IntroDesignElevenScreen.this, HomeLaunchScreen.class);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(intent);
                                } else {
                                    startActivity(new Intent(IntroDesignElevenScreen.this, IntroDesignTwelveScreen.class));

                                }
                            } else {
                                if (AppControlPreference.getreso__Intro_Screen_Display() == 11) {
                                    AppControlPreference.setIntroLauncher(false);
                                    Intent intent = new Intent(IntroDesignElevenScreen.this, HomeLaunchScreen.class);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(intent);

                                } else {
                                    startActivity(new Intent(IntroDesignElevenScreen.this, IntroDesignTwelveScreen.class));
                                }
                            }
                        }
                    } else {
                        if (AppControlPreference.getreso__Intro_Screen_Display() == 11) {


                            startActivity(new Intent(IntroDesignElevenScreen.this, MainActivity.class));


                        } else {
                            startActivity(new Intent(IntroDesignElevenScreen.this, IntroDesignTwelveScreen.class));
                        }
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
                        .into(binding.imgIntroEleven);
            }
        } else {
            binding.imgIntroEleven.setImageResource(R.drawable.img_intro_1);
        }
        binding.imgIntroEleven.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                InterstitialAdScreen.reso__Fullscreen_ADS_Display(IntroDesignElevenScreen.this, new InterstitialAdScreen.OnCompeteAds() {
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
