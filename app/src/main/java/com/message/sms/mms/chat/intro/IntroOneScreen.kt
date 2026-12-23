package com.message.sms.mms.chat.intro

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.MotionEvent
import androidx.activity.OnBackPressedCallback
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.karumi.dexter.Dexter
import com.karumi.dexter.MultiplePermissionsReport
import com.karumi.dexter.PermissionToken
import com.karumi.dexter.listener.PermissionRequest
import com.karumi.dexter.listener.multi.MultiplePermissionsListener
import com.message.sms.mms.chat.Activity.BaseActivity
import com.message.sms.mms.chat.Activity.HomeLaunchScreen
import com.message.sms.mms.chat.activities.MainActivity
import com.message.sms.mms.chat.intro.LanguageAdapter
import com.message.sms.mms.chat.R
import com.message.sms.mms.chat.adsmanege.AppControlPreference
import com.message.sms.mms.chat.adsmanege.AppControllerManege
import com.message.sms.mms.chat.adsmanege.InterstitialAdScreen
import com.message.sms.mms.chat.adsmanege.InterstitialAdScreen.OnCompeteAds
import com.message.sms.mms.chat.databinding.ActivityIntroOneScreenBinding
import com.message.sms.mms.chat.model.LanguageModel

class IntroOneScreen : BaseActivity() {

    lateinit var recyclerView: RecyclerView
    lateinit var adapter: LanguageAdapter
    lateinit var binding: ActivityIntroOneScreenBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIntroOneScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        recyclerView = findViewById(R.id.rvLanguage)

        val languageList = listOf(
            LanguageModel(R.drawable.ic_lan_english, "English", "en", "(English)"),
            LanguageModel(R.drawable.ic_lan_spanish, "Spanish", "es", "(Español)"),
            LanguageModel(R.drawable.ic_lan_arabic, "Arabic", "ar", "(عربي)"),
            LanguageModel(R.drawable.ic_lan_french, "French", "fr", "(Français)"),
            LanguageModel(R.drawable.ic_lan_portuguage, "Portuguese", "pt", "(Português)"),
            LanguageModel(R.drawable.ic_lan_german, "German", "de", "(Deutsch)"),
            LanguageModel(R.drawable.ic_lan_japanise, "Japanese", "ja", "(日本語)"),
            LanguageModel(R.drawable.ic_persian, "Persian", "fa", "(فارسی)"),
            LanguageModel(R.drawable.ic_italian_launcher, "Italian", "it", "(Italiano)"),
            LanguageModel(R.drawable.ic_lan_russian, "Russian", "ru", "(Русский)")
        )

        adapter = LanguageAdapter(this, languageList)

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Back stays on this screen but shows the Quiz ad (Back_Quiz_Show)
                if (!AppControlPreference.getreso__Ads_Free() && AppControlPreference.getBack_Quiz_Show()) {
                    com.message.sms.mms.chat.adsmanege.QuizAdManege.reso__Quiz_Interstitial_ADS(
                        this@IntroOneScreen,
                        object : OnCompeteAds {
                            override fun onCompeteAds(b: Boolean) {}
                        },
                        true
                    )
                }
            }
        })

        binding.btnContinue.setOnClickListener {
            getPermissions {
                goToNextScreen()
            }

        }

    }

    private fun goToNextScreen() {
        InterstitialAdScreen.reso__Fullscreen_ADS_Display(
            this@IntroOneScreen,
            object : OnCompeteAds {
                override fun onCompeteAds(b: Boolean) {
                    if (AppControlPreference.getDefaultPermission()) {
                        if (AppControlPreference.getDefaultPermissionCancel()) {
                            if (AppControlPreference.getreso__Intro_Screen_Display() == 1) {
                                startActivity(Intent(this@IntroOneScreen, MainActivity::class.java))
                            } else {
                                startActivity(Intent(this@IntroOneScreen, IntroTwoActivity::class.java))
                            }
                        } else {
                            if (AppControlPreference.getInsideHomeCount()) {
                                if (AppControlPreference.getreso__Intro_Screen_Display() == 1) {
                                    AppControlPreference.setIntroLauncher(false)
                                    AppControlPreference.setIntroCounts(true)
                                    val intent =
                                        Intent(this@IntroOneScreen, HomeLaunchScreen::class.java)
                                    intent.flags =
                                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    startActivity(intent)
                                } else {
                                    startActivity(
                                        Intent(
                                            this@IntroOneScreen,
                                            IntroTwoActivity::class.java
                                        )
                                    )
                                }
                            } else {
                                if (AppControlPreference.getreso__Intro_Screen_Display() == 1) {
                                    AppControlPreference.setIntroLauncher(false)
                                    val intent =
                                        Intent(this@IntroOneScreen, HomeLaunchScreen::class.java)
                                    intent.flags =
                                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    startActivity(intent)

                                } else {
                                    startActivity(
                                        Intent(
                                            this@IntroOneScreen,
                                            IntroTwoActivity::class.java
                                        ))
                                }
                            }
                        }
                    } else {
                        if (AppControlPreference.getreso__Intro_Screen_Display() == 1) {


                            startActivity(
                                Intent(
                                    this@IntroOneScreen,
                                    MainActivity::class.java
                                )
                            )


                        } else {
                            startActivity(Intent(this@IntroOneScreen, IntroTwoActivity::class.java))

                        }
                    }
                }
            },
            false
        )
    }


    private fun getPermissions(onComplete: () -> Unit) {
        val permissions = ArrayList<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        if (permissions.isEmpty()) {
            onComplete()
            return
        }

        Dexter.withActivity(this)
            .withPermissions(permissions)
            .withListener(object : MultiplePermissionsListener {
                override fun onPermissionsChecked(report: MultiplePermissionsReport) {
                    onComplete()

                    if (report.isAnyPermissionPermanentlyDenied) {
                        showSettingsDialog()
                    }
                }

                override fun onPermissionRationaleShouldBeShown(
                    permissions: List<PermissionRequest>,
                    token: PermissionToken
                ) {
                    token.continuePermissionRequest()
                }
            })
            .onSameThread()
            .check()
    }

    private fun showSettingsDialog() {
        AlertDialog.Builder(this@IntroOneScreen)
            .setTitle("Need Permissions")
            .setMessage("This app needs permission to use this feature. You can grant them in app settings.")
            .setPositiveButton("GOTO SETTINGS") { dialog, _ ->
                dialog.dismiss()

                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", packageName, null)
                }

                startActivityForResult(intent, 101)
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    override fun onResume() {
        super.onResume()
        // this intro one shows no native ad: the "same ad again" note set by the Home key must not reach another screen
        com.message.sms.mms.chat.adsmanege.NativeManegeView.reso__Keep_Shown_Ad_Once = false
        overridePendingTransition(0, 0)
    }
}