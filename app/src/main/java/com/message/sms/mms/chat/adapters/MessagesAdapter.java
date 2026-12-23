package com.message.sms.mms.chat.adapters;

import static android.view.View.GONE;
import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;

import android.annotation.SuppressLint;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.provider.ContactsContract;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;

import com.message.sms.mms.chat.R;
import com.message.sms.mms.chat.common.Utils;
import com.message.sms.mms.chat.interfaces.OnMessageActionListener;
import com.message.sms.mms.chat.interfaces.OnMessageOpenListener;
import com.message.sms.mms.chat.models.MessagesModel;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MessagesAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private final Context context;
    private final List<MessagesModel> listMessages;

    private OnMessageActionListener onMessageActionListener;
    private OnMessageOpenListener onMessageOpenListener;
    private boolean selectionMode;

    public MessagesAdapter(Context context, List<MessagesModel> listMessages) {
        this.context = context;
        this.listMessages = listMessages;
        setHasStableIds(true);
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.adapter_messages, parent, false));
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {

        ViewHolder messageHolder = (ViewHolder) holder;
        int messageIndex = getMessageIndex(position);
        MessagesModel message = listMessages.get(messageIndex);

        messageHolder.llMessageView.setBackgroundColor(selectionMode && message.isSelected() ? Color.LTGRAY : Color.WHITE);

        Bitmap photo = getContactPhoto(context, message.getAddress());
        String name = message.getName();

        if (photo != null) {
            messageHolder.ivImage.setVisibility(VISIBLE);
            messageHolder.tvName.setVisibility(GONE);
            messageHolder.ivImage.setImageBitmap(photo);
            messageHolder.ivImage.setPadding(0, 0, 0, 0);
        } else if (name != null && !name.isEmpty() && !name.equals(message.getAddress())) {
            messageHolder.ivImage.setVisibility(GONE);
            messageHolder.tvName.setVisibility(VISIBLE);
            messageHolder.tvName.setText(name.substring(0, 1).toUpperCase());
        } else {
            messageHolder.ivImage.setVisibility(VISIBLE);
            messageHolder.tvName.setVisibility(GONE);
            messageHolder.ivImage.setImageResource(R.drawable.ic_user);
            messageHolder.ivImage.setPadding(26, 26, 26, 26);
        }

        messageHolder.tvTitle.setText(name);
        messageHolder.tvDesc.setText(message.getBody());
        messageHolder.tvDate.setText(formatTime(message.getDate()));

        String draft = Utils.getDraft(context, message.getAddress());
        if (!draft.isEmpty()) {
            SpannableString spannable = new SpannableString("Draft: " + draft);
            spannable.setSpan(new ForegroundColorSpan(context.getResources().getColor(R.color.primary)), 0, 6, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            spannable.setSpan(new StyleSpan(Typeface.ITALIC), 0, 6, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            messageHolder.tvDesc.setText(spannable);
        } else {
            messageHolder.tvDesc.setText(message.getBody());
        }

        if (message.getUnreadCount() > 0) {
            messageHolder.ivUnread.setVisibility(View.VISIBLE);
        } else {
            messageHolder.ivUnread.setVisibility(View.GONE);
        }

        messageHolder.ivPinned.setVisibility(message.isPinned() ? View.VISIBLE : View.GONE);

        if (messageIndex == listMessages.size() - 1) {
            messageHolder.ivDividerLine.setVisibility(INVISIBLE);
        } else {
            messageHolder.ivDividerLine.setVisibility(VISIBLE);
        }

        messageHolder.itemView.setOnClickListener(v -> {
            if (selectionMode) {
                message.setSelected(!message.isSelected());
                notifyItemChanged(position);
                if (onMessageActionListener != null) {
                    onMessageActionListener.onMessageClick(messageIndex, getSelectedCount());
                }
            } else if (onMessageOpenListener != null) {
                onMessageOpenListener.onMessageOpen(message);
            }
        });

        messageHolder.itemView.setOnLongClickListener(v -> {
            boolean wasSelectionMode = selectionMode;
            if (!selectionMode) {
                selectionMode = true;
            }
            boolean selectionChanged = !message.isSelected();
            message.setSelected(true);
            if (!wasSelectionMode) {
                notifyDataSetChanged();
            } else if (selectionChanged) {
                notifyItemChanged(position);
            }
            if (onMessageActionListener != null) {
                onMessageActionListener.onMessageLongClick(messageIndex, getSelectedCount());
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return listMessages.size();
    }


    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final LinearLayout llMessageView;
        private final AppCompatImageView ivImage, ivUnread, ivPinned, ivDividerLine;
        private final AppCompatTextView tvName, tvTitle, tvDate, tvDesc;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            llMessageView = itemView.findViewById(R.id.llMessageView);
            ivImage = itemView.findViewById(R.id.ivImage);
            tvName = itemView.findViewById(R.id.tvName);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvDesc = itemView.findViewById(R.id.tvDesc);
            ivUnread = itemView.findViewById(R.id.ivUnread);
            ivPinned = itemView.findViewById(R.id.ivPinned);
            ivDividerLine = itemView.findViewById(R.id.ivDividerLine);
        }
    }

    public void setActionListener(OnMessageActionListener onMessageActionListener) {
        this.onMessageActionListener = onMessageActionListener;
    }

    public void setOpenListener(OnMessageOpenListener onMessageOpenListener) {
        this.onMessageOpenListener = onMessageOpenListener;
    }

    public void setSelectionMode(boolean selectionMode) {
        this.selectionMode = selectionMode;
        if (!selectionMode) {
            clearSelection();
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    public void clearSelection() {
        for (MessagesModel messagesModel : listMessages) {
            messagesModel.setSelected(false);
        }
        notifyDataSetChanged();
    }

    @Override
    public long getItemId(int position) {
        int messageIndex = getMessageIndex(position);
        if (messageIndex < 0 || messageIndex >= listMessages.size()) {
            return RecyclerView.NO_ID;
        }

        MessagesModel message = listMessages.get(messageIndex);
        if (message == null) {
            return RecyclerView.NO_ID;
        }

        String threadId = message.getThreadId();
        if (threadId == null || threadId.trim().isEmpty()) {
            String address = message.getAddress();
            if (address != null && !address.isEmpty()) {
                return address.hashCode();
            }
            return messageIndex;
        }

        try {
            return Long.parseLong(threadId);
        } catch (NumberFormatException exception) {
            return threadId.hashCode();
        }
    }

    private int getMessageIndex(int adapterPosition) {
        return adapterPosition;
    }

    private Bitmap getContactPhoto(Context context, String phoneNumber) {
        try {
            Uri uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(phoneNumber));
            Cursor cursor = context.getContentResolver().query(uri, new String[]{ContactsContract.PhoneLookup.PHOTO_URI}, null, null, null);
            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    String photoUri = cursor.getString(0);
                    if (photoUri != null) {
                        InputStream input = context.getContentResolver().openInputStream(Uri.parse(photoUri));
                        cursor.close();
                        return Utils.decodeScaledBitmap(input, 256);
                    }
                }
                cursor.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private String formatTime(long dateMillis) {
        Calendar messageCalendar = Calendar.getInstance();
        messageCalendar.setTimeInMillis(dateMillis);
        Calendar todayCalendar = Calendar.getInstance();

        if (isSameDay(messageCalendar, todayCalendar)) {
            return new SimpleDateFormat("h:mm a", Locale.ENGLISH).format(new Date(dateMillis));
        }

        Calendar yesterdayCalendar = Calendar.getInstance();
        yesterdayCalendar.add(Calendar.DAY_OF_YEAR, -1);
        if (isSameDay(messageCalendar, yesterdayCalendar)) {
            return context.getString(R.string.yesterday);
        }

        if (messageCalendar.get(Calendar.YEAR) == todayCalendar.get(Calendar.YEAR) && messageCalendar.get(Calendar.WEEK_OF_YEAR) == todayCalendar.get(Calendar.WEEK_OF_YEAR)) {
            return new SimpleDateFormat("EEE", Locale.ENGLISH).format(new Date(dateMillis));
        }

        return new SimpleDateFormat("d MMM", Locale.ENGLISH).format(new Date(dateMillis));
    }

    private boolean isSameDay(Calendar first, Calendar second) {
        return first.get(Calendar.YEAR) == second.get(Calendar.YEAR) && first.get(Calendar.DAY_OF_YEAR) == second.get(Calendar.DAY_OF_YEAR);
    }

    public List<MessagesModel> getSelectedMessages() {
        List<MessagesModel> selected = new ArrayList<>();
        for (MessagesModel messagesModel : listMessages) {
            if (messagesModel.isSelected()) {
                selected.add(messagesModel);
            }
        }
        return selected;
    }

    public int getSelectedCount() {
        int count = 0;
        for (MessagesModel messagesModel : listMessages) {
            if (messagesModel.isSelected()) {
                count++;
            }
        }
        return count;
    }
}
