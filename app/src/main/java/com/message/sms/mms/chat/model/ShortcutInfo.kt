package com.message.sms.mms.chat.model

data class ShortcutInfo(
    val packageName: String,
    val cellX: Int,
    val cellY: Int,
    val pageIndex: Int = 0
)
