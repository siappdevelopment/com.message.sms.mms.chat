package com.message.sms.mms.chat.intro;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.widget.LinearLayout;
import android.widget.TextView;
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
import com.message.sms.mms.chat.databinding.ActivityIntroDesignSixScreenBinding;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class IntroDesignSixScreen extends BaseActivity {

    public static List<String> list_text = Arrays.asList("OTP Alerts", "Bank Updates", "Personal Chats", "Group Chats", "Spam Blocking", "Scheduled Reminders", "Backup", "Archive", "Contacts", "Offers", "Delivery Updates", "Travel Tickets", "Bill Payments", "Work Messages", "Family", "Friends", "Signatures", "Delayed Sending", "Recycle Bin");
    ActivityIntroDesignSixScreenBinding binding;
    Set<Integer> selectedItems = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityIntroDesignSixScreenBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                backClick();
            }
        });

        findViewById(R.id.btnNext).setOnClickListener(v -> {
            if (selectedItems.isEmpty()) {
                Toast.makeText(this, "Please select Your Interest", Toast.LENGTH_SHORT).show();
            } else {
                InterstitialAdScreen.reso__Fullscreen_ADS_Display(IntroDesignSixScreen.this, new InterstitialAdScreen.OnCompeteAds() {
                    @Override
                    public void onCompeteAds(boolean b) {
                        if (AppControlPreference.getDefaultPermission()) {
                            if (AppControlPreference.getDefaultPermissionCancel()) {
                                if (AppControlPreference.getreso__Intro_Screen_Display() == 6) {
                                    startActivity(new Intent(IntroDesignSixScreen.this, MainActivity.class));
                                } else {
                                    startActivity(new Intent(IntroDesignSixScreen.this, IntroDesignSevenScreen.class));
                                }
                            } else {
                                if (AppControlPreference.getInsideHomeCount()) {
                                    if (AppControlPreference.getreso__Intro_Screen_Display() == 6) {

                                        AppControlPreference.setIntroLauncher(false);
                                        AppControlPreference.setIntroCounts(true);

                                        startActivity(new Intent(IntroDesignSixScreen.this, HomeLaunchScreen.class));

                                        Intent intent = new Intent(IntroDesignSixScreen.this, HomeLaunchScreen.class);
                                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                        startActivity(intent);

                                    } else {
                                        startActivity(new Intent(IntroDesignSixScreen.this, IntroDesignSevenScreen.class));

                                    }
                                } else {
                                    if (AppControlPreference.getreso__Intro_Screen_Display() == 6) {
                                        AppControlPreference.setIntroLauncher(false);
                                        Intent intent = new Intent(IntroDesignSixScreen.this, HomeLaunchScreen.class);
                                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                        startActivity(intent);

                                    } else {
                                        startActivity(new Intent(IntroDesignSixScreen.this, IntroDesignSevenScreen.class));
                                    }
                                }
                            }
                        } else {
                            if (AppControlPreference.getreso__Intro_Screen_Display() == 6) {
                                startActivity(new Intent(IntroDesignSixScreen.this, MainActivity.class));
                            } else {
                                startActivity(new Intent(IntroDesignSixScreen.this, IntroDesignSevenScreen.class));
                            }
                        }
                    }
                }, false);
            }
        });


        LinearLayout.LayoutParams buttonLayoutParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        buttonLayoutParams.setMargins(10, 10, 10, 10);

        for (int i = 0; i < list_text.size(); i++) {
            TextView tv = new TextView(this);

            tv.setText(list_text.get(i));
            tv.setTextSize(14f);
            tv.setGravity(Gravity.CENTER);
            tv.setTextColor(Color.BLACK);
            tv.setBackgroundResource(R.drawable.bg_unselected);
            tv.setPadding(40, 20, 40, 20);
            tv.setLayoutParams(buttonLayoutParams);
            tv.setTag(i);

            tv.setOnClickListener(v -> {
                int position = (int) v.getTag();
                TextView clickedTv = (TextView) v;

                // intro option ad (intro_option_ad_show / Option_AD_Show_List): the chip changes after the ad
                CommonAds.showIntroOptionAd(this, () -> {
                    if (selectedItems.contains(position)) {
                        selectedItems.remove(position);
                        clickedTv.setBackgroundResource(R.drawable.bg_unselected);
                        clickedTv.setTextColor(Color.BLACK);
                    } else {
                        selectedItems.add(position);
                        clickedTv.setBackgroundResource(R.drawable.bg_button);
                        clickedTv.setTextColor(Color.WHITE);
                    }
                });
            });

            binding.vContainer.addView(tv);
        }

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
