package com.message.sms.mms.chat.intro;

import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;


import com.message.sms.mms.chat.Activity.BaseActivity;
import com.message.sms.mms.chat.Activity.HomeLaunchScreen;

import com.message.sms.mms.chat.activities.MainActivity;
import com.message.sms.mms.chat.R;
import com.message.sms.mms.chat.adsmanege.AppControlPreference;
import com.message.sms.mms.chat.adsmanege.AppControllerManege;
import com.message.sms.mms.chat.adsmanege.CommonAds;
import com.message.sms.mms.chat.adsmanege.InterstitialAdScreen;
import com.message.sms.mms.chat.databinding.ActivityIntroDesignFiveScreenBinding;


public class IntroDesignFiveScreen extends BaseActivity {
    boolean isSelectedIntro = false;
    ActivityIntroDesignFiveScreenBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityIntroDesignFiveScreenBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                backClick();
            }
        });

        findViewById(R.id.btnNext).setOnClickListener(v -> {
            if (isSelectedIntro) {
                InterstitialAdScreen.reso__Fullscreen_ADS_Display(IntroDesignFiveScreen.this, new InterstitialAdScreen.OnCompeteAds() {
                    @Override
                    public void onCompeteAds(boolean b) {
                        if (AppControlPreference.getDefaultPermission()) {
                            if (AppControlPreference.getDefaultPermissionCancel()) {
                                if (AppControlPreference.getreso__Intro_Screen_Display() == 5) {
                                    startActivity(new Intent(IntroDesignFiveScreen.this, MainActivity.class));
                                } else {
                                    startActivity(new Intent(IntroDesignFiveScreen.this, IntroDesignSixScreen.class));
                                }
                            } else {
                                if (AppControlPreference.getInsideHomeCount()) {
                                    if (AppControlPreference.getreso__Intro_Screen_Display() == 5) {


                                        AppControlPreference.setIntroLauncher(false);
                                        AppControlPreference.setIntroCounts(true);

                                        Intent intent = new Intent(IntroDesignFiveScreen.this, HomeLaunchScreen.class);
                                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                        startActivity(intent);
                                    } else {
                                        startActivity(new Intent(IntroDesignFiveScreen.this, IntroDesignSixScreen.class));

                                    }
                                } else {
                                    if (AppControlPreference.getreso__Intro_Screen_Display() == 5) {
                                        AppControlPreference.setIntroLauncher(false);
                                        Intent intent = new Intent(IntroDesignFiveScreen.this, HomeLaunchScreen.class);
                                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                        startActivity(intent);

                                    } else {
                                        startActivity(new Intent(IntroDesignFiveScreen.this, IntroDesignSixScreen.class));
                                    }
                                }
                            }
                        } else {
                            if (AppControlPreference.getreso__Intro_Screen_Display() == 5) {
                                startActivity(new Intent(IntroDesignFiveScreen.this, MainActivity.class));
                            } else {
                                startActivity(new Intent(IntroDesignFiveScreen.this, IntroDesignSixScreen.class));
                            }
                        }
                    }
                }, false);
            } else {
                Toast.makeText(this, "Please Select Your Watch Category", Toast.LENGTH_SHORT).show();
            }
        });

        binding.llIntroWatchCategory1.setOnClickListener(view -> {
            CommonAds.showIntroOptionAd(this, () -> {
                isSelectedIntro = true;
                unSelectedIntro();
                selectedIntro(binding.radioIntroWatchCategory1);
            });
        });

        binding.llIntroWatchCategory2.setOnClickListener(view -> {
            CommonAds.showIntroOptionAd(this, () -> {
                isSelectedIntro = true;
                unSelectedIntro();
                selectedIntro(binding.radioIntroWatchCategory2);
            });
        });

        binding.llIntroWatchCategory3.setOnClickListener(view -> {
            CommonAds.showIntroOptionAd(this, () -> {
                isSelectedIntro = true;
                unSelectedIntro();
                selectedIntro(binding.radioIntroWatchCategory3);
            });
        });

        binding.llIntroWatchCategory4.setOnClickListener(view -> {
            CommonAds.showIntroOptionAd(this, () -> {
                isSelectedIntro = true;
                unSelectedIntro();
                selectedIntro(binding.radioIntroWatchCategory4);
            });
        });

        binding.llIntroWatchCategory5.setOnClickListener(view -> {
            CommonAds.showIntroOptionAd(this, () -> {
                isSelectedIntro = true;
                unSelectedIntro();
                selectedIntro(binding.radioIntroWatchCategory5);
            });
        });

        binding.llIntroWatchCategory6.setOnClickListener(view -> {
            CommonAds.showIntroOptionAd(this, () -> {
                isSelectedIntro = true;
                unSelectedIntro();
                selectedIntro(binding.radioIntroWatchCategory6);
            });
        });

    }

    private void selectedIntro(ImageView image1) {
        image1.setImageDrawable(getResources().getDrawable(R.drawable.ic_selected_lang));
    }

    private void unSelectedIntro() {
        binding.radioIntroWatchCategory1.setImageDrawable(getResources().getDrawable(R.drawable.ic_unselected_lang));
        binding.radioIntroWatchCategory2.setImageDrawable(getResources().getDrawable(R.drawable.ic_unselected_lang));
        binding.radioIntroWatchCategory3.setImageDrawable(getResources().getDrawable(R.drawable.ic_unselected_lang));
        binding.radioIntroWatchCategory4.setImageDrawable(getResources().getDrawable(R.drawable.ic_unselected_lang));
        binding.radioIntroWatchCategory5.setImageDrawable(getResources().getDrawable(R.drawable.ic_unselected_lang));
        binding.radioIntroWatchCategory6.setImageDrawable(getResources().getDrawable(R.drawable.ic_unselected_lang));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // an option ad closing resumes this screen: keep the option that is about to be selected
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
