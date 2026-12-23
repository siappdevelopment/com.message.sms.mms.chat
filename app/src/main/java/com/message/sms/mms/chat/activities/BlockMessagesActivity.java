package com.message.sms.mms.chat.activities;

import com.message.sms.mms.chat.adsmanege.InterstitialAdScreen;
import com.message.sms.mms.chat.adsmanege.CommonAds;
import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import com.message.sms.mms.chat.Activity.BaseActivity;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.message.sms.mms.chat.R;
import com.message.sms.mms.chat.adapters.BlockMessagesAdapter;
import com.message.sms.mms.chat.helpers.BlockHelper;
import com.message.sms.mms.chat.helpers.SmsUnreadHelper;
import com.message.sms.mms.chat.interfaces.OnUnblockClickListener;
import com.message.sms.mms.chat.models.MessagesModel;

import java.util.ArrayList;
import java.util.List;

public class BlockMessagesActivity extends BaseActivity implements OnUnblockClickListener {
    private AppCompatImageView ivBack;
    private AppCompatTextView tvTitle, tvNoBlockMessages;
    private RecyclerView rvBlockMessages;
    private LinearLayout llNoBlockMessages;
    public LinearLayout llIndicator;

    private final ArrayList<MessagesModel> arrayListBlockMessages = new ArrayList<>();
    private BlockMessagesAdapter blockMessagesAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_block_messages);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        }

        initViews();
    }

    private void initViews() {
        ivBack = findViewById(R.id.ivBack);
        tvTitle = findViewById(R.id.tvTitle);
        rvBlockMessages = findViewById(R.id.rvBlockMessages);
        llNoBlockMessages = findViewById(R.id.llNoBlockMessages);
        tvNoBlockMessages = findViewById(R.id.tvNoBlockMessages);


        clickEvents();
    }

    private void clickEvents() {
        ivBack.setOnClickListener(view -> {
            backClick();
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                backClick();
            }
        });
    }

    private void getBlockMessages() {
        arrayListBlockMessages.clear();

        List<MessagesModel> blockMessages = BlockHelper.getBlockedMessages(this);
        arrayListBlockMessages.addAll(blockMessages);

        setBlockMessagesAdapter();
        sortList();
    }

    private void setBlockMessagesAdapter() {
        blockMessagesAdapter = new BlockMessagesAdapter(this, arrayListBlockMessages, this);
        rvBlockMessages.setLayoutManager(new LinearLayoutManager(this));
        rvBlockMessages.setAdapter(blockMessagesAdapter);

        blockMessagesAdapter.setOpenListener(messagesModel -> {
            openChatScreen(messagesModel);
        });

        if (!arrayListBlockMessages.isEmpty()) {
            rvBlockMessages.setVisibility(VISIBLE);
            llNoBlockMessages.setVisibility(GONE);
        } else {
            rvBlockMessages.setVisibility(GONE);
            llNoBlockMessages.setVisibility(VISIBLE);
        }
    }

    private void sortList() {
        arrayListBlockMessages.sort((a, b) -> Long.compare(b.getDate(), a.getDate()));
    }

    @SuppressLint("NotifyDataSetChanged")
    private void openChatScreen(MessagesModel model) {
        if (model == null) {
            return;
        }
        SmsUnreadHelper.markThreadAsRead(this, model.getThreadId(), model.getAddress());
        model.setUnreadCount(0);
        if (blockMessagesAdapter != null) {
            blockMessagesAdapter.notifyDataSetChanged();
        }

        Intent intent = new Intent(this, MessagesContentActivity.class);
        intent.putExtra(MessagesContentActivity.EXTRA_THREAD_ID, model.getThreadId());
        intent.putExtra(MessagesContentActivity.EXTRA_NAME, model.getName());
        intent.putExtra(MessagesContentActivity.EXTRA_ADDRESS, model.getAddress());
        intent.putExtra(MessagesContentActivity.EXTRA_PHOTO_URI, model.getContactPhotoUri());
        CommonAds.showInterThen(this, () -> {
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
    }

    private void removeFromList(String threadId) {
        for (int i = arrayListBlockMessages.size() - 1; i >= 0; i--) {
            if (arrayListBlockMessages.get(i).getThreadId().equals(threadId)) {
                arrayListBlockMessages.remove(i);
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private void updateViewAdapter() {
        blockMessagesAdapter.notifyDataSetChanged();

        if (!arrayListBlockMessages.isEmpty()) {
            rvBlockMessages.setVisibility(VISIBLE);
            llNoBlockMessages.setVisibility(GONE);
        } else {
            rvBlockMessages.setVisibility(GONE);
            llNoBlockMessages.setVisibility(VISIBLE);
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void onUnblockClick(ArrayList<MessagesModel> arrayListMessagesModel, int position) {
        BlockHelper.unblock(this, arrayListMessagesModel.get(position));
        removeFromList(arrayListMessagesModel.get(position).getThreadId());
        updateViewAdapter();
        Toast.makeText(this, R.string.toast_unblocked, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (tvTitle != null) {
            tvTitle.setText(getString(R.string.block));
            tvNoBlockMessages.setText(getString(R.string.no_block_messages));
        }

        getBlockMessages();
    }

    private void backClick() {
        InterstitialAdScreen.reso__Back_Fullscreen_ADS_Display(this, new InterstitialAdScreen.OnCompeteAds() {
            @Override
            public void onCompeteAds(boolean b) {
                finish();
                overridePendingTransition(0, 0);
            }
        });
    }
}
