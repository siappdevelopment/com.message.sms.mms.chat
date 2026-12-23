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
import com.message.sms.mms.chat.databinding.ActivityIntroDesignFourScreenBinding;


public class IntroDesignFourScreen extends BaseActivity {
    boolean isSelectedIntro = false;
    ActivityIntroDesignFourScreenBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityIntroDesignFourScreenBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                backClick();
            }
        });

        findViewById(R.id.btnNext).setOnClickListener(v -> {
            if (isSelectedIntro) {
                InterstitialAdScreen.reso__Fullscreen_ADS_Display(IntroDesignFourScreen.this, new InterstitialAdScreen.OnCompeteAds() {
                    @Override
                    public void onCompeteAds(boolean b) {

                        if (AppControlPreference.getDefaultPermission()) {
                            if (AppControlPreference.getDefaultPermissionCancel()) {
                                if (AppControlPreference.getreso__Intro_Screen_Display() == 4) {
                                    startActivity(new Intent(IntroDesignFourScreen.this, MainActivity.class));
                                } else {
                                    startActivity(new Intent(IntroDesignFourScreen.this, IntroDesignFiveScreen.class));
                                }
                            } else {
                                if (AppControlPreference.getInsideHomeCount()) {
                                    if (AppControlPreference.getreso__Intro_Screen_Display() == 4) {

                                        AppControlPreference.setIntroLauncher(false);
                                        AppControlPreference.setIntroCounts(true);

                                        Intent intent = new Intent(IntroDesignFourScreen.this, HomeLaunchScreen.class);
                                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                        startActivity(intent);

                                    } else {
                                        startActivity(new Intent(IntroDesignFourScreen.this, IntroDesignFiveScreen.class));

                                    }
                                } else {
                                    if (AppControlPreference.getreso__Intro_Screen_Display() == 4) {
                                        AppControlPreference.setIntroLauncher(false);
                                        Intent intent = new Intent(IntroDesignFourScreen.this, HomeLaunchScreen.class);
                                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                        startActivity(intent);

                                    } else {
                                        startActivity(new Intent(IntroDesignFourScreen.this, IntroDesignFiveScreen.class));
                                    }
                                }
                            }
                        } else {
                            if (AppControlPreference.getreso__Intro_Screen_Display() == 4) {

                                    startActivity(new Intent(IntroDesignFourScreen.this, MainActivity.class));


                            } else {
                                startActivity(new Intent(IntroDesignFourScreen.this, IntroDesignFiveScreen.class));
                            }
                        }
                    }
                }, false);
            } else {
                Toast.makeText(this, "Please Select Your Category", Toast.LENGTH_SHORT).show();
            }
        });

        binding.llIntroCategory1.setOnClickListener(view -> {
            CommonAds.showIntroOptionAd(this, () -> {
                isSelectedIntro = true;
                unSelectedIntro();
                selectedIntro(binding.radioIntroCategory1);
            });
        });

        binding.llIntroCategory2.setOnClickListener(view -> {
            CommonAds.showIntroOptionAd(this, () -> {
                isSelectedIntro = true;
                unSelectedIntro();
                selectedIntro(binding.radioIntroCategory2);
            });
        });

        binding.llIntroCategory3.setOnClickListener(view -> {
            CommonAds.showIntroOptionAd(this, () -> {
                isSelectedIntro = true;
                unSelectedIntro();
                selectedIntro(binding.radioIntroCategory3);
            });
        });

        binding.llIntroCategory4.setOnClickListener(view -> {
            CommonAds.showIntroOptionAd(this, () -> {
                isSelectedIntro = true;
                unSelectedIntro();
                selectedIntro(binding.radioIntroCategory4);
            });
        });

        binding.llIntroCategory5.setOnClickListener(view -> {
            CommonAds.showIntroOptionAd(this, () -> {
                isSelectedIntro = true;
                unSelectedIntro();
                selectedIntro(binding.radioIntroCategory5);
            });
        });

        binding.llIntroCategory6.setOnClickListener(view -> {
            CommonAds.showIntroOptionAd(this, () -> {
                isSelectedIntro = true;
                unSelectedIntro();
                selectedIntro(binding.radioIntroCategory6);
            });
        });

        binding.llIntroCategory7.setOnClickListener(view -> {
            CommonAds.showIntroOptionAd(this, () -> {
                isSelectedIntro = true;
                unSelectedIntro();
                selectedIntro(binding.radioIntroCategory7);
            });
        });

    }

    private void selectedIntro(ImageView image1) {
        image1.setImageDrawable(getResources().getDrawable(R.drawable.ic_selected_lang));
    }

    private void unSelectedIntro() {
        binding.radioIntroCategory1.setImageDrawable(getResources().getDrawable(R.drawable.ic_unselected_lang));
        binding.radioIntroCategory2.setImageDrawable(getResources().getDrawable(R.drawable.ic_unselected_lang));
        binding.radioIntroCategory3.setImageDrawable(getResources().getDrawable(R.drawable.ic_unselected_lang));
        binding.radioIntroCategory4.setImageDrawable(getResources().getDrawable(R.drawable.ic_unselected_lang));
        binding.radioIntroCategory5.setImageDrawable(getResources().getDrawable(R.drawable.ic_unselected_lang));
        binding.radioIntroCategory6.setImageDrawable(getResources().getDrawable(R.drawable.ic_unselected_lang));
        binding.radioIntroCategory7.setImageDrawable(getResources().getDrawable(R.drawable.ic_unselected_lang));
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
