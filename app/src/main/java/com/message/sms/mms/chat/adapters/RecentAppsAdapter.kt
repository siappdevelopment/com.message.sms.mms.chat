package com.message.sms.mms.chat.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.message.sms.mms.chat.Other.RecentApp
import com.message.sms.mms.chat.databinding.ItemRecentAppBinding

class RecentAppsAdapter(private val onClick: (RecentApp) -> Unit) :
    RecyclerView.Adapter<RecentAppsAdapter.ViewHolder>() {

    private var apps: List<RecentApp> = emptyList()

    @SuppressLint("NotifyDataSetChanged")
    fun submit(list: List<RecentApp>) {
        apps = list
        notifyDataSetChanged()
    }

    override fun getItemCount() = apps.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemRecentAppBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val app = apps[position]
        holder.binding.ivIcon.setImageDrawable(app.icon)
        holder.binding.tvName.text = app.label
        holder.binding.root.setOnClickListener { onClick(app) }
    }

    class ViewHolder(val binding: ItemRecentAppBinding) : RecyclerView.ViewHolder(binding.root)
}
