package com.message.sms.mms.chat.intro;


import android.content.Intent;
import android.os.Bundle;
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
import com.message.sms.mms.chat.databinding.ActivityIntroDesignThreeScreenBinding;

public class IntroDesignThreeScreen extends BaseActivity {

    boolean isSelectedIntro = false;
    ActivityIntroDesignThreeScreenBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityIntroDesignThreeScreenBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                backClick();
            }
        });

        findViewById(R.id.btnNext).setOnClickListener(v -> {
            if (isSelectedIntro) {
                InterstitialAdScreen.reso__Fullscreen_ADS_Display(IntroDesignThreeScreen.this, new InterstitialAdScreen.OnCompeteAds() {
                    @Override
                    public void onCompeteAds(boolean b) {
                        if (AppControlPreference.getDefaultPermission()) {
                            if (AppControlPreference.getDefaultPermissionCancel()) {
                                if (AppControlPreference.getreso__Intro_Screen_Display() == 3) {
                                    startActivity(new Intent(IntroDesignThreeScreen.this, MainActivity.class));
                                } else {
                                    startActivity(new Intent(IntroDesignThreeScreen.this, IntroDesignFourScreen.class));
                                }
                            } else {
                                if (AppControlPreference.getInsideHomeCount()) {
                                    if (AppControlPreference.getreso__Intro_Screen_Display() == 3) {


                                        AppControlPreference.setIntroLauncher(false);
                                        AppControlPreference.setIntroCounts(true);
                                        Intent intent = new Intent(IntroDesignThreeScreen.this, HomeLaunchScreen.class);
                                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                        startActivity(intent);
                                    } else {
                                        startActivity(new Intent(IntroDesignThreeScreen.this, IntroDesignFourScreen.class));

                                    }
                                } else {
                                    if (AppControlPreference.getreso__Intro_Screen_Display() == 3) {
                                        AppControlPreference.setIntroLauncher(false);
                                        Intent intent = new Intent(IntroDesignThreeScreen.this, HomeLaunchScreen.class);
                                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                        startActivity(intent);

                                    } else {
                                        startActivity(new Intent(IntroDesignThreeScreen.this, IntroDesignFourScreen.class));
                                    }
                                }
                            }
                        } else {
                            if (AppControlPreference.getreso__Intro_Screen_Display() == 3) {

                                startActivity(new Intent(IntroDesignThreeScreen.this, MainActivity.class));


                            } else {
                                startActivity(new Intent(IntroDesignThreeScreen.this, IntroDesignFourScreen.class));

                            }
                        }
                    }
                }, false);
            } else {
                Toast.makeText(this, "Please Select Your Age Range", Toast.LENGTH_SHORT).show();
            }
        });

        binding.llIntroAgeRange1.setOnClickListener(view -> {
            CommonAds.showIntroOptionAd(this, () -> {
                isSelectedIntro = true;
                unSelectedIntro();
                selectedIntro(binding.radioIntroAgeRange1);
            });
        });

        binding.llIntroAgeRange2.setOnClickListener(view -> {
            CommonAds.showIntroOptionAd(this, () -> {
                isSelectedIntro = true;
                unSelectedIntro();
                selectedIntro(binding.radioIntroAgeRange2);
            });
        });

        binding.llIntroAgeRange3.setOnClickListener(view -> {
            CommonAds.showIntroOptionAd(this, () -> {
                isSelectedIntro = true;
                unSelectedIntro();
                selectedIntro(binding.radioIntroAgeRange3);
            });
        });

        binding.llIntroAgeRange4.setOnClickListener(view -> {
            CommonAds.showIntroOptionAd(this, () -> {
                isSelectedIntro = true;
                unSelectedIntro();
                selectedIntro(binding.radioIntroAgeRange4);
            });
        });

    }

    private void selectedIntro(ImageView image1) {
        image1.setImageDrawable(getResources().getDrawable(R.drawable.ic_selected_lang));
    }

    private void unSelectedIntro() {
        binding.radioIntroAgeRange1.setImageDrawable(getResources().getDrawable(R.drawable.ic_unselected_lang));
        binding.radioIntroAgeRange2.setImageDrawable(getResources().getDrawable(R.drawable.ic_unselected_lang));
        binding.radioIntroAgeRange3.setImageDrawable(getResources().getDrawable(R.drawable.ic_unselected_lang));
        binding.radioIntroAgeRange4.setImageDrawable(getResources().getDrawable(R.drawable.ic_unselected_lang));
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
