package com.message.sms.mms.chat.interfaces;

import com.message.sms.mms.chat.models.MessagesModel;

import java.util.ArrayList;

public interface OnUnblockClickListener {
    void onUnblockClick(ArrayList<MessagesModel> arrayListMessagesModel, int position);
}