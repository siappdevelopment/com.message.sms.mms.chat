package com.message.sms.mms.chat.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.message.sms.mms.chat.fragment.LeftFragment
import com.message.sms.mms.chat.fragment.MainFragment
import com.message.sms.mms.chat.fragments.SubContainerFragment

/** Page 0 = SMS (LeftFragment), then the home pages, last page = SubContainerFragment. */
class HomePagerAdapter(
    fragmentActivity: FragmentActivity
) : FragmentStateAdapter(fragmentActivity) {

    private var numMainPages = 1


    fun setNumMainPages(count: Int) {
        if (numMainPages != count) {
            numMainPages = count
            notifyDataSetChanged()
        }
    }

    override fun getItemCount(): Int = numMainPages + 2

    // the last page moves when home pages are added: give it an id of its own
    override fun getItemId(position: Int): Long =
        if (position == numMainPages + 1) SUB_PAGE_ID else position.toLong()

    override fun containsItem(itemId: Long): Boolean =
        itemId == SUB_PAGE_ID || itemId in 0..numMainPages.toLong()

    override fun createFragment(position: Int): Fragment = when (position) {
        0 -> LeftFragment()
        numMainPages + 1 -> SubContainerFragment()
        else -> MainFragment.newInstance(position - 1)
    }

    private companion object {
        const val SUB_PAGE_ID = -2L
    }
}
