package com.message.sms.mms.chat.intro

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.message.sms.mms.chat.R
import com.message.sms.mms.chat.adsmanege.CommonAds
import com.message.sms.mms.chat.model.LanguageModel

class LanguageAdapter(
    private val activity: Activity,
    private val list: List<LanguageModel>
) : RecyclerView.Adapter<LanguageAdapter.ViewHolder>() {

    private var selected: LanguageModel? = list.firstOrNull()

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.icLang)
        val ivSelected: ImageView = view.findViewById(R.id.ivSelected)
        val name: TextView = view.findViewById(R.id.tvLanguage)
        val native: TextView = view.findViewById(R.id.tvSubText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_language, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.icon.setImageResource(item.icon)
        holder.name.text = item.name
        holder.native.text = item.nativeName

        if (item == selected) {
            holder.ivSelected.visibility = View.VISIBLE
            holder.ivSelected.setImageResource(R.drawable.ic_selected_lang)
            holder.itemView.setBackgroundResource(R.drawable.language_selected_bg)
        } else {
            holder.ivSelected.visibility = View.GONE
            holder.itemView.setBackgroundResource(R.drawable.items_bg)
        }

        holder.itemView.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition
            if (currentPosition == RecyclerView.NO_POSITION) return@setOnClickListener

            // captured before the ad: the tapped language is the one selected once the ad is over
            val tapped = list[currentPosition]

            // intro option ad (intro_option_ad_show / Option_AD_Show_List): the row is selected after the ad
            CommonAds.showIntroOptionAd(activity) {
                val previous = list.indexOf(selected)
                selected = tapped

                if (previous != -1) notifyItemChanged(previous)
                val now = list.indexOf(tapped)
                if (now != -1) notifyItemChanged(now)
            }
        }
    }
}
