package com.message.sms.mms.chat.Activity

import android.os.Bundle
import android.widget.ImageView
import com.message.sms.mms.chat.R
import com.message.sms.mms.chat.adsmanege.AppControllerManege

class ComingSoonActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_coming_soon)

        findViewById<ImageView>(R.id.close_coming).setOnClickListener {
            finishAffinity()
        }

    }
    override fun onBackPressed() {
        super.onBackPressed()
        finishAffinity()
    }
}