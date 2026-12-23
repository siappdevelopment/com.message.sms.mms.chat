package com.message.sms.mms.chat.intro

import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import com.message.sms.mms.chat.Activity.BaseActivity
import com.message.sms.mms.chat.Activity.HomeLaunchScreen
import com.message.sms.mms.chat.activities.MainActivity
import com.message.sms.mms.chat.R
import com.message.sms.mms.chat.adsmanege.AppControlPreference
import com.message.sms.mms.chat.adsmanege.AppControllerManege
import com.message.sms.mms.chat.adsmanege.CommonAds
import com.message.sms.mms.chat.adsmanege.InterstitialAdScreen
import com.message.sms.mms.chat.adsmanege.InterstitialAdScreen.OnCompeteAds
import com.message.sms.mms.chat.databinding.ActivityIntroTwoBinding
import kotlin.jvm.java

class IntroTwoActivity :  BaseActivity() {

    lateinit var binding: ActivityIntroTwoBinding
    var is_selected: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIntroTwoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                backClick()
            }
        })

        binding.btnContinue.setOnClickListener {
            if (is_selected) {
                InterstitialAdScreen.reso__Fullscreen_ADS_Display(
                    this@IntroTwoActivity,
                    object : OnCompeteAds {
                        override fun onCompeteAds(b: Boolean) {
                            if (AppControlPreference.getDefaultPermission()) {
                                if (AppControlPreference.getDefaultPermissionCancel()) {
                                    if (AppControlPreference.getreso__Intro_Screen_Display() == 2) {
                                        startActivity(Intent(this@IntroTwoActivity, MainActivity::class.java))
                                    } else {
                                        startActivity(Intent(this@IntroTwoActivity, IntroDesignThreeScreen::class.java))
                                    }
                                } else {
                                    if (AppControlPreference.getInsideHomeCount()){
                                        if (AppControlPreference.getreso__Intro_Screen_Display() == 2) {
                                            AppControlPreference.setIntroLauncher(false)
                                            AppControlPreference.setIntroCounts(true)

                                            val intent = Intent(this@IntroTwoActivity, HomeLaunchScreen::class.java)
                                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                            startActivity(intent)
                                        } else {
                                            startActivity(Intent(this@IntroTwoActivity,
                                                IntroDesignThreeScreen::class.java))

                                        }
                                    } else{
                                        if (AppControlPreference.getreso__Intro_Screen_Display() == 2) {
                                            AppControlPreference.setIntroLauncher(false)
                                            val intent = Intent(this@IntroTwoActivity, HomeLaunchScreen::class.java)
                                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                            startActivity(intent)

                                        } else {
                                            startActivity(Intent(this@IntroTwoActivity, IntroDesignThreeScreen::class.java))

                                        }
                                    }
                                }
                            } else {
                                if (AppControlPreference.getreso__Intro_Screen_Display() == 2) {

                                        startActivity(
                                            Intent(
                                                this@IntroTwoActivity,
                                                MainActivity::class.java
                                            )
                                        )



                                } else {
                                    startActivity(Intent(this@IntroTwoActivity, IntroDesignThreeScreen::class.java))

                                }
                            }
                        }
                    },
                    false
                )
            } else {
                Toast.makeText(this@IntroTwoActivity,"Please Select Your Gender", Toast.LENGTH_SHORT).show()
            }

        }

        // intro option ad (intro_option_ad_show / Option_AD_Show_List): the option is selected after the ad
        binding.llIntroFemale.setOnClickListener {
            CommonAds.showIntroOptionAd(this) {
                is_selected = true
                unselection()
                Selection(binding.radioIntroFemale)
            }
        }

        binding.llIntroMale.setOnClickListener {
            CommonAds.showIntroOptionAd(this) {
                is_selected = true
                unselection()
                Selection(binding.radioIntroMale)
            }
        }

    }

    private fun unselection () {
        binding.radioIntroFemale.setImageResource(R.drawable.ic_unselected_lang)
        binding.radioIntroMale.setImageResource(R.drawable.ic_unselected_lang)
    }

    private fun Selection (imageView: ImageView) {
        imageView.setImageResource(R.drawable.ic_selected_lang)
    }

    override fun onResume() {
        super.onResume()
        // an option ad closing resumes this screen: keep the option that is about to be selected
        overridePendingTransition(0, 0)
    }

    private fun backClick() {
        InterstitialAdScreen.reso__Back_Fullscreen_ADS_Display(this, object : OnCompeteAds {
            override fun onCompeteAds(b: Boolean) {
                finish()
            }
        })
    }
}