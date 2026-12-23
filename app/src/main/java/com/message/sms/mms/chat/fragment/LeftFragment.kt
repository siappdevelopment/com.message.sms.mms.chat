package com.message.sms.mms.chat.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.fragment.app.Fragment
import com.message.sms.mms.chat.R
import com.message.sms.mms.chat.activities.DefaultSMSActivity
import com.message.sms.mms.chat.adsmanege.AppControlPreference
import com.message.sms.mms.chat.fragments.MainContainerFragment

/** Left page of the launcher: the SMS app (Messages / Contacts / Settings). */
class LeftFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        FrameLayout(requireContext()).apply {
            id = R.id.flMainContainer
            setBackgroundColor(context.getColor(R.color.white))
        }

    override fun onResume() {
        super.onResume()
        // not while the launcher first-run language screen covers the pager
        if (!AppControlPreference.getIntroLauncher()) {
            DefaultSMSActivity.showIfNeeded(requireActivity())
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (childFragmentManager.findFragmentById(R.id.flMainContainer) == null) {
            childFragmentManager.beginTransaction()
                .replace(R.id.flMainContainer, MainContainerFragment())
                .commit()
        }
    }
}
